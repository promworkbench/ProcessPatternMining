package org.processmining.patternmining.algorithms.comparison;

import java.util.Set;

/** How alike two sets of anything are: 1 for equal sets, also two empty ones, and 0 for sets that share nothing. */
public interface SetSimilarity {

	double similarity(Set<?> a, Set<?> b);
}
