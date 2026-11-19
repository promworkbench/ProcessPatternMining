package org.processmining.patternmining.algorithms.comparison.setsimilarity;

import org.processmining.patternmining.algorithms.comparison.SetSimilarity;

import java.util.HashSet;
import java.util.Set;

/** Twice the number of shared elements divided by the sizes of both sets. */
public class Dice implements SetSimilarity {

	@Override
	public <T> double similarity(Set<T> a, Set<T> b) {
		if (a.isEmpty() && b.isEmpty()) {
			return 1;
		}
		Set<T> shared = new HashSet<>(a);
		shared.retainAll(b);
		return 2.0 * shared.size() / (a.size() + b.size());
	}
}
