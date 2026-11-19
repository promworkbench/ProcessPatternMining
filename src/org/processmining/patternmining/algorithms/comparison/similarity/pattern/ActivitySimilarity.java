package org.processmining.patternmining.algorithms.comparison.similarity.pattern;

import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.SetSimilarity;
import org.processmining.patternmining.core.patterns.Pattern;

/** The similarity of the activities of the two patterns. */
public class ActivitySimilarity implements PatternSimilarity {

	private final SetSimilarity sets;

	public ActivitySimilarity(SetSimilarity sets) {
		this.sets = sets;
	}

	@Override
	public double similarity(Pattern a, Pattern b) {
		return sets.similarity(a.getAlphabet(), b.getAlphabet());
	}
}
