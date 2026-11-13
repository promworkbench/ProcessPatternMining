package org.processmining.patternmining.core.patterns;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * A totally ordered sequence of activities.
 */
public class SequencePattern implements Pattern {

	private final String name;
	private final List<String> activities;

	public SequencePattern(String name, List<String> activities) {
		this.name = name;
		this.activities = Collections.unmodifiableList(new ArrayList<String>(activities));
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public String getType() {
		return "Sequence";
	}

	@Override
	public Set<String> getAlphabet() {
		return new LinkedHashSet<String>(activities);
	}

	public List<String> getActivities() {
		return activities;
	}

	@Override
	public Set<List<String>> getLanguage(int maxLength) {
		if (activities.size() > maxLength) {
			return Collections.emptySet();
		}
		return Collections.singleton(activities);
	}
}
