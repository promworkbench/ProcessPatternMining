package org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence;

import org.processmining.patternmining.algorithms.description.descriptors.OccurrenceDescriptor;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.Scalar;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

/** The fraction of the events of the log that are part of an occurrence of at least one pattern. */
public class CoverageDescriptor implements OccurrenceDescriptor<Scalar> {

	public static final DescriptorKey<Scalar> KEY = new DescriptorKey<>("coverage");

	@Override
	public DescriptorKey<Scalar> getKey() {
		return KEY;
	}

	@Override
	public Scalar describe(PatternSetOccurrenceSummary occurrences) {
		return new Scalar(occurrences.getCoverage());
	}
}
