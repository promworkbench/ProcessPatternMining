package org.processmining.patternmining.algorithms.comparison.similarity.pattern;

import java.util.ArrayList;
import java.util.List;

import org.processmining.patternmining.utils.EditDistance;
import org.processmining.patternmining.utils.MatrixUtils;
import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatchingResult;
import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarity;
import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatching;
import org.processmining.patternmining.algorithms.comparison.similarity.patternset.MatchedSimilarity;
import org.processmining.patternmining.core.patterns.Pattern;

/**
 * Matches the words of the two languages one to one such that the matched words are as alike as possible, by
 * {@link EditDistance#similarity}, and returns
 * {@link MatchedSimilarity#similarity(SimilarityBasedMatchingResult, SimilarityBasedMatchingResult)}. Words that stay
 * unmatched therefore lower the similarity.
 */
public class LanguageSimilarity implements PatternSimilarity {

	private static final SimilarityBasedMatching MATCHING = SimilarityBasedMatching.optimal();

	@Override
	public double similarity(Pattern a, Pattern b) {
		List<List<String>> rows = new ArrayList<>(a.getLanguage());
		List<List<String>> columns = new ArrayList<>(b.getLanguage());
		if (rows.isEmpty() || columns.isEmpty()) {
			return rows.size() == columns.size() ? 1 : 0;
		}
		double[][] similarities = new double[rows.size()][columns.size()];
		for (int i = 0; i < rows.size(); i++) {
			for (int j = 0; j < columns.size(); j++) {
				similarities[i][j] = EditDistance.similarity(rows.get(i), columns.get(j));
			}
		}
		return MatchedSimilarity.similarity(MATCHING.match(similarities),
				MATCHING.match(MatrixUtils.transpose(similarities)));
	}
}
