package org.processmining.patternmining.algorithms.description.descriptors.set;

import java.util.HashSet;
import java.util.Set;

import org.processmining.patternmining.algorithms.description.descriptors.SetDescriptor;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.Scalar;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;

/** The number of distinct activities used in the set. */
public class ActivityCountDescriptor implements SetDescriptor<Scalar> {

	public static final DescriptorKey<Scalar> KEY = new DescriptorKey<>("activity-count");

	@Override
	public DescriptorKey<Scalar> getKey() {
		return KEY;
	}

	@Override
	public Scalar describe(PatternSet set) {
		Set<String> activities = new HashSet<>();
		for (Pattern pattern : set.getPatterns()) {
			activities.addAll(pattern.getAlphabet());
		}
		return new Scalar(activities.size());
	}
}
