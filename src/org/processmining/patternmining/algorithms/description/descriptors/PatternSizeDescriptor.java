package org.processmining.patternmining.algorithms.description.descriptors;

import java.util.HashMap;
import java.util.Map;

import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;

/** The number of patterns per size, where the size of a pattern is its number of distinct activities. */
public class PatternSizeDescriptor implements SetDescriptor<Map<Integer, Integer>> {

	@Override
	public Map<Integer, Integer> describe(PatternSet set) {
		Map<Integer, Integer> perSize = new HashMap<>();
		for (Pattern pattern : set.getPatterns()) {
			perSize.merge(pattern.getAlphabet().size(), 1, Integer::sum);
		}
		return perSize;
	}
}
