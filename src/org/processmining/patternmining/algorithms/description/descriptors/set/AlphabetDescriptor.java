package org.processmining.patternmining.algorithms.description.descriptors.set;

import java.util.HashMap;
import java.util.Map;

import org.processmining.patternmining.algorithms.description.descriptors.SetDescriptor;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.Distribution;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;

/** For each activity used in the set, the number of patterns that contain it. */
public class AlphabetDescriptor implements SetDescriptor<Distribution<String>> {

	public static final DescriptorKey<Distribution<String>> KEY = new DescriptorKey<>("patterns-per-activity");

	@Override
	public DescriptorKey<Distribution<String>> getKey() {
		return KEY;
	}

	@Override
	public Distribution<String> describe(PatternSet set) {
		Map<String, Integer> patternsPerActivity = new HashMap<>();
		for (Pattern pattern : set.getPatterns()) {
			for (String activity : pattern.getAlphabet()) {
				patternsPerActivity.merge(activity, 1, Integer::sum);
			}
		}
		return new Distribution<>(patternsPerActivity);
	}
}
