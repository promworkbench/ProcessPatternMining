package org.processmining.patternmining.core.io;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.processmining.acceptingpetrinet.models.impl.AcceptingPetriNetFactory;
import org.processmining.models.connections.GraphLayoutConnection;
import org.processmining.models.graphbased.directed.petrinet.Petrinet;
import org.processmining.models.graphbased.directed.petrinet.impl.PetrinetFactory;
import org.processmining.models.semantics.petrinet.Marking;
import org.processmining.patternmining.core.patterns.EpisodePattern;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;
import org.processmining.patternmining.core.patterns.PetriNetPattern;
import org.processmining.patternmining.core.patterns.SequencePattern;
import org.processmining.plugins.pnml.base.FullPnmlElementFactory;
import org.processmining.plugins.pnml.base.Pnml;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

/**
 * Reads a {@link PatternSet} from a zip with one file per pattern. The extension of each file decides its formalism:
 * <ul>
 * <li>{@code .pnml}, {@code .apnml}: accepting Petri net</li>
 * <li>{@code .seq}: sequence, one activity per line</li>
 * <li>{@code .episode}: episode, one node label per line (nodes are numbered from 0 in order of appearance) and one
 * ordering per line written as {@code i -> j}, meaning node i occurs before node j</li>
 * </ul>
 * Blank lines and lines starting with {@code #} are ignored in the text formats. Files with other extensions are
 * skipped and reported in {@link #getWarnings()}. Each pattern is named after its file name without extension.
 */
public class PatternSetZipReader {

	private final List<String> warnings = new ArrayList<>();

	public PatternSet read(InputStream input, String setName) throws Exception {
		List<Pattern> patterns = new ArrayList<>();
		ZipInputStream zip = new ZipInputStream(input);
		ZipEntry entry;
		while ((entry = zip.getNextEntry()) != null) {
			String path = entry.getName();
			String fileName = path.substring(path.lastIndexOf('/') + 1);
			if (entry.isDirectory() || path.startsWith("__MACOSX/") || fileName.startsWith(".")) {
				continue;
			}
			int dot = fileName.lastIndexOf('.');
			String name = dot < 0 ? fileName : fileName.substring(0, dot);
			String extension = dot < 0 ? "" : fileName.substring(dot + 1).toLowerCase();
			byte[] content = readAll(zip);

			switch (extension) {
				case "pnml" :
				case "apnml" :
					patterns.add(readPetriNet(name, content));
					break;
				case "seq" :
					patterns.add(readSequence(name, new String(content, StandardCharsets.UTF_8)));
					break;
				case "episode" :
					patterns.add(readEpisode(name, new String(content, StandardCharsets.UTF_8)));
					break;
				default :
					warnings.add("Skipped " + path + ": unknown pattern format '" + extension + "'");
			}
		}
		if (patterns.isEmpty()) {
			throw new IllegalArgumentException("The zip " + setName + " contains no patterns");
		}
		return new PatternSet(setName, patterns);
	}

	public List<String> getWarnings() {
		return warnings;
	}

	/**
	 * Parses PNML the way ProM's own importer does, but without a {@link org.processmining.framework.plugin.PluginContext}:
	 * ProM only uses the context there to register the net's layout and the parse-error log in its workspace.
	 */
	public static PetriNetPattern readPetriNet(String name, byte[] content) throws Exception {
		XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
		factory.setNamespaceAware(true);
		XmlPullParser parser = factory.newPullParser();
		parser.setInput(new ByteArrayInputStream(content), null);
		while (parser.getEventType() != XmlPullParser.START_TAG) {
			parser.next();
		}
		Pnml pnml = new Pnml();
		pnml.setFactory(new FullPnmlElementFactory());
		if (!Pnml.TAG.equals(parser.getName())) {
			throw new IllegalArgumentException("Pattern " + name + ": not a PNML file");
		}
		pnml.importElement(parser, pnml);
		if (pnml.hasErrors()) {
			throw new IllegalArgumentException("Pattern " + name + ": invalid PNML");
		}
		if (pnml.hasModule()) {
			throw new IllegalArgumentException("Pattern " + name + ": PNML open nets (modules) are not supported");
		}

		Petrinet net = PetrinetFactory.newPetrinet(name);
		Marking initialMarking = new Marking();
		Set<Marking> finalMarkings = new HashSet<>();
		pnml.convertToNet(net, initialMarking, finalMarkings, new GraphLayoutConnection(net));
		if (finalMarkings.isEmpty()) {
			finalMarkings.add(new Marking());
		}
		return new PetriNetPattern(name,
				AcceptingPetriNetFactory.createAcceptingPetriNet(net, initialMarking, finalMarkings));
	}

	public static SequencePattern readSequence(String name, String text) {
		return new SequencePattern(name, contentLines(text));
	}

	public static EpisodePattern readEpisode(String name, String text) {
		List<String> labels = new ArrayList<>();
		List<int[]> orderings = new ArrayList<>();
		for (String line : contentLines(text)) {
			int arrow = line.indexOf("->");
			if (arrow < 0) {
				labels.add(line);
				continue;
			}
			try {
				orderings.add(new int[] { Integer.parseInt(line.substring(0, arrow).trim()),
						Integer.parseInt(line.substring(arrow + 2).trim()) });
			} catch (NumberFormatException e) {
				throw new IllegalArgumentException(
						"Episode " + name + ": ordering '" + line + "' must be two node numbers, like 0 -> 1");
			}
		}
		for (int[] ordering : orderings) {
			for (int node : ordering) {
				if (node < 0 || node >= labels.size()) {
					throw new IllegalArgumentException("Episode " + name + ": node " + node + " does not exist, "
							+ "nodes are numbered 0 to " + (labels.size() - 1));
				}
			}
		}
		return new EpisodePattern(name, labels, orderings);
	}

	private static List<String> contentLines(String text) {
		List<String> lines = new ArrayList<>();
		for (String line : text.split("\\r?\\n")) {
			line = line.trim();
			if (!line.isEmpty() && !line.startsWith("#")) {
				lines.add(line);
			}
		}
		return lines;
	}

	/** Reads the current zip entry without closing the zip stream. */
	private static byte[] readAll(InputStream input) throws IOException {
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		byte[] buffer = new byte[8192];
		int read;
		while ((read = input.read(buffer)) != -1) {
			output.write(buffer, 0, read);
		}
		return output.toByteArray();
	}
}
