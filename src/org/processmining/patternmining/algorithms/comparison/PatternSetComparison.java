package org.processmining.patternmining.algorithms.comparison;

import java.util.BitSet;

import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatchingResult;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;
import org.processmining.patternmining.utils.MatrixUtils;

/**
 * The comparison of two pattern sets on the same log, for one pattern similarity: how alike their patterns are, how
 * they match, and which events they cover. Computed by {@link PatternSetComparator}; the measures read from it.
 */
public class PatternSetComparison {

	private final PatternSetOccurrenceSummary a;
	private final PatternSetOccurrenceSummary b;
	private final double[][] similarities;
	private final SimilarityBasedMatchingResult best;
	private final SimilarityBasedMatchingResult bestBack;
	private final SimilarityBasedMatchingResult mutual;
	private final BitSet sharedEvents;
	private final BitSet onlyA;
	private final BitSet onlyB;

	public PatternSetComparison(PatternSetOccurrenceSummary a, PatternSetOccurrenceSummary b, double[][] similarities,
			SimilarityBasedMatchingResult best, SimilarityBasedMatchingResult bestBack,
			SimilarityBasedMatchingResult mutual, BitSet sharedEvents, BitSet onlyA, BitSet onlyB) {
		this.a = a;
		this.b = b;
		this.similarities = similarities;
		this.best = best;
		this.bestBack = bestBack;
		this.mutual = mutual;
		this.sharedEvents = sharedEvents;
		this.onlyA = onlyA;
		this.onlyB = onlyB;
	}

	public PatternSetOccurrenceSummary getA() {
		return a;
	}

	public PatternSetOccurrenceSummary getB() {
		return b;
	}

	/** The similarity of each pattern of A (rows) with each pattern of B (columns). */
	public double[][] getSimilarities() {
		return similarities;
	}

	/** Each pattern of A with its best match in B. */
	public SimilarityBasedMatchingResult getBest() {
		return best;
	}

	/** Each pattern of B with its best match in A. */
	public SimilarityBasedMatchingResult getBestBack() {
		return bestBack;
	}

	/** The mutual matches, from A's side; from B's side they are the same pairs, see {@link #reversed()}. */
	public SimilarityBasedMatchingResult getMutual() {
		return mutual;
	}

	/** The events covered by both sets. */
	public BitSet getSharedEvents() {
		return (BitSet) sharedEvents.clone();
	}

	/** The events covered by A and not by B. */
	public BitSet getOnlyA() {
		return (BitSet) onlyA.clone();
	}

	/** The events covered by B and not by A. */
	public BitSet getOnlyB() {
		return (BitSet) onlyB.clone();
	}

	/** The same comparison from B's side; nothing is matched again. */
	public PatternSetComparison reversed() {
		return new PatternSetComparison(b, a, MatrixUtils.transpose(similarities), bestBack, best,
				mutual.inverse(bestBack.size()), sharedEvents, onlyB, onlyA);
	}
}
