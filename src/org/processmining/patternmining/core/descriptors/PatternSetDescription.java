package org.processmining.patternmining.core.descriptors;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * The descriptor results computed for one pattern set, stored by {@link DescriptorKey}. Results keep the order in
 * which they were added.
 */
public class PatternSetDescription {

	private final String setName;
	private final Map<DescriptorKey<?>, DescriptorResult> results = new LinkedHashMap<>();

	public PatternSetDescription(String setName) {
		this.setName = setName;
	}

	public String getSetName() {
		return setName;
	}

	public <R extends DescriptorResult> void put(DescriptorKey<R> key, R result) {
		results.put(key, Objects.requireNonNull(result, "result of " + key));
	}

	/** The result stored under the key, or null if it was not computed. */
	@SuppressWarnings("unchecked") // put only accepts an R for a DescriptorKey<R>
	public <R extends DescriptorResult> R get(DescriptorKey<R> key) {
		return (R) results.get(key);
	}

	public boolean contains(DescriptorKey<?> key) {
		return results.containsKey(key);
	}

	/** The keys that have a result, in the order they were added. */
	public Set<DescriptorKey<?>> getKeys() {
		return Collections.unmodifiableSet(results.keySet());
	}
}
