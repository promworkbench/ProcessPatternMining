package org.processmining.patternmining.core.patterns;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A named set of patterns, possibly of different formalisms.
 */
public class PatternSet {

	private final String name;
	private final List<Pattern> patterns;

	public PatternSet(String name, List<? extends Pattern> patterns) {
		this.name = name;
		this.patterns = Collections.unmodifiableList(new ArrayList<Pattern>(patterns));
	}

	public String getName() {
		return name;
	}

	public List<Pattern> getPatterns() {
		return patterns;
	}

	public int size() {
		return patterns.size();
	}

	@Override
	public String toString() {
		return name + " (" + patterns.size() + " patterns)";
	}
}
