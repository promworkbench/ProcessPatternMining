package org.processmining.tests.patternmining.description;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.processmining.tests.patternmining.description.Fixtures.on;

import org.junit.Test;
import org.processmining.patternmining.algorithms.description.PatternSetDescriber;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.CoverageDescriptor;
import org.processmining.patternmining.core.descriptors.PatternSetDescription;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

public class CoverageDescriptorTest {

	private static double coverage(PatternSetOccurrenceSummary occurrences, int k) {
		return new CoverageDescriptor(k).describe(occurrences).getValue();
	}

	@Test
	public void countsTheEventsOfAtLeastKPatterns() {
		PatternSetOccurrenceSummary occurrences = on("a b", "b c", "b c d", "x y");
		// a b c d twice and x y
		assertEquals(10.0 / 12, coverage(occurrences, 1), 1e-9);
		// b and c
		assertEquals(4.0 / 12, coverage(occurrences, 2), 1e-9);
		// b
		assertEquals(2.0 / 12, coverage(occurrences, 3), 1e-9);
		assertEquals(0, coverage(occurrences, 4), 1e-9);
	}

	@Test
	public void equalPatternsCoverTheirEventsTwice() {
		assertEquals(4.0 / 12, coverage(on("a b", "a b"), 2), 1e-9);
	}

	@Test
	public void emptySetCoversNothing() {
		assertEquals(0, coverage(on(), 1), 1e-9);
	}

	@Test(expected = IllegalArgumentException.class)
	public void kIsAtLeastOne() {
		new CoverageDescriptor(0);
	}

	@Test
	public void differentKAreStoredSideBySide() {
		assertNotEquals(CoverageDescriptor.key(1), CoverageDescriptor.key(2));
		PatternSetDescription description = PatternSetDescriber.describe(on("a b", "b c"));
		assertEquals(6.0 / 12, description.get(CoverageDescriptor.key(1)).getValue(), 1e-9);
		assertEquals(2.0 / 12, description.get(CoverageDescriptor.key(2)).getValue(), 1e-9);
	}
}
