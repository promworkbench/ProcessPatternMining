package org.processmining.patternmining.algorithms.occurrences;

import java.util.List;
import java.util.stream.Collectors;

import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.occurrences.PatternOccurrence;
import org.processmining.patternmining.core.occurrences.PatternOccurrenceSummary;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;

/**
 * Decides where a pattern occurs in a log. Implementations differ in what they count as an occurrence; the result is
 * always stored as {@link PatternOccurrenceSummary}.
 */
public interface OccurrenceFinder {

	PatternOccurrenceSummary find(Pattern pattern, ActivityLog log);

	/**
	 * Lists occurrences of the pattern in one variant, for looking at them. They are not kept for the whole log, which
	 * would not fit in memory for many patterns.
	 */
	List<PatternOccurrence> findIn(Pattern pattern, ActivityLog log, int variant);

	/** The occurrences of every pattern of the set, in the order of the set. Patterns are processed in parallel. */
	default List<PatternOccurrenceSummary> find(PatternSet set, ActivityLog log) {
		return set.getPatterns().parallelStream().map(pattern -> find(pattern, log)).collect(Collectors.toList());
	}
}
