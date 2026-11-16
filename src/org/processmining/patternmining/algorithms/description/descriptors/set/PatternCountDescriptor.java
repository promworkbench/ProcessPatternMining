package org.processmining.patternmining.algorithms.description.descriptors.set;

import org.processmining.patternmining.algorithms.description.descriptors.SetDescriptor;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.Scalar;
import org.processmining.patternmining.core.patterns.PatternSet;

/** The number of patterns. */
public class PatternCountDescriptor implements SetDescriptor<Scalar> {

	public static final DescriptorKey<Scalar> KEY = new DescriptorKey<>("pattern-count");

	@Override
	public DescriptorKey<Scalar> getKey() {
		return KEY;
	}

	@Override
	public Scalar describe(PatternSet set) {
		return new Scalar(set.size());
	}
}
