package org.processmining.patternmining.core.language;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.processmining.patternmining.core.patterns.SequencePattern;

/** The language of a sequence is the sequence itself. */
public class SequenceLanguage implements Language<SequencePattern> {

	@Override
	public Set<List<String>> compute(SequencePattern pattern) {
		return Collections.singleton(pattern.getActivities());
	}
}
