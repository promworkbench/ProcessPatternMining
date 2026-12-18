package org.processmining.patternmining.algorithms.description;

import java.util.Arrays;
import java.util.List;

import org.processmining.patternmining.algorithms.description.descriptors.*;
import org.processmining.patternmining.algorithms.description.descriptors.set.*;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.ActivityCoverageDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.CoverageCurveDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.CoverageDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.PrecisionDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.OccurrenceDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.SupportDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.WordSupportDescriptor;
import org.processmining.patternmining.core.descriptors.DescriptorResult;
import org.processmining.patternmining.core.descriptors.PatternSetDescription;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;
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

	/** The descriptors that need the occurrences of the set in a log. */
	public static List<OccurrenceDescriptor<?>> defaultOccurrenceDescriptors() {
		return Arrays.<OccurrenceDescriptor<?>>asList(new CoverageDescriptor(1), new CoverageDescriptor(2),
				new PrecisionDescriptor(), new SupportDescriptor(), new ActivityCoverageDescriptor(),
				new WordSupportDescriptor(), new CoverageCurveDescriptor(PatternOrdering.byAddedCoverageGreedy()),
				new CoverageCurveDescriptor(PatternOrdering.byOwnCoverage()));
	}

	public static PatternSetDescription describe(PatternSet set) {
		return describe(set, defaultDescriptors());
	}

	/** The description of the set, with what is known from its occurrences in a log. */
	public static PatternSetDescription describe(PatternSetOccurrenceSummary occurrences) {
		return describe(occurrences, defaultDescriptors(), defaultOccurrenceDescriptors());
	}

	public static PatternSetDescription describe(PatternSet set, List<SetDescriptor<?>> descriptors) {
		PatternSetDescription description = new PatternSetDescription(set.getName());
		for (SetDescriptor<?> descriptor : descriptors) {
			run(descriptor, set, description);
		}
		return description;
	}

	public static PatternSetDescription describe(PatternSetOccurrenceSummary occurrences,
			List<SetDescriptor<?>> setDescriptors, List<OccurrenceDescriptor<?>> occurrenceDescriptors) {
		PatternSetDescription description = describe(occurrences.getPatternSet(), setDescriptors);
		for (OccurrenceDescriptor<?> descriptor : occurrenceDescriptors) {
			run(descriptor, occurrences, description);
		}
		return description;
	}

	private static <R extends DescriptorResult> void run(SetDescriptor<R> descriptor, PatternSet set,
			PatternSetDescription description) {
		description.put(descriptor.getKey(), descriptor.describe(set));
	}

	private static <R extends DescriptorResult> void run(OccurrenceDescriptor<R> descriptor,
			PatternSetOccurrenceSummary occurrences, PatternSetDescription description) {
		description.put(descriptor.getKey(), descriptor.describe(occurrences));
	}
}
