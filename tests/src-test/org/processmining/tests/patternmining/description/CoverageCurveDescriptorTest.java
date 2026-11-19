package org.processmining.tests.patternmining.description;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.processmining.tests.patternmining.description.Fixtures.on;

import org.junit.Test;
import org.processmining.patternmining.algorithms.description.PatternOrdering;
import org.processmining.patternmining.algorithms.description.PatternSetDescriber;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.CoverageCurveDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.CoverageDescriptor;
import org.processmining.patternmining.core.descriptors.CumulativeCurve;
import org.processmining.patternmining.core.descriptors.PatternSetDescription;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

public class CoverageCurveDescriptorTest {

	private final PatternSetOccurrenceSummary occurrences = on("a b", "b c", "b c d", "x y", "d e");

	@Test
	public void addedCoverageCurveGrowsByWhatEachNextPatternAdds() {
		CumulativeCurve curve = new CoverageCurveDescriptor(PatternOrdering.byAddedCoverageGreedy()).describe(occurrences);
		assertEquals(5, curve.size());
		// b c d, a b, x y, d e, b c
		double[] coverage = { 6.0 / 12, 8.0 / 12, 10.0 / 12, 1, 1 };
		for (int i = 1; i <= 5; i++) {
			assertEquals(coverage[i - 1], curve.getValue(i), 1e-9);
		}
		assertEquals(2, curve.getPattern(1));
		assertEquals(new CoverageDescriptor(1).describe(occurrences).getValue(), curve.getValue(curve.size()), 1e-9);
	}

	@Test
	public void ownCoverageCurveShowsTheOverlapOfTheLargestPatterns() {
		CumulativeCurve curve = new CoverageCurveDescriptor(PatternOrdering.byOwnCoverage()).describe(occurrences);
		// b c d, a b, b c: b c covers 4 events on its own, but adds nothing; d e, x y
		double[] coverage = { 6.0 / 12, 8.0 / 12, 8.0 / 12, 10.0 / 12, 1 };
		for (int i = 1; i <= 5; i++) {
			assertEquals(coverage[i - 1], curve.getValue(i), 1e-9);
		}
	}

	@Test
	public void positionIsWhereThePatternComesInTheOrder() {
		CumulativeCurve curve = new CoverageCurveDescriptor(PatternOrdering.byAddedCoverageGreedy()).describe(occurrences);
		for (int i = 1; i <= curve.size(); i++) {
			assertEquals(i, curve.getPosition(curve.getPattern(i)));
		}
		// b c comes last
		assertEquals(5, curve.getPosition(1));
	}

	@Test
	public void curvesOfDifferentOrderingsAreStoredSideBySide() {
		assertNotEquals(CoverageCurveDescriptor.key(PatternOrdering.byAddedCoverageGreedy()),
				CoverageCurveDescriptor.key(PatternOrdering.byOwnCoverage()));
		PatternSetDescription description = PatternSetDescriber.describe(occurrences);
		assertEquals(5, description.get(CoverageCurveDescriptor.key(PatternOrdering.byAddedCoverageGreedy())).size());
		assertEquals(5, description.get(CoverageCurveDescriptor.key(PatternOrdering.byOwnCoverage())).size());
	}

	@Test
	public void emptySetHasAnEmptyCurve() {
		assertEquals(0, new CoverageCurveDescriptor(PatternOrdering.byAddedCoverageGreedy()).describe(on()).size());
	}
}
