package org.processmining.patternmining.algorithms.comparison;

import java.util.List;

import org.processmining.patternmining.core.patterns.Pattern;

/**
 * How alike two patterns are: 1 for patterns that the measure cannot tell apart, 0 for patterns that share nothing.
 * Every measure is symmetric.
 */
public interface PatternSimilarity {

	double similarity(Pattern a, Pattern b);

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
