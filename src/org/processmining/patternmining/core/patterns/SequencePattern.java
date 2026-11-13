package org.processmining.patternmining.core.patterns;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.processmining.patternmining.core.language.SequenceLanguage;

/**
 * A totally ordered sequence of activities.
 */
public class SequencePattern extends AbstractPattern {

	private final List<String> activities;

	public SequencePattern(String name, List<String> activities) {
		super(name);
		this.activities = Collections.unmodifiableList(new ArrayList<String>(activities));
	}

	@Override
	protected Set<List<String>> computeLanguage() {
		return new SequenceLanguage().compute(this);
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
}
