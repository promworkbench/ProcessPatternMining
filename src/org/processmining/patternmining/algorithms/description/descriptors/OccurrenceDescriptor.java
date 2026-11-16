package org.processmining.patternmining.algorithms.description.descriptors;

import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.DescriptorResult;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

/**
 * Computes one set-level descriptor that needs the occurrences of the set in a log. The result is plain data; how it
 * is shown is up to the visualization.
 *
 * @param <R>
 *            the shape of the result
 */
public interface OccurrenceDescriptor<R extends DescriptorResult> {

	/** The key the result is stored under. */
	DescriptorKey<R> getKey();

	R describe(PatternSetOccurrenceSummary occurrences);
}
