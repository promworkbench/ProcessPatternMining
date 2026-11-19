package org.processmining.patternmining.algorithms.comparison.setsimilarity;

import org.processmining.patternmining.algorithms.comparison.SetSimilarity;

import java.util.HashSet;
import java.util.Set;

/** The number of shared elements divided by the number of elements of the two sets together. */
public class Jaccard implements SetSimilarity {

	@Override
	public <T> double similarity(Set<T> a, Set<T> b) {
		if (a.isEmpty() && b.isEmpty()) {
			return 1;
		}
		Set<T> shared = new HashSet<>(a);
		shared.retainAll(b);
		return (double) shared.size() / (a.size() + b.size() - shared.size());
	}
}
