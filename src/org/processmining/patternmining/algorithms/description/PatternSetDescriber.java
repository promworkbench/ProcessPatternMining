package org.processmining.patternmining.algorithms.description;

import java.util.Arrays;
import java.util.List;

import org.processmining.patternmining.algorithms.description.descriptors.*;
import org.processmining.patternmining.core.descriptors.PatternSetDescription;
import org.processmining.patternmining.core.patterns.PatternSet;

/** Runs a list of descriptors on a pattern set and stores their results. */
public final class PatternSetDescriber {

	private PatternSetDescriber() {
	}

	/** The descriptors that need only the set itself. */
	public static List<SetDescriptor<?>> defaultDescriptors() {
		return Arrays.<SetDescriptor<?>>asList(new PatternCountDescriptor(), new AlphabetDescriptor(),
				new AveragePatternSizeDescriptor(), new PatternTypeDescriptor(), new PatternSizeDescriptor());
	}

	public static PatternSetDescription describe(PatternSet set) {
		return describe(set, defaultDescriptors());
	}

	public static PatternSetDescription describe(PatternSet set, List<SetDescriptor<?>> descriptors) {
		PatternSetDescription description = new PatternSetDescription(set.getName());
		for (SetDescriptor<?> descriptor : descriptors) {
			description.put(descriptor.getClass(), descriptor.describe(set));
		}
		return description;
	}
}
