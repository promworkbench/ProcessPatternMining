package org.processmining.patternmining.algorithms.comparison.matching;

import org.processmining.patternmining.utils.MatrixUtils;
import org.processmining.patternmining.algorithms.comparison.SimilarityBasedMatchingResult;
import org.processmining.patternmining.algorithms.comparison.SimilarityBasedMatching;

/** Matches a row and a column only if each is the other's {@link BestMatching best match}; one to one. */
public class MutualMatching implements SimilarityBasedMatching {

	private final SimilarityBasedMatching best = SimilarityBasedMatching.best();

	@Override
	public SimilarityBasedMatchingResult match(double[][] similarity) {
		int[] match = best.match(similarity).getColumns();
		int[] back = best.match(MatrixUtils.transpose(similarity)).getColumns();
		for (int i = 0; i < match.length; i++) {
			if (match[i] >= 0 && back[match[i]] != i) {
				match[i] = -1;
			}
		}
		return new SimilarityBasedMatchingResult(similarity, match);
	}
}
