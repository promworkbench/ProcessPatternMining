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
	private final BitSet variants;
	/** Computed on the first call of {@link #getConfidence()}. */
	private Double confidence;

	/**
	 * @param coveredEvents
	 *            the events that are part of at least one occurrence, by their number in the log
	 * @param wordSupport
	 *            for each word of the pattern's language, the number of traces in which it occurs
	 * @param variants
	 *            the variants in which the pattern occurs
	 */
	public PatternOccurrenceSummary(Pattern pattern, ActivityLog log, BitSet coveredEvents,
	                                Map<List<String>, Integer> wordSupport, BitSet variants) {
		this.pattern = pattern;
		this.log = log;
		this.coveredEvents = (BitSet) coveredEvents.clone();
		this.wordSupport = Collections.unmodifiableMap(new LinkedHashMap<>(wordSupport));
		this.variants = (BitSet) variants.clone();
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
		return log.getTraceCount(variants);
	}

	/** The fraction of the traces of the log in which the pattern occurs at least once; 0 if the log has none. */
	public double getSupportFraction() {
		int traces = log.getTraceCount();
		return traces == 0 ? 0 : (double) getSupport() / traces;
	}

	/** The variants in which the pattern occurs. Must not be changed. */
	public BitSet getVariants() {
		return variants;
	}

	/** The fraction of all events in the log that are part of at least one occurrence. */
	public double getCoverage() {
		return log.getEventFraction(coveredEvents);
	}

	/** The events that are part of at least one occurrence, by their number in the log. Must not be changed. */
	public BitSet getCoveredEvents() {
		return coveredEvents;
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

	/**
	 * Language fit: the fraction of the words of the pattern's bounded language ({@link Pattern#getLanguage()}) that
	 * occur in the log; 0 if the bounded language is empty, for which the framework leaves it undefined.
	 */
	public double getPrecision() {
		return wordSupport.isEmpty() ? 0 : (double) getObservedLanguage().size() / wordSupport.size();
	}

	/**
	 * Confidence (Tax et al. 2016): for each activity a of the pattern's alphabet &Sigma;, c_a is the number of events of
	 * a that the pattern covers divided by the number of events of a in the log; the confidence is their harmonic mean,
	 * |&Sigma;| / &Sigma;_a (1 / c_a). 1 if the pattern covers every event of each of its activities. 0 if some c_a is 0,
	 * which includes an activity that is not in the log, and 0 for an empty alphabet. Computed on the first call.
	 */
	public double getConfidence() {
		if (confidence == null) {
			confidence = computeConfidence();
		}
		return confidence;
	}

	private double computeConfidence() {
		Set<String> alphabet = pattern.getAlphabet();
		if (alphabet.isEmpty()) {
			return 0;
		}
		long[] covered = log.getEventCountPerActivity(coveredEvents);
		double inverses = 0;
		for (String activity : alphabet) {
			int id = log.getActivityId(activity);
			if (id < 0 || covered[id] == 0) {
				return 0;
			}
			inverses += (double) log.getEventCount(id) / covered[id];
		}
		return alphabet.size() / inverses;
	}
}
