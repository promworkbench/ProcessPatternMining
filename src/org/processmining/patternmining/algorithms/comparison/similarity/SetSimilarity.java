package org.processmining.patternmining.algorithms.comparison.similarity;

import java.util.Set;

/** How alike two sets of anything are: 1 for equal sets, also two empty ones, and 0 for sets that share nothing. */
public interface SetSimilarity {

	<T> double similarity(Set<T> a, Set<T> b);
}
