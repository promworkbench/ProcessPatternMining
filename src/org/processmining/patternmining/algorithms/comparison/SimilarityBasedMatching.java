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

	/** For each row, the column it is matched with, if any. */
	SimilarityBasedMatchingResult match(double[][] similarity);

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
