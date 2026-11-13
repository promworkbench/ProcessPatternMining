package org.processmining.patternmining.core.descriptors;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A descriptor result that counts something per category, such as the number of patterns per type.
 *
 * @param <K>
 *            the category type
 */
public final class Distribution<K> implements DescriptorResult {

	private final Map<K, Integer> counts;

	public Distribution(Map<K, Integer> counts) {
		this.counts = Collections.unmodifiableMap(new LinkedHashMap<>(counts));
	}

	public Map<K, Integer> getCounts() {
		return counts;
	}

	/** The count of the category, 0 if it does not occur. */
	public int getCount(K category) {
		Integer count = counts.get(category);
		return count == null ? 0 : count;
	}

	@Override
	public String toString() {
		return counts.toString();
	}
}
