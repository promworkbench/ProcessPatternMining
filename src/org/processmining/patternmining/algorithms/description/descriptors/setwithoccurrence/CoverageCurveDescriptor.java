package org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence;

import java.util.BitSet;

import org.processmining.patternmining.algorithms.description.PatternOrdering;
import org.processmining.patternmining.algorithms.description.descriptors.OccurrenceDescriptor;
import org.processmining.patternmining.core.descriptors.CumulativeCurve;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.occurrences.PatternOccurrenceSummary;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

/**
 * How the coverage of the log grows with the number of patterns, when the patterns are taken in the order of the given
 * {@link PatternOrdering}.
 */
public class CoverageCurveDescriptor implements OccurrenceDescriptor<CumulativeCurve> {

	private final PatternOrdering ordering;

	public CoverageCurveDescriptor(PatternOrdering ordering) {
		this.ordering = ordering;
	}

	/** The key of the curve of the ordering; curves of different orderings have different keys. */
	public static DescriptorKey<CumulativeCurve> key(PatternOrdering ordering) {
		return new DescriptorKey<>("coverage-curve(" + ordering.getName() + ")");
	}

	@Override
	public DescriptorKey<CumulativeCurve> getKey() {
		return key(ordering);
	}

	@Override
	public CumulativeCurve describe(PatternSetOccurrenceSummary occurrences) {
		int[] order = ordering.order(occurrences);
		double[] coverage = new double[order.length];
		BitSet covered = new BitSet();
		for (int i = 0; i < order.length; i++) {
			covered.or(occurrences.getPatterns().get(order[i]).getCoveredEvents());
			coverage[i] = PatternOccurrenceSummary.coverage(occurrences.getLog(), covered);
		}
		return new CumulativeCurve(order, coverage);
	}
}
