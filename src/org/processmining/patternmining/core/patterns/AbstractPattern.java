package org.processmining.patternmining.core.patterns;

import java.util.Collections;
import java.util.List;
import java.util.Set;

/** The name and the language, shared by all patterns. The language is computed once, on first use. */
public abstract class AbstractPattern implements Pattern {

	private final String name;
	private Set<List<String>> language;

	protected AbstractPattern(String name) {
		this.name = name;
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public Set<List<String>> getLanguage() {
		if (language == null) {
			language = Collections.unmodifiableSet(computeLanguage());
		}
		return language;
	}

	/** Computes the language, by delegating to the matching {@code core.language} class. */
	protected abstract Set<List<String>> computeLanguage();
}
