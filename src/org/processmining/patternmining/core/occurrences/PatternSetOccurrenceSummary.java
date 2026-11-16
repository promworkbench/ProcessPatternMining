package org.processmining.patternmining.core.occurrences;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.List;

import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.patterns.PatternSet;

/**
 * Where the patterns of a set occur in a log: the summary of each pattern, in the order of the set.
 */
public class PatternSetOccurrenceSummary {

	private final PatternSet set;
	private final ActivityLog log;
	private final List<PatternOccurrenceSummary> patterns;

	/**
	 * @param patterns
	 *            the summary of each pattern of the set on the log, in the order of the set
	 */
	public PatternSetOccurrenceSummary(PatternSet set, ActivityLog log, List<PatternOccurrenceSummary> patterns) {
		this.set = set;
		this.log = log;
		this.patterns = Collections.unmodifiableList(new ArrayList<>(patterns));
	}

	public PatternSet getPatternSet() {
		return set;
	}

	public ActivityLog getLog() {
		return log;
	}

	/** The summary of each pattern, in the order of the set. */
	public List<PatternOccurrenceSummary> getPatterns() {
		return patterns;
	}

	/** The fraction of all events in the log that are part of an occurrence of at least one pattern. */
	public double getCoverage() {
		BitSet covered = new BitSet();
		for (PatternOccurrenceSummary pattern : patterns) {
			covered.or(pattern.getCoveredEvents());
		}
		return PatternOccurrenceSummary.coverage(log, covered);
	}

	/** The number of traces in which at least one pattern occurs. */
	public int getSupport() {
		BitSet variants = new BitSet();
		for (PatternOccurrenceSummary pattern : patterns) {
			variants.or(pattern.getVariants());
		}
		return PatternOccurrenceSummary.traces(log, variants);
	}

	@Override
	public String toString() {
		return set.getName() + " on " + log.getTraceCount() + " traces";
	}
}
