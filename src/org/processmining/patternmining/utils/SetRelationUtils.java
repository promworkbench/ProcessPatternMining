package org.processmining.patternmining.utils;

import java.util.Set;

/** How two sets of anything relate: what they share. */
public final class SetRelationUtils {

	private SetRelationUtils() {
	}

	/** The number of elements that are in both sets. */
	public static <T> int intersectionSize(Set<T> a, Set<T> b) {
		Set<T> smaller = a.size() <= b.size() ? a : b;
		Set<T> larger = smaller == a ? b : a;
		int shared = 0;
		for (T element : smaller) {
			if (larger.contains(element)) {
				shared++;
			}
		}
		return shared;
	}

	/** The fraction of the elements of a that are also in b; 1 if a is empty. Not symmetric. */
	public static <T> double inclusion(Set<T> a, Set<T> b) {
		return a.isEmpty() ? 1 : (double) intersectionSize(a, b) / a.size();
	}
}
