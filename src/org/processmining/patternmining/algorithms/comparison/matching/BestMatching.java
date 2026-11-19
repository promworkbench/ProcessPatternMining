package org.processmining.patternmining.algorithms.comparison.matching;

import java.util.Arrays;

import org.processmining.patternmining.algorithms.comparison.SimilarityBasedMatchingResult;
import org.processmining.patternmining.algorithms.comparison.SimilarityBasedMatching;

/** Matches every row with the column it is most alike, the earlier one on ties. Several rows may share a column. */
public class BestMatching implements SimilarityBasedMatching {

	@Override
	public SimilarityBasedMatchingResult match(double[][] similarity) {
		int[] match = new int[similarity.length];
		for (int i = 0; i < match.length; i++) {
			if (similarity[i].length == 0) {
				Arrays.fill(match, -1);
				break;
			}
			for (int j = 1; j < similarity[i].length; j++) {
				if (similarity[i][j] > similarity[i][match[i]]) {
					match[i] = j;
				}
			}
		}
		return new SimilarityBasedMatchingResult(similarity, match);
	}
}
