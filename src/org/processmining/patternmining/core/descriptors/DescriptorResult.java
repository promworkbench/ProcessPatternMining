package org.processmining.patternmining.core.descriptors;

/**
 * The shape of a descriptor result. Code that does not know a descriptor can still handle its result by shape, for
 * example to show, export or compare it. Implementations: {@link Scalar}, {@link Distribution},
 * {@link CumulativeCurve}.
 */
public interface DescriptorResult {
}
