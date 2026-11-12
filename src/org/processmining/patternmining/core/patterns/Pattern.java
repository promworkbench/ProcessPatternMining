package org.processmining.patternmining.core.patterns;

import java.util.List;
import java.util.Set;

/**
 * A pattern of any formalism (sequence, episode, Petri net, ...). Patterns are compared through their language: the
 * set of activity sequences they allow.
 */
public interface Pattern {

	String getName();

	/**
	 * @param maxLength
	 *            sequences longer than this are left out, which keeps the language finite for patterns with loops
	 * @return the activity sequences this pattern allows, each at most {@code maxLength} long
	 */
	Set<List<String>> getLanguage(int maxLength);
}
