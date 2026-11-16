package org.processmining.patternmining.algorithms.comparison.patternsetsimilarity;

import java.util.List;

import org.processmining.patternmining.algorithms.comparison.Assignment;
import org.processmining.patternmining.algorithms.comparison.PatternSetSimilarity;
import org.processmining.patternmining.algorithms.comparison.PatternSimilarity;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;

/**
 * Matches the patterns of the two sets one to one such that the matched patterns are as alike as possible, and
 * returns {@link Assignment#similarity}. Patterns that stay unmatched therefore lower the similarity.
 */
public class MatchedSimilarity implements PatternSetSimilarity {

	private final PatternSimilarity similarity;

	public MatchedSimilarity(PatternSimilarity similarity) {
		this.similarity = similarity;
	}

	@Override
	public double similarity(PatternSet a, PatternSet b) {
		List<Pattern> rows = a.getPatterns();
		List<Pattern> columns = b.getPatterns();
		double[][] similarities = new double[rows.size()][columns.size()];
		for (int i = 0; i < rows.size(); i++) {
			for (int j = 0; j < columns.size(); j++) {
				similarities[i][j] = similarity.similarity(rows.get(i), columns.get(j));
			}
		}
		return Assignment.similarity(similarities, rows.size(), columns.size());
	}
}
