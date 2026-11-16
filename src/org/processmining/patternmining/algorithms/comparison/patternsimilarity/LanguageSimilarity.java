package org.processmining.patternmining.algorithms.comparison.patternsimilarity;

import java.util.ArrayList;
import java.util.List;

import org.processmining.patternmining.algorithms.comparison.Assignment;
import org.processmining.patternmining.algorithms.comparison.EditDistance;
import org.processmining.patternmining.algorithms.comparison.PatternSimilarity;
import org.processmining.patternmining.core.patterns.Pattern;

/**
 * Matches the words of the two languages one to one such that the matched words are as alike as possible, by
 * {@link EditDistance#similarity}, and returns {@link Assignment#similarity}. Words that stay unmatched therefore
 * lower the similarity.
 */
public class LanguageSimilarity implements PatternSimilarity {

	@Override
	public double similarity(Pattern a, Pattern b) {
		List<List<String>> rows = new ArrayList<>(a.getLanguage());
		List<List<String>> columns = new ArrayList<>(b.getLanguage());
		double[][] similarities = new double[rows.size()][columns.size()];
		for (int i = 0; i < rows.size(); i++) {
			for (int j = 0; j < columns.size(); j++) {
				similarities[i][j] = EditDistance.similarity(rows.get(i), columns.get(j));
			}
		}
		return Assignment.similarity(similarities, rows.size(), columns.size());
	}
}
