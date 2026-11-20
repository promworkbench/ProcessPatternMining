package org.processmining.patternmining.core.occurrences;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.ToDoubleFunction;

import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.patterns.PatternSet;

/**
 * Where the patterns of a set occur in a log: the summary of each pattern, in the order of the set.
 */
public class PatternSetOccurrenceSummary {

	private final PatternSet set;
	private final ActivityLog log;
	private final List<PatternOccurrenceSummary> patterns;
	/** The events that are part of occurrences of at least two patterns; found when first asked for. */
	private BitSet duplicateEvents;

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
	public List<PatternOccurrenceSummary> getPatterns() { // TODO: Rename to getPatternOccurrenceSummaries()?
		return patterns;
	}

	/**
	 * The value of each pattern, in the order of the set, such as
	 * {@code values(PatternOccurrenceSummary::getCoverage)}.
	 */
	public double[] values(ToDoubleFunction<PatternOccurrenceSummary> value) {
		return patterns.stream().mapToDouble(value).toArray();
	}

	/** The events that are part of an occurrence of at least one pattern, by their number in the log. */
	public BitSet getCoveredEvents() {
		BitSet covered = new BitSet();
		for (PatternOccurrenceSummary pattern : patterns) {
			covered.or(pattern.getCoveredEvents());
		}
		return covered;
	}

	/** The variants in which at least one pattern occurs. */
	public BitSet getVariants() {
		BitSet variants = new BitSet();
		for (PatternOccurrenceSummary pattern : patterns) {
			variants.or(pattern.getVariants());
		}
		return variants;
	}

	/** The words of the collective language of the set that occur in the log. */
	public Set<List<String>> getObservedLanguage() {
		Set<List<String>> observed = new HashSet<>();
		for (PatternOccurrenceSummary pattern : patterns) {
			observed.addAll(pattern.getObservedLanguage());
		}
		return observed;
	}

	/**
	 * The fraction of all events in the log that are part of an occurrence of this pattern and of an occurrence of at
	 * least one other pattern.
	 *
	 * @param pattern
	 *            the position of the pattern in the set
	 */
	public double getDuplicateCoverage(int pattern) {
		BitSet duplicates = (BitSet) patterns.get(pattern).getCoveredEvents().clone();
		duplicates.and(getDuplicateEvents());
		return log.getEventFraction(duplicates);
	}

	private BitSet getDuplicateEvents() {
		if (duplicateEvents == null) {
			BitSet covered = new BitSet();
			BitSet duplicates = new BitSet();
			for (PatternOccurrenceSummary pattern : patterns) {
				BitSet again = (BitSet) pattern.getCoveredEvents().clone();
				again.and(covered);
				duplicates.or(again);
				covered.or(pattern.getCoveredEvents());
			}
			duplicateEvents = duplicates;
		}
		return duplicateEvents;
	}

	@Override
	public String toString() {
		return set.getName() + " on " + log.getTraceCount() + " traces";
	}
}
