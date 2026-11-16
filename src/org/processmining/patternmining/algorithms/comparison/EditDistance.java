package org.processmining.patternmining.algorithms.comparison;

import java.util.List;

/**
 * Levenshtein distance between activity sequences, and the similarity derived from it.
 */
public final class EditDistance {

	private EditDistance() {
	}

	/** The minimal number of insertions, deletions and substitutions that turn a into b. */
	public static int distance(List<String> a, List<String> b) {
		int[] previous = new int[b.size() + 1];
		int[] current = new int[b.size() + 1];
		for (int j = 0; j <= b.size(); j++) {
			previous[j] = j;
		}
		for (int i = 1; i <= a.size(); i++) {
			current[0] = i;
			for (int j = 1; j <= b.size(); j++) {
				int substitution = previous[j - 1] + (a.get(i - 1).equals(b.get(j - 1)) ? 0 : 1);
				current[j] = Math.min(substitution, Math.min(previous[j], current[j - 1]) + 1);
			}
			int[] swap = previous;
			previous = current;
			current = swap;
		}
		return previous[b.size()];
	}

	/** 1 minus the distance divided by the length of the longer sequence: 1 for equal sequences, 0 for disjoint ones. */
	public static double similarity(List<String> a, List<String> b) {
		int longest = Math.max(a.size(), b.size());
		return longest == 0 ? 1 : 1 - (double) distance(a, b) / longest;
	}
}
