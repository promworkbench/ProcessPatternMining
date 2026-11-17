package org.processmining.patternmining.algorithms.description;

import org.processmining.patternmining.algorithms.description.ordering.AddedCoverageGreedyOrdering;
import org.processmining.patternmining.algorithms.description.ordering.OwnCoverageOrdering;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

/** Puts the patterns of a set in an order based on their occurrences, such as the order of a coverage curve. */
public interface PatternOrdering {

	/** A short name, which distinguishes the results of descriptors that use different orderings. */
	String getName();

	/** The positions in the set of the patterns, in their new order. */
	int[] order(PatternSetOccurrenceSummary occurrences);

	/** Greedy for collective coverage: each next pattern is the one that adds the most covered events. */
	static PatternOrdering byAddedCoverageGreedy() {
		return new AddedCoverageGreedyOrdering();
	}

	/** The patterns by the number of events they cover on their own, most first. */
	static PatternOrdering byOwnCoverage() {
		return new OwnCoverageOrdering();
	}
}
