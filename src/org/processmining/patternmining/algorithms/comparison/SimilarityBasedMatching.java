package org.processmining.patternmining.algorithms.comparison;

import org.processmining.patternmining.algorithms.comparison.matching.BestMatching;
import org.processmining.patternmining.algorithms.comparison.matching.MutualMatching;
import org.processmining.patternmining.algorithms.comparison.matching.OptimalMatching;
import org.processmining.patternmining.utils.MatrixUtils;

/**
 * Pairs the rows of a similarity matrix with its columns. A matching goes from the rows to the columns; for the other
 * direction, give it the {@link MatrixUtils#transpose transposed} matrix.
 */
public interface SimilarityBasedMatching {

	/** For each row, the column it is matched with, or -1 if it stays unmatched. */
	int[] match(double[][] similarity);

	/** The same matching, without the pairs that are less alike than the threshold. */
	default SimilarityBasedMatching atLeast(double threshold) {
		return similarity -> {
			int[] match = match(similarity);
			for (int i = 0; i < match.length; i++) {
				if (match[i] >= 0 && similarity[i][match[i]] < threshold) {
					match[i] = -1;
				}
			}
			return match;
		};
	}

	static SimilarityBasedMatching best() {
		return new BestMatching();
	}

	static SimilarityBasedMatching mutual() {
		return new MutualMatching();
	}

	static SimilarityBasedMatching optimal() {
		return new OptimalMatching();
	}
}
