package org.processmining.patternmining.algorithms.description.descriptors.set;

import java.util.HashMap;
import java.util.Map;

import org.processmining.patternmining.algorithms.description.descriptors.SetDescriptor;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.Distribution;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;

/** The number of patterns per type. */
public class PatternTypeDescriptor implements SetDescriptor<Distribution<String>> {

	public static final DescriptorKey<Distribution<String>> KEY = new DescriptorKey<>("patterns-per-type");

	@Override
	public DescriptorKey<Distribution<String>> getKey() {
		return KEY;
	}

	@Override
	public Distribution<String> describe(PatternSet set) {
		Map<String, Integer> perType = new HashMap<>();
		for (Pattern pattern : set.getPatterns()) {
			perType.merge(pattern.getType(), 1, Integer::sum);
		}
		return new Distribution<>(perType);
	}
}
