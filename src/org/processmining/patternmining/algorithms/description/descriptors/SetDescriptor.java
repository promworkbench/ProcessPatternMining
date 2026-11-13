package org.processmining.patternmining.algorithms.description.descriptors;

import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.DescriptorResult;
import org.processmining.patternmining.core.patterns.PatternSet;

/**
 * Computes one set-level descriptor. The result is plain data; how it is shown is up to the visualization.
 *
 * @param <R>
 *            the shape of the result
 */
public interface SetDescriptor<R extends DescriptorResult> {

	/** The key the result is stored under. */
	DescriptorKey<R> getKey();

	R describe(PatternSet set);
}
