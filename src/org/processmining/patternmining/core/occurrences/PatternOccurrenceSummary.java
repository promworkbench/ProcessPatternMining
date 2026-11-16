package org.processmining.patternmining.core.occurrences;

import java.util.BitSet;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.patterns.Pattern;

/**
 * Where one pattern occurs in a log, kept as summaries rather than single occurrences: which events are part of an
 * occurrence, and in how many traces each word of the pattern's language occurs. This class only stores them; a finder
 * in {@code algorithms.occurrences} decides what counts as an occurrence.
 */
public class PatternOccurrenceSummary {

	private final Pattern pattern;
	private final ActivityLog log;
	private final BitSet coveredEvents;
	private final Map<List<String>, Integer> wordSupport;
	private final int support;

	/**
	 * @param coveredEvents
	 *            the events that are part of at least one occurrence, by their number in the log
	 * @param wordSupport
	 *            for each word of the pattern's language, the number of traces in which it occurs
	 * @param support
	 *            the number of traces in which the pattern occurs
	 */
	public PatternOccurrenceSummary(Pattern pattern, ActivityLog log, BitSet coveredEvents,
	                                Map<List<String>, Integer> wordSupport, int support) {
		this.pattern = pattern;
		this.log = log;
		this.coveredEvents = (BitSet) coveredEvents.clone();
		this.wordSupport = Collections.unmodifiableMap(new LinkedHashMap<>(wordSupport));
		this.support = support;
	}

	public Pattern getPattern() {
		return pattern;
	}

	public ActivityLog getLog() {
		return log;
	}

	/** Whether the event at this position of the variant is part of at least one occurrence. */
	public boolean isCovered(int variant, int position) {
		return coveredEvents.get(log.getOffset(variant) + position);
	}

	/** The number of traces in which the pattern occurs at least once. */
	public int getSupport() {
		return support;
	}

	/** The fraction of all events in the log that are part of at least one occurrence. */
	public double getCoverage() {
		long covered = 0;
		for (int variant = 0; variant < log.getVariantCount(); variant++) {
			int end = log.getOffset(variant) + log.getVariant(variant).length;
			int inVariant = 0;
			for (int event = coveredEvents.nextSetBit(log.getOffset(variant)); event >= 0
					&& event < end; event = coveredEvents.nextSetBit(event + 1)) {
				inVariant++;
			}
			covered += (long) inVariant * log.getFrequency(variant);
		}
		return log.getEventCount() == 0 ? 0 : (double) covered / log.getEventCount();
	}

	/** For each word of the pattern's language, the number of traces in which it occurs. */
	public Map<List<String>, Integer> getWordSupport() {
		return wordSupport;
	}

	/** The words of the pattern's language that occur in the log. */
	public Set<List<String>> getObservedLanguage() {
		Set<List<String>> observed = new LinkedHashSet<>();
		for (Map.Entry<List<String>, Integer> word : wordSupport.entrySet()) {
			if (word.getValue() > 0) {
				observed.add(word.getKey());
			}
		}
		return observed;
	}

	/** The fraction of the words of the pattern's language that occur in the log. */
	public double getPrecision() {
		return wordSupport.isEmpty() ? 0 : (double) getObservedLanguage().size() / wordSupport.size();
	}
}
