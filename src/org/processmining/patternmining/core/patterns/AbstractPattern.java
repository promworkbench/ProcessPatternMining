package org.processmining.patternmining.core.patterns;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.processmining.patternmining.core.language.Language;

/**
 * The name and the bounded language, shared by all patterns. The bounded language is computed once, on first use: the
 * words of the full language of length 1 to {@link Language#MAX_LENGTH}.
 */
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
			Set<List<String>> bounded = new LinkedHashSet<>();
			for (List<String> word : computeLanguage()) {
				if (word.size() >= 1 && word.size() <= Language.MAX_LENGTH) {
					bounded.add(word);
				}
			}
			language = Collections.unmodifiableSet(bounded);
		}
		return language;
	}

	/** Computes the full language, by delegating to the matching {@code core.language} class. */
	protected abstract Set<List<String>> computeLanguage();
}
