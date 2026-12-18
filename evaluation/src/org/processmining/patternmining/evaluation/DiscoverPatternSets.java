package org.processmining.patternmining.evaluation;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.deckfour.xes.in.XUniversalParser;
import org.deckfour.xes.model.XLog;
import org.processmining.acceptingpetrinet.models.AcceptingPetriNet;
import org.processmining.acceptingpetrinet.models.impl.AcceptingPetriNetFactory;
import org.processmining.acceptingpetrinet.parameters.UndoubleAcceptingPetriNetParameters;
import org.processmining.acceptingpetrinet.plugins.UndoubleAcceptingPetriNetPlugin;
import org.processmining.acceptingpetrinetclassicalreductor.algorithms.ReduceUsingMurataRulesAlgorithm;
import org.processmining.acceptingpetrinetclassicalreductor.parameters.ReduceUsingMurataRulesParameters;
import org.processmining.behavioralpatternmining.algorithms.BehavioralPatternMiner;
import org.processmining.behavioralpatternmining.parameters.BehavioralPatternParameters;
import org.processmining.contexts.cli.CLIContext;
import org.processmining.contexts.cli.CLIPluginContext;
import org.processmining.framework.plugin.PluginContext;
import org.processmining.framework.plugin.ProMFuture;
import org.processmining.log.models.EventLogArray;
import org.processmining.lpm.dialogs.LocalProcessModelParameters;
import org.processmining.lpm.discovery.LocalProcessModelDiscovery;
import org.processmining.lpmsupportedwords.algorithms.ClusterOnPrechartAlgorithm;
import org.processmining.lpmsupportedwords.algorithms.MineSupportedWordsAlgorithm;
import org.processmining.lpmsupportedwords.algorithms.WordFilteringAlgorithm;
import org.processmining.lpmsupportedwords.parameters.DiscoverContextRichLPMsParameters;
import org.processmining.models.connections.GraphLayoutConnection;
import org.processmining.models.graphbased.directed.petrinet.Petrinet;
import org.processmining.models.semantics.petrinet.Marking;
import org.processmining.patternmining.plugins.conversion.BehavioralPatternSetToPatternSetPlugin;
import org.processmining.patternmining.plugins.conversion.LocalProcessModelRankingToPatternSetPlugin;
import org.processmining.patternmining.plugins.conversion.PlaceBasedLPMsToPatternSetPlugin;
import org.processmining.placebasedlpmdiscovery.lpmdiscovery.LPMDiscovery;
import org.processmining.placebasedlpmdiscovery.prom.PlacesProvider;
import org.processmining.plugins.InductiveMiner.mining.MiningParameters;
import org.processmining.plugins.InductiveMiner.mining.MiningParametersIMi;
import org.processmining.plugins.InductiveMiner.plugins.IMPetriNet;
import org.processmining.plugins.pnml.base.Pnml;
import org.processmining.plugins.pnml.base.Pnml.PnmlType;

/**
 * Discovers local process models with several ProM packages, each with its default parameters, on several event logs.
 * Writes {@code <out>/<log>/<miner>.zip} with one accepting Petri net per model, which is a pattern set that the
 * PatternMining plugin and its comparison command read, and {@code <out>/discovery.csv} with the number of models and
 * the time of every run. A log is named by its path from the directory it was found in, so {@code <out>} mirrors the
 * directories of the logs; logs with the same name stop the discovery before it starts. Every run has a JVM of its own,
 * which {@code -timeout} stops after that many seconds.
 */
public class DiscoverPatternSets {

	private interface Miner {
		List<AcceptingPetriNet> discover(PluginContext context, XLog log) throws Exception;
	}

	private static final Map<String, Miner> MINERS = new LinkedHashMap<>();
	static {
		MINERS.put("tax", DiscoverPatternSets::tax);
		MINERS.put("supported_words", DiscoverPatternSets::supportedWords);
		MINERS.put("cobpam", DiscoverPatternSets::cobpam);
		MINERS.put("place_based", (context, log) -> placeBased(log));
		MINERS.put("place_based_im", (context, log) -> placeBased(log));
		MINERS.put("place_based_hm", (context, log) -> placeBased(log));
	}

	/** LocalProcessModelDiscovery: the process tree based search of Tax et al. */
	private static List<AcceptingPetriNet> tax(PluginContext context, XLog log) {
		LocalProcessModelParameters parameters = new LocalProcessModelParameters();
		parameters.setDiscoveryLog(log);
		parameters.setEvaluationLog(log);
		parameters.setSmartParameterDefaultsForDiscoveryLog();
		return LocalProcessModelRankingToPatternSetPlugin
				.nets(new LocalProcessModelDiscovery().runHeadless(context, parameters));
	}

	/**
	 * LPMSupportedWords: context-rich local process models. The same steps as its plugin; the Inductive Miner is called
	 * directly instead of through the plugin manager, which a command line run does not have.
	 */
	private static List<AcceptingPetriNet> supportedWords(PluginContext context, XLog log) {
		DiscoverContextRichLPMsParameters parameters = new DiscoverContextRichLPMsParameters(log);
		XLog words = MineSupportedWordsAlgorithm.mineSupportedWords(context, log, parameters);
		EventLogArray clusters = ClusterOnPrechartAlgorithm.clusterOnPrechart(context, words, parameters);
		MiningParameters mining = new MiningParametersIMi();
		mining.setClassifier(parameters.getClassifier());
		mining.setNoiseThreshold(0.0f);
		UndoubleAcceptingPetriNetParameters undouble = new UndoubleAcceptingPetriNetParameters();
		undouble.setTryConnections(false);
		List<AcceptingPetriNet> nets = new ArrayList<>();
		for (int i = 0; i < clusters.getSize(); i++) {
			Object[] mined = IMPetriNet.minePetriNet(WordFilteringAlgorithm.filterWords(clusters.getLog(i), parameters),
					mining, () -> false);
			AcceptingPetriNet net = AcceptingPetriNetFactory.createAcceptingPetriNet((Petrinet) mined[0],
					(Marking) mined[1], (Marking) mined[2]);
			net = new UndoubleAcceptingPetriNetPlugin().run(context, net, undouble);
			AcceptingPetriNet reduced = new ReduceUsingMurataRulesAlgorithm().apply(null, net,
					new ReduceUsingMurataRulesParameters());
			net = reduced == null ? net : reduced;
			if (!net.getNet().getTransitions().isEmpty()) {
				nets.add(net);
			}
		}
		return nets;
	}

	/** BehavioralPatternMining: COBPAM. */
	private static List<AcceptingPetriNet> cobpam(PluginContext context, XLog log) {
		BehavioralPatternParameters parameters = new BehavioralPatternParameters();
		parameters.setDiscoveryLog(log);
		return BehavioralPatternSetToPatternSetPlugin.nets(context,
				new BehavioralPatternMiner().mine(context, log, parameters));
	}

	/**
	 * LocalProcessModelDiscoveryByCombiningPlaces, with the places of the eST-Miner (its default), the Inductive Miner
	 * or the Heuristics Miner.
	 */
	private static List<AcceptingPetriNet> placeBased(XLog log) {
		return PlaceBasedLPMsToPatternSetPlugin.nets(LPMDiscovery.placeBased(PlacesProvider.fromLog(log), 50).from(log));
	}

	/** A plugin context without ProM around it; the miners ask it for progress, a result to label and the like. */
	private static PluginContext context() {
		return new CLIPluginContext(new CLIContext(), "discovery") {
			public ProMFuture<?> getFutureResult(int i) {
				return new ProMFuture<Object>(Object.class, "result") {
					protected Object doInBackground() {
						return null;
					}
				};
			}
		};
	}

	private static void write(List<AcceptingPetriNet> nets, File zip) throws Exception {
		try (ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(zip.toPath()))) {
			for (int i = 0; i < nets.size(); i++) {
				// what AcceptingPetriNet.exportToFile writes, which needs the connections of a running ProM
				AcceptingPetriNet net = nets.get(i);
				Pnml pnml = new Pnml().convertFromNet(net.getNet(), net.getInitialMarking(), net.getFinalMarkings(),
						new GraphLayoutConnection(net.getNet()));
				pnml.setType(PnmlType.PNML);
				out.putNextEntry(new ZipEntry(String.format("%04d.apnml", i + 1)));
				out.write(("<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?>\n" + pnml.exportElement(pnml))
						.getBytes(StandardCharsets.ISO_8859_1));
				out.closeEntry();
			}
		}
	}

	/**
	 * One run, in a JVM of its own that {@link #main} starts: discovers with the miner on the log, writes the zip if it
	 * found patterns, and writes the number of patterns, or the error, to the result file.
	 */
	private static void run(File file, String miner, File zip, File result) throws IOException {
		String outcome;
		try {
			// each miner gets its own copy of the log, some change it
			XLog log = new XUniversalParser().parse(file).iterator().next();
			// the miners print a line per step (Murata one per reduction), which costs time on a console
			PrintStream console = System.out;
			System.setOut(new PrintStream(new OutputStream() {
				public void write(int b) {
				}

				public void write(byte[] b, int off, int len) {
				}
			}));
			List<AcceptingPetriNet> nets;
			try {
				nets = MINERS.get(miner).discover(context(), log);
			} finally {
				System.setOut(console);
			}
			if (!nets.isEmpty()) {
				write(nets, zip);
			}
			outcome = nets.size() + "\n";
		} catch (Throwable e) {
			e.printStackTrace();
			outcome = "\n" + e;
		}
		Files.write(result.toPath(), outcome.getBytes(StandardCharsets.UTF_8));
		// some miners leave threads behind
		System.exit(0);
	}

	/**
	 * Starts the run of a miner on a log in a new JVM, with the memory and class path of this one, and waits for it at
	 * most {@code timeout} seconds (0: without a limit), after which it stops it.
	 *
	 * @return the number of patterns and the error, one of them empty
	 */
	private static String[] start(File file, String miner, File zip, long timeout) throws Exception {
		File result = File.createTempFile("discovery", ".txt");
		try {
			List<String> command = new ArrayList<>();
			command.add(new File(System.getProperty("java.home"), "bin/java").getPath());
			command.addAll(ManagementFactory.getRuntimeMXBean().getInputArguments());
			command.addAll(Arrays.asList("-cp", System.getProperty("java.class.path"),
					DiscoverPatternSets.class.getName(), "-run", file.getPath(), miner, zip.getPath(), result.getPath()));
			Process process = new ProcessBuilder(command).inheritIO().start();
			if (timeout > 0 && !process.waitFor(timeout, TimeUnit.SECONDS)) {
				process.destroyForcibly().waitFor();
				// a zip that was being written when it stopped
				zip.delete();
				return new String[] { "", "timeout after " + timeout + " s" };
			}
			int exit = process.waitFor();
			String[] outcome = new String(Files.readAllBytes(result.toPath()), StandardCharsets.UTF_8).split("\n", 2);
			return outcome.length == 2 ? outcome : new String[] { "", "stopped with exit code " + exit };
		} finally {
			result.delete();
		}
	}

	public static void main(String[] args) throws Exception {
		if (args.length == 5 && args[0].equals("-run")) {
			run(new File(args[1]), args[2], new File(args[3]), new File(args[4]));
		}
		File out = new File("discovery");
		List<String> miners = new ArrayList<>(MINERS.keySet());
		long timeout = 0;
		// the logs, each once, by their names, which are also the directories of their pattern sets
		Map<File, String> logs = new LinkedHashMap<>();
		for (int i = 0; i < args.length; i++) {
			if (args[i].equals("-out") && i + 1 < args.length) {
				out = new File(args[++i]);
			} else if (args[i].equals("-miners") && i + 1 < args.length) {
				miners = Arrays.asList(args[++i].split(","));
			} else if (args[i].equals("-timeout") && i + 1 < args.length) {
				timeout = Long.parseLong(args[++i]);
			} else {
				Evaluation.logs(args[i]).forEach(logs::putIfAbsent);
			}
		}
		if (logs.isEmpty() || !MINERS.keySet().containsAll(miners) || timeout < 0) {
			System.err.println("Usage: [-out <directory>] [-miners <" + String.join(",", MINERS.keySet())
					+ ">] [-timeout <seconds per run>] <log.xes or directory of logs>...");
			System.exit(1);
		}
		// two logs with one name would write their pattern sets to the same directory
		if (!Evaluation.unique(logs)) {
			System.err.println("Their pattern sets would go to the same directory of " + out
					+ ": rename one of each, or discover them with different -out directories");
			System.exit(1);
		}
		out.mkdirs();
		try (CsvTable runs = runs(new File(out, "discovery.csv"))) {
			for (Map.Entry<File, String> entry : logs.entrySet()) {
				File file = entry.getKey();
				String name = entry.getValue();
				for (String miner : miners) {
					System.out.println("== " + name + ": " + miner);
					long start = System.currentTimeMillis();
					File zip = new File(new File(out, name), miner + ".zip");
					zip.getParentFile().mkdirs();
					zip.delete();
					// in a JVM of its own, which a timeout can stop and which starts with all of its memory free
					String[] outcome = start(file, miner, zip, timeout);
					String patterns = outcome[0];
					String error = outcome[1];
					String seconds = String.format(Locale.ROOT, "%.1f", (System.currentTimeMillis() - start) / 1000.0);
					System.out.println("== " + name + ": " + miner + ": "
							+ (error.isEmpty() ? patterns + " patterns" : error) + ", " + seconds + " s");
					runs.add(name, file.getPath(), miner, patterns, seconds, error);
					runs.flush();
				}
			}
		}
	}

	/** The table with one row per run, opened to add rows after those of earlier calls; stops if it has other columns. */
	private static CsvTable runs(File file) throws IOException {
		try {
			return new CsvTable(file, "log,path,miner,patterns,seconds,error", true);
		} catch (IllegalArgumentException e) {
			System.err.println(e.getMessage() + ": use another -out or remove it");
			System.exit(1);
			return null;
		}
	}
}
