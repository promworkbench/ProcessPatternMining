package org.processmining.patternmining.algorithms.description.descriptors;

import org.processmining.patternmining.core.patterns.PatternSet;

/**
 * Computes one set-level descriptor. The result is plain data; how it is shown is up to the visualization.
 *
 * @param <R>
 *            the type of the result
 */
public interface SetDescriptor<R> {

	R describe(PatternSet set);
}
