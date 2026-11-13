package org.processmining.patternmining.core.language;

import java.util.List;
import java.util.Set;

import org.processmining.patternmining.core.patterns.Pattern;

/**
 * Computes the language of one kind of pattern: the activity sequences it allows. Patterns call their implementation
 * from {@link Pattern#getLanguage()}.
 *
 * @param <P>
 *            the kind of pattern
 */
public interface Language<P extends Pattern> {

	/** @return the activity sequences the pattern allows */
	Set<List<String>> compute(P pattern);
}
