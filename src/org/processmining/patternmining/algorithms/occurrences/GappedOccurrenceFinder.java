package org.processmining.patternmining.algorithms.occurrences;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.occurrences.PatternOccurrence;
import org.processmining.patternmining.core.occurrences.PatternOccurrenceSummary;
import org.processmining.patternmining.core.patterns.Pattern;

/**
 * Finds occurrences that may have gaps: a word of the pattern's language occurs in a trace if its activities appear in
 * the trace in the same order, with any events between them, and from its first to its last event it spans at most
 * {@code maxSpan} events. The empty word is never counted as occurring.
 * <p>
 * A trace can contain exponentially many such embeddings, so this finder does not go through them all. For an event
 * and a word position that event could take, it looks only at the embedding through that event with the smallest
 * span. If that one is too long, so is every other, which keeps coverage, support and the word counts exact.
 */
public class GappedOccurrenceFinder implements OccurrenceFinder {

	private final int maxSpan;

	/**
	 * @param maxSpan
	 *            the largest number of events from the first to the last event of an occurrence, both included
	 */
	public GappedOccurrenceFinder(int maxSpan) {
		this.maxSpan = maxSpan;
	}

	@Override
	public PatternOccurrenceSummary find(Pattern pattern, ActivityLog log) {
		BitSet covered = new BitSet();
		BitSet variantsWithPattern = new BitSet();
		Map<List<String>, Integer> wordSupport = new LinkedHashMap<>();
		for (List<String> word : pattern.getLanguage()) {
			int traces = 0;
			int[] activities = encode(word, log);
			if (activities != null) {
				int[] events = new int[activities.length];
				BitSet candidates = variantsWithAll(activities, log);
				for (int v = candidates.nextSetBit(0); v >= 0; v = candidates.nextSetBit(v + 1)) {
					if (cover(activities, log.getVariant(v), log.getOffset(v), covered, events)) {
						traces += log.getFrequency(v);
						variantsWithPattern.set(v);
					}
				}
			}
			wordSupport.put(word, traces);
		}
		int support = 0;
		for (int v = variantsWithPattern.nextSetBit(0); v >= 0; v = variantsWithPattern.nextSetBit(v + 1)) {
			support += log.getFrequency(v);
		}
		return new PatternOccurrenceSummary(pattern, log, covered, wordSupport, support);
	}

	/** For every word, word position and event that could take it, the embedding with the smallest span, if any. */
	@Override
	public List<PatternOccurrence> findIn(Pattern pattern, ActivityLog log, int variant) {
		Set<PatternOccurrence> occurrences = new LinkedHashSet<>();
		int[] trace = log.getVariant(variant);
		for (List<String> word : pattern.getLanguage()) {
			int[] encodedWord = encode(word, log);
			if (encodedWord != null) {
				int[] events = new int[encodedWord.length];
				for (int k = 0; k < encodedWord.length; k++) {
					for (int event = 0; event < trace.length; event++) {
						if (trace[event] == encodedWord[k] && embedThrough(encodedWord, k, trace, event, events)) {
							occurrences.add(new PatternOccurrence(variant, events));
						}
					}
				}
			}
		}
		return new ArrayList<>(occurrences);
	}

	/** The word as activity numbers, or null if it is empty or has an activity that is not in the log. */
	private static int[] encode(List<String> word, ActivityLog log) {
		int[] activities = new int[word.size()];
		for (int i = 0; i < activities.length; i++) {
			activities[i] = log.getActivityId(word.get(i));
			if (activities[i] < 0) {
				return null;
			}
		}
		return activities.length == 0 ? null : activities;
	}

	/** The variants that contain every activity of the word; the word cannot occur in any other. */
	private static BitSet variantsWithAll(int[] word, ActivityLog log) {
		BitSet variants = (BitSet) log.getVariantsWith(word[0]).clone();
		for (int i = 1; i < word.length; i++) {
			variants.and(log.getVariantsWith(word[i]));
		}
		return variants;
	}

	/**
	 * Marks the events of the trace that are part of an occurrence of the word.
	 *
	 * @param offset
	 *            the number of the trace's first event in {@code covered}
	 * @param events
	 *            a buffer of the word's length
	 * @return whether the word occurs in the trace
	 */
	private boolean cover(int[] word, int[] trace, int offset, BitSet covered, int[] events) {
		boolean found = false;
		for (int k = 0; k < word.length; k++) {
			for (int event = 0; event < trace.length; event++) {
				// an event that is already covered needs no embedding of its own once the word is known to occur
				if (trace[event] == word[k] && !(found && covered.get(offset + event))
						&& embedThrough(word, k, trace, event, events)) {
					found = true;
					for (int e : events) {
						covered.set(offset + e);
					}
				}
			}
		}
		return found;
	}

	/**
	 * Embeds the word in the trace with word position k on the given event. Matching the earlier activities as late
	 * as possible and the later ones as early as possible gives the embedding through that event with the smallest
	 * span.
	 *
	 * @param events
	 *            receives the position of each activity of the word
	 * @return whether there is such an embedding within the maximum span
	 */
	private boolean embedThrough(int[] word, int k, int[] trace, int event, int[] events) {
		events[k] = event; // events stores to which position in the trace the activity in the word maps to
		int position = event; // the position of the matched event in the trace
		for (int i = k - 1; i >= 0; i--) { // i is the position of the activity we want to map next in the word
			do {
				position--;
			} while (position >= 0 && event - position < maxSpan && trace[position] != word[i]);
			if (position < 0 || event - position >= maxSpan) {
				return false;
			}
			events[i] = position;
		}
		int first = position;
		position = event;
		for (int i = k + 1; i < word.length; i++) {
			do {
				position++;
			} while (position < trace.length && position - first < maxSpan && trace[position] != word[i]);
			if (position >= trace.length || position - first >= maxSpan) {
				return false;
			}
			events[i] = position;
		}
		return true;
	}
}
