package org.processmining.patternmining.algorithms.description.ordering;

import java.util.BitSet;
import java.util.List;
import java.util.PriorityQueue;

import org.processmining.patternmining.algorithms.description.PatternOrdering;
import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.occurrences.PatternOccurrenceSummary;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

/**
 * Greedy for collective coverage: each next pattern is the one that adds the most covered events to the ones before
 * it, the earlier one in the set on ties. Not always the order whose first patterns cover the most, but close to it and
 * fast.
 */
public class AddedCoverageGreedyOrdering implements PatternOrdering {

	@Override
	public String getName() {
		return "added-coverage-greedy";
	}

	@Override
	public int[] order(PatternSetOccurrenceSummary occurrences) {
		ActivityLog log = occurrences.getLog();
		List<PatternOccurrenceSummary> patterns = occurrences.getPatterns();
		// a pattern never adds more events when more patterns are chosen, so an old count is an upper bound: only the
		// pattern on top has to be counted again before it is chosen
		PriorityQueue<Candidate> queue = new PriorityQueue<>();
		for (int i = 0; i < patterns.size(); i++) {
			queue.add(new Candidate(i, log.getEventCount(patterns.get(i).getCoveredEvents()), 0));
		}
		int[] order = new int[patterns.size()];
		BitSet covered = new BitSet();
		int chosen = 0;
		while (!queue.isEmpty()) {
			Candidate top = queue.poll();
			BitSet events = patterns.get(top.pattern).getCoveredEvents();
			if (top.countedAt < chosen) {
				BitSet added = (BitSet) events.clone();
				added.andNot(covered);
				queue.add(new Candidate(top.pattern, log.getEventCount(added), chosen));
			} else {
				covered.or(events);
				order[chosen++] = top.pattern;
			}
		}
		return order;
	}

	/** A pattern and the number of events it adds, counted when the given number of patterns were chosen. */
	private static final class Candidate implements Comparable<Candidate> {

		final int pattern;
		final long added;
		final int countedAt;

		Candidate(int pattern, long added, int countedAt) {
			this.pattern = pattern;
			this.added = added;
			this.countedAt = countedAt;
		}

		/** The most added events first, the earlier pattern on ties. */
		@Override
		public int compareTo(Candidate other) {
			return added != other.added ? Long.compare(other.added, added) : Integer.compare(pattern, other.pattern);
		}
	}
}
