package org.processmining.patternmining.algorithms.description;

import java.util.Arrays;
import java.util.List;

import org.processmining.patternmining.algorithms.description.descriptors.*;
import org.processmining.patternmining.core.descriptors.DescriptorResult;
import org.processmining.patternmining.core.descriptors.PatternSetDescription;
import org.processmining.patternmining.core.patterns.PatternSet;

/** Runs a list of descriptors on a pattern set and stores their results. */
public final class PatternSetDescriber {

	private PatternSetDescriber() {
	}

	/** The descriptors that need only the set itself. */
	public static List<SetDescriptor<?>> defaultDescriptors() {
		return Arrays.<SetDescriptor<?>>asList(new PatternCountDescriptor(), new ActivityCountDescriptor(),
				new AlphabetDescriptor(),
				new AveragePatternSizeDescriptor(), new PatternTypeDescriptor(), new PatternSizeDescriptor(),
				new LanguageDescriptor());
	}

	public static PatternSetDescription describe(PatternSet set) {
		return describe(set, defaultDescriptors());
	}

	public static PatternSetDescription describe(PatternSet set, List<SetDescriptor<?>> descriptors) {
		PatternSetDescription description = new PatternSetDescription(set.getName());
		for (SetDescriptor<?> descriptor : descriptors) {
			run(descriptor, set, description);
		}
		return description;
	}

	private static <R extends DescriptorResult> void run(SetDescriptor<R> descriptor, PatternSet set,
			PatternSetDescription description) {
		description.put(descriptor.getKey(), descriptor.describe(set));
	}
}
