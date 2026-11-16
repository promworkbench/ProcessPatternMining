package org.processmining.patternmining.algorithms.description.descriptors.set;

import org.processmining.patternmining.algorithms.description.descriptors.SetDescriptor;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.Scalar;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;

/** The average number of distinct activities per pattern (0 for an empty set). */
public class AveragePatternSizeDescriptor implements SetDescriptor<Scalar> {

	public static final DescriptorKey<Scalar> KEY = new DescriptorKey<>("average-pattern-size");

	@Override
	public DescriptorKey<Scalar> getKey() {
		return KEY;
	}

	@Override
	public Scalar describe(PatternSet set) {
		long total = 0;
		for (Pattern pattern : set.getPatterns()) {
			total += pattern.getAlphabet().size();
		}
		return new Scalar(set.size() == 0 ? 0 : (double) total / set.size());
	}
}
