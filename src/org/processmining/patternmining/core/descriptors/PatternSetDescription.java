package org.processmining.patternmining.core.descriptors;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * The results of the descriptors computed for one pattern set, keyed by descriptor class. Results keep the order in
 * which the descriptors ran.
 */
public class PatternSetDescription {

	private final String setName;
	private final Map<Class<?>, Object> results = new LinkedHashMap<>();

	public PatternSetDescription(String setName) {
		this.setName = setName;
	}

	public String getSetName() {
		return setName;
	}

	public void put(Class<?> descriptor, Object result) {
		results.put(descriptor, result);
	}

	/** The result of the given descriptor class, or null if it was not computed. */
	public Object get(Class<?> descriptor) {
		return results.get(descriptor);
	}

	/** The descriptor classes that have a result, in the order they ran. */
	public Set<Class<?>> getDescriptors() {
		return Collections.unmodifiableSet(results.keySet());
	}
}
