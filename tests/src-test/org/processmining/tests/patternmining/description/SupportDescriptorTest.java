package org.processmining.tests.patternmining.description;

import static org.junit.Assert.assertEquals;
import static org.processmining.tests.patternmining.description.Fixtures.on;

import org.junit.Test;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.SupportDescriptor;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

public class SupportDescriptorTest {

	private static double support(PatternSetOccurrenceSummary occurrences) {
		return new SupportDescriptor().describe(occurrences).getValue();
	}

	@Test
	public void isTheFractionOfTheTracesWithAPattern() {
		// the two traces a b c d e, not x y
		assertEquals(2.0 / 3, support(on("a b")), 1e-9);
		assertEquals(1, support(on("a b", "x y")), 1e-9);
	}

	@Test
	public void countsATraceWithSeveralPatternsOnce() {
		assertEquals(2.0 / 3, support(on("a b", "d e")), 1e-9);
	}

	@Test
	public void setWithoutOccurrencesHasNoSupport() {
		assertEquals(0, support(on("e a")), 1e-9);
		assertEquals(0, support(on()), 1e-9);
	}
}
