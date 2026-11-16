package org.processmining.patternmining.algorithms.comparison.setsimilarity;

import org.processmining.patternmining.algorithms.comparison.SetSimilarity;

import java.util.HashSet;
import java.util.Set;

/** The number of shared elements divided by the number of elements of the two sets together. */
public class Jaccard implements SetSimilarity {

	@Override
	public double similarity(Set<?> a, Set<?> b) {
		if (a.isEmpty() && b.isEmpty()) {
			return 1;
		}
		Set<Object> shared = new HashSet<Object>(a);
		shared.retainAll(b);
		return (double) shared.size() / (a.size() + b.size() - shared.size());
	}
}
