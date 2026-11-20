package org.processmining.patternmining.algorithms.occurrences;

import java.util.List;
import java.util.stream.Collectors;

import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.occurrences.PatternOccurrence;
import org.processmining.patternmining.core.occurrences.PatternOccurrenceSummary;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;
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
	default PatternSetOccurrenceSummary find(PatternSet set, ActivityLog log) {
		return new PatternSetOccurrenceSummary(set, log,
				set.getPatterns().parallelStream().map(pattern -> find(pattern, log)).collect(Collectors.toList()));
	}

	/** The finder used when none is chosen: gapped occurrences with the default maximum span. */
	static OccurrenceFinder getDefault() {
		return OccurrenceFinder.gapped(GappedOccurrenceFinder.DEFAULT_MAX_SPAN);
	}

	/** Finds occurrences with gaps that span at most {@code maxSpan} events; see {@link GappedOccurrenceFinder}. */
	static OccurrenceFinder gapped(int maxSpan) {
		return new GappedOccurrenceFinder(maxSpan);
	}
}
