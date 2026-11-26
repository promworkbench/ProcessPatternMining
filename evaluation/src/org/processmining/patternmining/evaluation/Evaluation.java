package org.processmining.patternmining.evaluation;

import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The main class of evaluation.jar: {@code discover} or {@code compare}, then the arguments of that command. Also what
 * both commands share: how logs are found and named.
 */
public class Evaluation {

	public static void main(String[] args) throws Exception {
		String[] rest = args.length == 0 ? args : Arrays.copyOfRange(args, 1, args.length);
		if (args.length > 0 && args[0].equals("discover")) {
			DiscoverPatternSets.main(rest);
		} else if (args.length > 0 && args[0].equals("compare")) {
			ComparePatternSets.main(rest);
		} else {
			System.err.println("Usage: java -jar evaluation.jar <discover|compare> <arguments>;"
					+ " run either without arguments for its usage");
			System.exit(1);
		}
	}

	/**
	 * The event logs in {@code argument}, a log or a directory searched recursively, with their names: their paths from
	 * the argument (of a log argument, its file name) without {@code .xes} or {@code .xes.gz}. Warns if there is none.
	 */
	static Map<File, String> logs(String argument) {
		File root = new File(argument).getAbsoluteFile().toPath().normalize().toFile();
		Map<File, String> logs = new LinkedHashMap<>();
		logs(root, root, logs);
		if (logs.isEmpty()) {
			System.err.println("No event log (.xes, .xes.gz) in " + argument);
		}
		return logs;
	}

	private static void logs(File root, File file, Map<File, String> logs) {
		File[] children = file.listFiles();
		if (children != null) {
			Arrays.sort(children);
			for (File child : children) {
				logs(root, child, logs);
			}
		} else if (file.isFile() && file.getName().toLowerCase().matches(".*\\.xes(\\.gz)?")) {
			String path = file.equals(root) ? file.getName() : root.toPath().relativize(file.toPath()).toString();
			logs.put(file, path.replace('\\', '/').replaceAll("(?i)\\.xes(\\.gz)?$", ""));
		}
	}

	/**
	 * Whether every file has its own name, ignoring case as Windows does for the directories named after them; prints
	 * the files that share one.
	 */
	static boolean unique(Map<File, String> names) {
		Map<String, File> seen = new HashMap<>();
		boolean unique = true;
		for (Map.Entry<File, String> file : names.entrySet()) {
			File other = seen.put(file.getValue().toLowerCase(Locale.ROOT), file.getKey());
			if (other != null) {
				System.err.println(other + " and " + file.getKey() + " are both named " + file.getValue());
				unique = false;
			}
		}
		return unique;
	}

	/** The name of a constant as the arguments and the tables write it. */
	static String id(Enum<?> constant) {
		return constant.name().toLowerCase();
	}
}
