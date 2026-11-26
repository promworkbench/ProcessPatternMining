package org.processmining.patternmining.evaluation;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarityType;
import org.processmining.patternmining.algorithms.occurrences.GappedOccurrenceFinder;

/**
 * The arguments of the compare command: the options, and each log with its pattern sets. Wrong arguments print the
 * usage and stop the command.
 */
final class EvaluationArgumentParsing {

	static final String USAGE = "Arguments: [-out <directory>] [-span <events>] [-thresholds <t1,t2,...>]\n"
			+ "           [-similarities <activity,eventually_follows,language>]\n"
			+ "           [-sets <directory> <log.xes or directory of logs>...]...\n"
			+ "           [-log <log.xes> <set.zip or directory of zips>...]...\n"
			+ "-sets: the -out directory of discover; the sets of a log are the zips in <directory>/<log name>,\n"
			+ "       a log being named by its path from the argument it was found in, as discover names it.\n"
			+ "-log:  one log with its sets, named by their file names.\n"
			+ "Every set of a log is compared with every other set of that log.";

	File out = new File("comparison");
	int span = GappedOccurrenceFinder.DEFAULT_MAX_SPAN;
	double[] thresholds = { 0.5, 0.6, 0.7, 0.8, 0.9, 1 };
	List<PatternSimilarityType> similarities = similarities("activity,eventually_follows,language");
	/** Each log once, with its name. */
	final Map<File, String> logs = new LinkedHashMap<>();
	/** The pattern sets (zips) of each log. */
	final Map<File, List<File>> sets = new LinkedHashMap<>();

	EvaluationArgumentParsing(String[] args) {
		if (args.length == 0) {
			fail("No arguments");
		}
		// the sets of the last -log, to which the arguments after it add
		List<File> setsOfLog = null;
		// the output of discover given by the last -sets, in which the logs of the arguments after it find their sets
		File discovered = null;
		try {
			for (int i = 0; i < args.length; i++) {
				if (!args[i].startsWith("-")) {
					if (setsOfLog != null) {
						File file = new File(args[i]);
						setsOfLog.addAll(file.isDirectory() ? zipsIn(file) : Collections.singletonList(file));
					} else if (discovered != null) {
						addDiscovered(discovered, args[i]);
					} else {
						fail("Cannot read argument " + args[i] + ": give -sets or -log before it");
					}
					continue;
				}
				String option = args[i];
				if (i + 1 == args.length) {
					fail("No value after " + option);
				}
				String value = args[++i];
				switch (option) {
					case "-out" :
						out = new File(value);
						break;
					case "-span" :
						span = Integer.parseInt(value);
						break;
					case "-thresholds" :
						thresholds = Arrays.stream(value.split(",")).mapToDouble(Double::parseDouble).toArray();
						break;
					case "-similarities" :
						similarities = similarities(value);
						break;
					case "-sets" :
						discovered = new File(value);
						setsOfLog = null;
						break;
					case "-log" :
						setsOfLog = addLog(value);
						discovered = null;
						break;
					default :
						fail("Unknown option " + option);
				}
			}
		} catch (NumberFormatException e) {
			fail("Not a number: " + e.getMessage());
		}
		checkNames();
	}

	/** Adds the log of a -log, and returns its sets, to which the arguments after it add. */
	private List<File> addLog(String file) {
		Map<File, String> found = Evaluation.logs(file);
		if (found.size() != 1 || !new File(file).isFile()) {
			fail("-log takes one event log (.xes, .xes.gz), not " + file);
		}
		found.forEach(logs::putIfAbsent);
		return sets.computeIfAbsent(found.keySet().iterator().next(), log -> new ArrayList<>());
	}

	/** Adds the logs in {@code argument}, with the sets that discover wrote for them in {@code discovered}. */
	private void addDiscovered(File discovered, String argument) {
		for (Map.Entry<File, String> log : Evaluation.logs(argument).entrySet()) {
			logs.putIfAbsent(log.getKey(), log.getValue());
			File directory = new File(discovered, log.getValue());
			List<File> zips = zipsIn(directory);
			if (zips.isEmpty()) {
				System.err.println("No pattern sets (.zip) in " + directory);
			}
			sets.computeIfAbsent(log.getKey(), file -> new ArrayList<>()).addAll(zips);
		}
	}

	/**
	 * Removes the sets given twice for a log, and stops if the names in the tables would not tell the logs, or the sets
	 * of a log, apart.
	 */
	private void checkNames() {
		if (logs.isEmpty()) {
			fail("No event log to compare");
		}
		boolean unique = Evaluation.unique(logs);
		for (Map.Entry<File, List<File>> log : sets.entrySet()) {
			Map<File, String> names = new LinkedHashMap<>();
			for (File set : log.getValue()) {
				names.put(set, setName(set));
			}
			unique &= Evaluation.unique(names);
			log.setValue(new ArrayList<>(names.keySet()));
		}
		if (!unique) {
			System.err.println("Rename one of each, or compare them in separate calls");
			System.exit(2);
		}
	}

	/** The name of a set in the tables: its file name without {@code .zip}. */
	static String setName(File zip) {
		return zip.getName().replaceFirst("(?i)\\.zip$", "");
	}

	/** The zips in a directory, none if it does not exist. */
	private static List<File> zipsIn(File directory) {
		File[] zips = directory.listFiles((parent, name) -> name.toLowerCase().endsWith(".zip"));
		if (zips == null) {
			return Collections.emptyList();
		}
		Arrays.sort(zips);
		return Arrays.asList(zips);
	}

	private static List<PatternSimilarityType> similarities(String names) {
		List<PatternSimilarityType> similarities = new ArrayList<>();
		for (String name : names.split(",")) {
			PatternSimilarityType similarity = Arrays.stream(PatternSimilarityType.values())
					.filter(type -> Evaluation.id(type).equals(name)).findFirst().orElse(null);
			if (similarity == null) {
				fail("Unknown similarity " + name);
			}
			similarities.add(similarity);
		}
		return similarities;
	}

	private static void fail(String message) {
		System.err.println(message + "\n" + USAGE);
		System.exit(2);
	}
}
