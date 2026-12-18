package org.processmining.patternmining.core.patterns;

import java.util.List;
import java.util.Set;

/**
 * A pattern of any formalism (sequence, episode, Petri net, ...). Its language is computed by the matching
 * {@code core.language} class on first use and then kept.
 */
public interface Pattern {

	String getName();

	/** The formalism, for display, such as "Sequence" or "Petri net". */
	String getType();

	/** The distinct activities this pattern refers to. */
	Set<String> getAlphabet();

	/**
	 * The bounded language: the activity sequences the pattern allows of length 1 to
	 * {@link org.processmining.patternmining.core.language.Language#MAX_LENGTH Language.MAX_LENGTH}; computed on the
	 * first call. Empty if the pattern allows no such sequence, such as an empty sequence.
	 */
	Set<List<String>> getLanguage();
}
