package org.processmining.tests.patternmining.description;

import static org.junit.Assert.assertEquals;
import static org.processmining.tests.patternmining.description.Fixtures.on;

import org.junit.Test;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.PrecisionDescriptor;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

public class PrecisionDescriptorTest {

	private static double precision(PatternSetOccurrenceSummary occurrences) {
		return new PrecisionDescriptor().describe(occurrences).getValue();
	}

	@Test
	public void isTheFractionOfTheWordsThatOccur() {
		// a b, b c and x y occur; c a does not
		assertEquals(3.0 / 4, precision(on("a b", "b c", "x y", "c a")), 1e-9);
	}

	@Test
	public void countsAWordOfSeveralPatternsOnce() {
		// the words are a b and c a, as for two patterns
		assertEquals(1.0 / 2, precision(on("a b", "a b", "c a")), 1e-9);
	}

	@Test
	public void emptySetHasNoPrecision() {
		assertEquals(0, precision(on()), 1e-9);
	}
}
