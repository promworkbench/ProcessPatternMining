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

	/** The activity sequences the pattern allows; computed on the first call. */
	Set<List<String>> getLanguage();
}
