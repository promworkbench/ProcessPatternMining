package org.processmining.patternmining.algorithms.description.descriptors;

import java.util.HashMap;
import java.util.Map;

import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;

/** The number of patterns per type. */
public class PatternTypeDescriptor implements SetDescriptor<Map<String, Integer>> {

	@Override
	public Map<String, Integer> describe(PatternSet set) {
		Map<String, Integer> perType = new HashMap<>();
		for (Pattern pattern : set.getPatterns()) {
			perType.merge(pattern.getType(), 1, Integer::sum);
		}
		return perType;
	}
}
