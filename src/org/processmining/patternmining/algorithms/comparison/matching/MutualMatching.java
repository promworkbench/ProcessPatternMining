package org.processmining.patternmining.algorithms.comparison.matching;

import org.processmining.patternmining.utils.MatrixUtils;
import org.processmining.patternmining.algorithms.comparison.SimilarityBasedMatchingResult;
import org.processmining.patternmining.algorithms.comparison.SimilarityBasedMatching;

/** Matches a row and a column only if each is the other's {@link BestMatching best match}; one to one. */
public class MutualMatching implements SimilarityBasedMatching {

	private final SimilarityBasedMatching best = SimilarityBasedMatching.best();

	@Override
	public SimilarityBasedMatchingResult match(double[][] similarity) {
		return of(similarity, best.match(similarity), best.match(MatrixUtils.transpose(similarity)));
	}

	/**
	 * The same, from the best matches that are already known, so that they are not computed again.
	 *
	 * @param best     the best match of the rows with the columns
	 * @param bestBack the best match of the columns with the rows, on the transposed matrix
	 */
	public static SimilarityBasedMatchingResult of(double[][] similarity, SimilarityBasedMatchingResult best,
			SimilarityBasedMatchingResult bestBack) { // TODO: Probably does not need the similarity matrix
		int[] match = best.getColumns();
		int[] back = bestBack.getColumns();
		for (int i = 0; i < match.length; i++) {
			if (match[i] >= 0 && back[match[i]] != i) {
				match[i] = -1;
			}
		}
		return new SimilarityBasedMatchingResult(similarity, match);
	}
}
