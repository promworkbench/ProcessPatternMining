package org.processmining.patternmining.algorithms.comparison.similarity.set;

import java.util.Set;

import org.processmining.patternmining.algorithms.comparison.similarity.SetSimilarity;
import org.processmining.patternmining.utils.SetRelationUtils;

/** Twice the number of shared elements divided by the sizes of both sets. */
public class Dice implements SetSimilarity {

	@Override
	public <T> double similarity(Set<T> a, Set<T> b) {
		if (a.isEmpty() && b.isEmpty()) {
			return 1;
		}
		return 2.0 * SetRelationUtils.intersectionSize(a, b) / (a.size() + b.size());
	}
}
