package org.processmining.patternmining.algorithms.comparison.setsimilarity;

import org.processmining.patternmining.algorithms.comparison.SetSimilarity;

import java.util.HashSet;
import java.util.Set;

/** Twice the number of shared elements divided by the sizes of both sets. */
public class Dice implements SetSimilarity {

	@Override
	public double similarity(Set<?> a, Set<?> b) {
		if (a.isEmpty() && b.isEmpty()) {
			return 1;
		}
		Set<Object> shared = new HashSet<Object>(a);
		shared.retainAll(b);
		return 2.0 * shared.size() / (a.size() + b.size());
	}
}
