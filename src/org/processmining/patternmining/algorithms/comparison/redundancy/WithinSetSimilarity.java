package org.processmining.patternmining.algorithms.comparison.redundancy;

import java.util.Arrays;

import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarity;

/**
 * How alike the patterns of one set are to each other: the redundancy of a set. Each pattern m has its best match
 * within the set, bw(m), the highest similarity to a pattern at another position of the set, so that two equal
 * patterns at different positions are redundant (similarity 1). All methods take the symmetric matrix of
 * {@link PatternSimilarity#pairwise(java.util.List)}; its diagonal is ignored.
 */
public final class WithinSetSimilarity {

	private WithinSetSimilarity() {
	}

	/**
	 * For each pattern, bw(m): its highest similarity to a pattern at another position of the set; 0 for the only
	 * pattern of a set. Empty for an empty set.
	 *
	 * @param similarities the similarity of every pair of patterns of the set
	 */
	public static double[] bestWithin(double[][] similarities) {
		double[] best = new double[similarities.length];
		for (int i = 0; i < similarities.length; i++) {
			for (int j = 0; j < similarities.length; j++) {
				if (j != i) {
					best[i] = Math.max(best[i], similarities[i][j]);
				}
			}
		}
		return best;
	}

	/**
	 * The threshold-free redundancy: bw averaged over the patterns of the set. 1 if every pattern has an equal one at
	 * another position; 0 for an empty set and for a set of one pattern.
	 *
	 * @param similarities the similarity of every pair of patterns of the set
	 */
	public static double mean(double[][] similarities) {
		return Arrays.stream(bestWithin(similarities)).average().orElse(0);
	}

	/**
	 * The redundancy: the fraction of the patterns of the set whose best match within the set is at least as alike as
	 * the threshold. 0 for an empty set and for a set of one pattern, which has nothing to be redundant with.
	 *
	 * @param similarities the similarity of every pair of patterns of the set
	 * @param threshold    the similarity from which two patterns count as redundant
	 */
	public static double redundancy(double[][] similarities, double threshold) {
		if (similarities.length < 2) {
			return 0;
		}
		return (double) Arrays.stream(bestWithin(similarities)).filter(best -> best >= threshold).count()
				/ similarities.length;
	}
}
