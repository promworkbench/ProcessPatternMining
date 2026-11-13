package org.processmining.patternmining.algorithms.description.descriptors;

import java.util.HashMap;
import java.util.Map;

import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;

/** For each activity used in the set, the number of patterns that contain it. */
public class AlphabetDescriptor implements SetDescriptor<Map<String, Integer>> {

	@Override
	public Map<String, Integer> describe(PatternSet set) {
		Map<String, Integer> patternsPerActivity = new HashMap<>();
		for (Pattern pattern : set.getPatterns()) {
			for (String activity : pattern.getAlphabet()) {
				patternsPerActivity.merge(activity, 1, Integer::sum);
			}
		}
		return patternsPerActivity;
	}
}
