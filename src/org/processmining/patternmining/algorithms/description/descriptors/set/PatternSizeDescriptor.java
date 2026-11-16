package org.processmining.patternmining.algorithms.description.descriptors.set;

import java.util.HashMap;
import java.util.Map;

import org.processmining.patternmining.algorithms.description.descriptors.SetDescriptor;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.Distribution;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;

/** The number of patterns per size, where the size of a pattern is its number of distinct activities. */
public class PatternSizeDescriptor implements SetDescriptor<Distribution<Integer>> {

	public static final DescriptorKey<Distribution<Integer>> KEY = new DescriptorKey<>("patterns-per-size");

	@Override
	public DescriptorKey<Distribution<Integer>> getKey() {
		return KEY;
	}

	@Override
	public Distribution<Integer> describe(PatternSet set) {
		Map<Integer, Integer> perSize = new HashMap<>();
		for (Pattern pattern : set.getPatterns()) {
			perSize.merge(pattern.getAlphabet().size(), 1, Integer::sum);
		}
		return new Distribution<>(perSize);
	}
}
