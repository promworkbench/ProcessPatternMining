package org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence;

import java.util.BitSet;

import org.processmining.patternmining.algorithms.description.descriptors.OccurrenceDescriptor;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.Scalar;
import org.processmining.patternmining.core.occurrences.PatternOccurrenceSummary;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

/**
 * The fraction of the events of the log that are part of occurrences of at least {@code k} different patterns: the
 * coverage for 1, the duplicate coverage for 2.
 */
public class CoverageDescriptor implements OccurrenceDescriptor<Scalar> {

	private final int k;

	/**
	 * @param k the number of different patterns an event must be covered by, at least 1
	 */
	public CoverageDescriptor(int k) {
		if (k < 1) {
			throw new IllegalArgumentException("k must be at least 1: " + k);
		}
		this.k = k;
	}

	/** The key of the coverage by at least k patterns; different k have different keys. */
	public static DescriptorKey<Scalar> key(int k) {
		return new DescriptorKey<>("coverage(" + k + ")");
	}

	@Override
	public DescriptorKey<Scalar> getKey() {
		return key(k);
	}

	@Override
	public Scalar describe(PatternSetOccurrenceSummary occurrences) {
		// atLeast[j]: the events covered by more than j of the patterns seen so far
		BitSet[] atLeast = new BitSet[k];
		for (int j = 0; j < k; j++) {
			atLeast[j] = new BitSet();
		}
		for (PatternOccurrenceSummary pattern : occurrences.getPatterns()) {
			for (int j = k - 1; j > 0; j--) {
				BitSet again = (BitSet) pattern.getCoveredEvents().clone();
				again.and(atLeast[j - 1]);
				atLeast[j].or(again);
			}
			atLeast[0].or(pattern.getCoveredEvents());
		}
		return new Scalar(occurrences.getLog().getEventFraction(atLeast[k - 1]));
	}
}
