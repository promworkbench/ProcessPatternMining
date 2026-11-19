package org.processmining.patternmining.algorithms.comparison.preference;

import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatching;

import java.util.Arrays;

/**
 * Which of two pattern sets a criterion prefers, given the value of each pattern on that criterion; higher values are
 * better. A pattern wins against another with a lower value and half wins against one with the same value.
 */
public final class Preference {

	private Preference() {
	}

	/**
	 * Probability of superiority: the fraction of wins of a over all pairs of a pattern of a and a pattern of b. 0.5
	 * means no preference; the two directions add up to 1.
	 */
	public static double superiority(double[] a, double[] b) {
		double[] sorted = b.clone();
		Arrays.sort(sorted);
		double wins = 0;
		for (double value : a) {
			int lower = count(sorted, value, false);
			wins += lower + (count(sorted, value, true) - lower) / 2.0;
		}
		return wins / ((double) a.length * b.length);
	}

	/** The number of values that are lower than the given one, or not higher. */
	private static int count(double[] sorted, double value, boolean orEqual) {
		int from = 0;
		int to = sorted.length;
		while (from < to) {
			int middle = (from + to) >>> 1;
			if (sorted[middle] < value || orEqual && sorted[middle] == value) {
				from = middle + 1;
			} else {
				to = middle;
			}
		}
		return from;
	}

	/**
	 * Dominance: the fraction of wins of a over the matched pairs, usually of a one-to-one
	 * {@link SimilarityBasedMatching}. Not a number if nothing is
	 * matched.
	 *
	 * @param match
	 *            for each position in a, the matched position in b, or -1
	 */
	public static double dominance(double[] a, double[] b, int[] match) {
		double wins = 0;
		int pairs = 0;
		for (int i = 0; i < match.length; i++) {
			if (match[i] >= 0) {
				wins += a[i] > b[match[i]] ? 1 : a[i] == b[match[i]] ? 0.5 : 0;
				pairs++;
			}
		}
		return pairs == 0 ? Double.NaN : wins / pairs;
	}
}
