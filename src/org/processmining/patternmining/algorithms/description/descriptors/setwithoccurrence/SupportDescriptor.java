package org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence;

import org.processmining.patternmining.algorithms.description.descriptors.OccurrenceDescriptor;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.Scalar;
import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

/** The fraction of the traces of the log in which at least one pattern occurs. */
public class SupportDescriptor implements OccurrenceDescriptor<Scalar> {

	public static final DescriptorKey<Scalar> KEY = new DescriptorKey<>("support");

	@Override
	public DescriptorKey<Scalar> getKey() {
		return KEY;
	}

	@Override
	public Scalar describe(PatternSetOccurrenceSummary occurrences) {
		ActivityLog log = occurrences.getLog();
		int traces = log.getTraceCount();
		return new Scalar(traces == 0 ? 0 : (double) log.getTraceCount(occurrences.getVariants()) / traces);
	}
}
