package org.processmining.patternmining.algorithms.comparison.similarity;

import java.util.List;
import java.util.stream.IntStream;

import org.processmining.patternmining.core.patterns.Pattern;

/**
 * How alike two patterns are: 1 for patterns that the measure cannot tell apart, 0 for patterns that share nothing.
 * Every measure is symmetric.
 */
public interface PatternSimilarity {

	double similarity(Pattern a, Pattern b);

	/** The similarity of all pairs built from the two lists. */
	default double[][] pairwise(List<? extends Pattern> rows, List<? extends Pattern> columns) {
		rows.parallelStream().forEach(Pattern::getLanguage);
		columns.parallelStream().forEach(Pattern::getLanguage);
		double[][] similarities = new double[rows.size()][columns.size()];
		IntStream.range(0, rows.size()).parallel().forEach(i -> {
			for (int j = 0; j < columns.size(); j++) {
				similarities[i][j] = similarity(rows.get(i), columns.get(j));
			}
		});
		return similarities;
	}

	/** The similarity of every pair of the patterns. */
	default double[][] pairwise(List<? extends Pattern> patterns) {
		double[][] similarities = new double[patterns.size()][patterns.size()];
		for (int i = 0; i < patterns.size(); i++) {
			for (int j = 0; j <= i; j++) {
				similarities[i][j] = similarities[j][i] = similarity(patterns.get(i), patterns.get(j));
			}
		}
		return similarities;
	}
}
