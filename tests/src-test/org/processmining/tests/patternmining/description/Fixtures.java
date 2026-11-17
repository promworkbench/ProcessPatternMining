package org.processmining.tests.patternmining.description;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.processmining.patternmining.algorithms.occurrences.GappedOccurrenceFinder;
import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;
import org.processmining.patternmining.core.patterns.SequencePattern;

/** A small log and sequence patterns named after their activities, found on that log. */
final class Fixtures {

	/** a b c d e twice and x y once: 12 events. */
	static final ActivityLog LOG = new ActivityLog(Arrays.asList(word("a b c d e"), word("a b c d e"), word("x y")));

	private Fixtures() {
	}

	static List<String> word(String activities) {
		return Arrays.asList(activities.split(" "));
	}

	/** The sequences on the log; each pattern is named after its activities. */
	static PatternSetOccurrenceSummary on(String... sequences) {
		List<Pattern> patterns = new ArrayList<>();
		for (String sequence : sequences) {
			patterns.add(new SequencePattern(sequence, word(sequence)));
		}
		PatternSet set = new PatternSet("set", patterns);
		return new PatternSetOccurrenceSummary(set, LOG, new GappedOccurrenceFinder(10).find(set, LOG));
	}
}
