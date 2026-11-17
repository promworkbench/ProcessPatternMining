package org.processmining.patternmining.core.occurrences;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
	public List<PatternOccurrenceSummary> getPatterns() {
		return patterns;
	}

	/** The fraction of all events in the log that are part of an occurrence of at least one pattern. */
	public double getCoverage() {
		return PatternOccurrenceSummary.coverage(log, getCoveredEvents());
	}

	/** The events that are part of an occurrence of at least one pattern, by their number in the log. */
	public BitSet getCoveredEvents() {
		BitSet covered = new BitSet();
		for (PatternOccurrenceSummary pattern : patterns) {
			covered.or(pattern.getCoveredEvents());
		}
		return covered;
	}

	/**
	 * The fraction of all events in the log that are part of occurrences of at least {@code k} patterns: the coverage
	 * for 1, the duplicate coverage for 2.
	 */
	public double getCoverage(int k) {
		// atLeast[j]: the events covered by more than j of the patterns seen so far
		BitSet[] atLeast = new BitSet[k];
		for (int j = 0; j < k; j++) {
			atLeast[j] = new BitSet();
		}
		for (PatternOccurrenceSummary pattern : patterns) {
			for (int j = k - 1; j > 0; j--) {
				BitSet again = (BitSet) pattern.getCoveredEvents().clone();
				again.and(atLeast[j - 1]);
				atLeast[j].or(again);
			}
			atLeast[0].or(pattern.getCoveredEvents());
		}
		return PatternOccurrenceSummary.coverage(log, atLeast[k - 1]);
	}

	/** The words of the collective language of the set that occur in the log. */
	public Set<List<String>> getObservedLanguage() {
		Set<List<String>> observed = new HashSet<>();
		for (PatternOccurrenceSummary pattern : patterns) {
			observed.addAll(pattern.getObservedLanguage());
		}
		return observed;
	}

	/** The fraction of all events in the log that are part of occurrences of at least two patterns. */
	public double getDuplicateCoverage() {
		return PatternOccurrenceSummary.coverage(log, getDuplicateEvents());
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
		return PatternOccurrenceSummary.coverage(log, duplicates);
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

	/** The fraction of the words of the collective language of the set that occur in the log. */
	public double getPrecision() {
		Set<List<String>> words = new HashSet<>();
		Set<List<String>> observed = new HashSet<>();
		for (PatternOccurrenceSummary pattern : patterns) {
			for (Map.Entry<List<String>, Integer> word : pattern.getWordSupport().entrySet()) {
				words.add(word.getKey());
				if (word.getValue() > 0) {
					observed.add(word.getKey());
				}
			}
		}
		return words.isEmpty() ? 0 : (double) observed.size() / words.size();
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
