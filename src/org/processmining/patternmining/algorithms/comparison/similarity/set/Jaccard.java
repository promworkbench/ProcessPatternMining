package org.processmining.patternmining.algorithms.comparison.similarity.set;

import java.util.Set;

import org.processmining.patternmining.algorithms.comparison.similarity.SetSimilarity;
import org.processmining.patternmining.utils.SetRelationUtils;

/** The number of shared elements divided by the number of elements of the two sets together. */
public class Jaccard implements SetSimilarity {

	@Override
	public <T> double similarity(Set<T> a, Set<T> b) {
		if (a.isEmpty() && b.isEmpty()) {
			return 1;
		}
		int shared = SetRelationUtils.intersectionSize(a, b);
		return (double) shared / (a.size() + b.size() - shared);
	}
}
