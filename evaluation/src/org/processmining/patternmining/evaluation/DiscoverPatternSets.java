package org.processmining.patternmining.evaluation;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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
import org.processmining.placebasedlpmdiscovery.model.logs.XLogWrapper;
import org.processmining.placebasedlpmdiscovery.prom.placediscovery.PlaceDiscoveryAlgorithmId;
import org.processmining.placebasedlpmdiscovery.prom.plugins.mining.LPMDiscoveryPlugin;
import org.processmining.placebasedlpmdiscovery.prom.plugins.mining.PlaceBasedLPMDiscoveryPluginParameters;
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
 * directories of the logs; logs with the same name stop the discovery before it starts.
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
		MINERS.put("place_based", (context, log) -> placeBased(context, log, PlaceDiscoveryAlgorithmId.ESTMiner));
		MINERS.put("place_based_im", (context, log) -> placeBased(context, log, PlaceDiscoveryAlgorithmId.InductiveMiner));
		MINERS.put("place_based_hm", (context, log) -> placeBased(context, log, PlaceDiscoveryAlgorithmId.HeuristicMiner));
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
	private static List<AcceptingPetriNet> placeBased(PluginContext context, XLog log, PlaceDiscoveryAlgorithmId places) {
		PlaceBasedLPMDiscoveryPluginParameters parameters = new PlaceBasedLPMDiscoveryPluginParameters(
				new XLogWrapper(log));
		parameters.setPlaceDiscoveryAlgorithmId(places);
		parameters.setDefaultPlaceDiscoveryParameters();
		return PlaceBasedLPMsToPatternSetPlugin.nets(LPMDiscoveryPlugin.mineLPMs(context, log, parameters));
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

	public static void main(String[] args) throws Exception {
		File out = new File("discovery");
		List<String> miners = new ArrayList<>(MINERS.keySet());
		// the logs, each once, by their names, which are also the directories of their pattern sets
		Map<File, String> logs = new LinkedHashMap<>();
		for (int i = 0; i < args.length; i++) {
			if (args[i].equals("-out") && i + 1 < args.length) {
				out = new File(args[++i]);
			} else if (args[i].equals("-miners") && i + 1 < args.length) {
				miners = Arrays.asList(args[++i].split(","));
			} else {
				Evaluation.logs(args[i]).forEach(logs::putIfAbsent);
			}
		}
		if (logs.isEmpty() || !MINERS.keySet().containsAll(miners)) {
			System.err.println("Usage: [-out <directory>] [-miners <" + String.join(",", MINERS.keySet())
					+ ">] <log.xes or directory of logs>...");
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
					String patterns = "";
					String error = "";
					try {
						// each miner gets its own copy of the log, some change it
						XLog log = new XUniversalParser().parse(file).iterator().next();
						List<AcceptingPetriNet> nets = MINERS.get(miner).discover(context(), log);
						patterns = "" + nets.size();
						File zip = new File(new File(out, name), miner + ".zip");
						zip.getParentFile().mkdirs();
						zip.delete();
						if (!nets.isEmpty()) {
							write(nets, zip);
						}
					} catch (Throwable e) {
						e.printStackTrace();
						error = e.toString();
					}
					String seconds = String.format(Locale.ROOT, "%.1f", (System.currentTimeMillis() - start) / 1000.0);
					System.out.println("== " + name + ": " + miner + ": "
							+ (error.isEmpty() ? patterns + " patterns" : error) + ", " + seconds + " s");
					runs.add(name, file.getPath(), miner, patterns, seconds, error);
					runs.flush();
				}
			}
		}
		// some miners leave threads behind
		System.exit(0);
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
