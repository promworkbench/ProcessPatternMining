package org.processmining.patternmining.algorithms.comparison.similarity.pattern;

import java.util.LinkedHashMap;
import java.util.Map;

import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarity;
import org.processmining.patternmining.core.patterns.Pattern;

/** The weighted average of other similarities. */
public class WeightedSimilarity implements PatternSimilarity {

	private final Map<PatternSimilarity, Double> weights = new LinkedHashMap<>();

	/** Adds a similarity; the weights do not have to sum to 1. */
	public WeightedSimilarity add(PatternSimilarity similarity, double weight) {
		weights.put(similarity, weight);
		return this;
	}

	@Override
	public double similarity(Pattern a, Pattern b) {
		double sum = 0;
		double weightSum = 0;
		for (Map.Entry<PatternSimilarity, Double> weight : weights.entrySet()) {
			sum += weight.getValue() * weight.getKey().similarity(a, b);
			weightSum += weight.getValue();
		}
		return sum / weightSum;
	}
}
