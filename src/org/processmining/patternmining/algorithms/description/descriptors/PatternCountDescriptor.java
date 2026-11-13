package org.processmining.patternmining.algorithms.description.descriptors;

import org.processmining.patternmining.core.patterns.PatternSet;

/** The number of patterns. */
public class PatternCountDescriptor implements SetDescriptor<Integer> {

	@Override
	public Integer describe(PatternSet set) {
		return set.size();
	}
}
