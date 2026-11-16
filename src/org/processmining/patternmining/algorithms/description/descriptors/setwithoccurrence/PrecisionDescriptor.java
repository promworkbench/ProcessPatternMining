package org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence;

import org.processmining.patternmining.algorithms.description.descriptors.OccurrenceDescriptor;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.Scalar;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

/** The fraction of the words of the collective language that occur in the log. */
public class PrecisionDescriptor implements OccurrenceDescriptor<Scalar> {

	public static final DescriptorKey<Scalar> KEY = new DescriptorKey<>("precision");

	@Override
	public DescriptorKey<Scalar> getKey() {
		return KEY;
	}

	@Override
	public Scalar describe(PatternSetOccurrenceSummary occurrences) {
		return new Scalar(occurrences.getPrecision());
	}
}
