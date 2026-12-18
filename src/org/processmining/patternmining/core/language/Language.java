package org.processmining.patternmining.core.language;

import java.util.List;
import java.util.Set;

import org.processmining.patternmining.core.patterns.Pattern;

/**
 * Computes the language of one kind of pattern: the activity sequences it allows. Patterns call their implementation
 * from {@link Pattern#getLanguage()}, which keeps only the words of length 1 to {@link #MAX_LENGTH}.
 *
 * @param <P>
 *            the kind of pattern
 */
public interface Language<P extends Pattern> {

	/**
	 * The bound n of the bounded language: {@link Pattern#getLanguage()} keeps the words of length 1 to n. Nets with
	 * loops are also played out only up to this length.
	 */
	int MAX_LENGTH = 10;

	/** @return the activity sequences the pattern allows, the empty one included if it allows it */
	Set<List<String>> compute(P pattern);
}
