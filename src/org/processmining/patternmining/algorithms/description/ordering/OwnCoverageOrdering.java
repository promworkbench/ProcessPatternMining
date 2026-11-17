package org.processmining.patternmining.algorithms.description.ordering;

import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

import org.processmining.patternmining.algorithms.description.PatternOrdering;
import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.occurrences.PatternOccurrenceSummary;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

/**
 * The patterns by the number of events they cover on their own, most first, the earlier one in the set on ties. What
 * the patterns cover together is not taken into account, so the coverage curve of this order shows how much the
 * patterns that cover the most overlap.
 */
public class OwnCoverageOrdering implements PatternOrdering {

	@Override
	public String getName() {
		return "own-coverage";
	}

	@Override
	public int[] order(PatternSetOccurrenceSummary occurrences) {
		ActivityLog log = occurrences.getLog();
		List<PatternOccurrenceSummary> patterns = occurrences.getPatterns();
		long[] events = new long[patterns.size()];
		for (int i = 0; i < events.length; i++) {
			events[i] = log.getEventCount(patterns.get(i).getCoveredEvents());
		}
		// sorting a sequential stream is stable, which keeps ties in the order of the set
		return IntStream.range(0, events.length).boxed()
				.sorted(Comparator.comparingLong((Integer i) -> events[i]).reversed()).mapToInt(i -> i).toArray();
	}
}
