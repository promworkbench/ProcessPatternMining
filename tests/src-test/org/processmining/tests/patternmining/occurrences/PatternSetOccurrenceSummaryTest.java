package org.processmining.tests.patternmining.occurrences;

import static org.junit.Assert.assertArrayEquals;
import static org.processmining.tests.patternmining.Fixtures.on;

import org.junit.Test;
import org.processmining.patternmining.core.occurrences.PatternOccurrenceSummary;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

public class PatternSetOccurrenceSummaryTest {

	/** On the log of 12 events in 3 traces: a b c d e twice and x y once. */
	private final PatternSetOccurrenceSummary set = on("a b", "x y", "a q");

	@Test
	public void valuesFollowTheOrderOfTheSet() {
		assertArrayEquals(new double[] { 4 / 12.0, 2 / 12.0, 0 },
				set.values(PatternOccurrenceSummary::getCoverage), 1e-9);
		assertArrayEquals(new double[] { 1, 1, 0 }, set.values(PatternOccurrenceSummary::getPrecision), 1e-9);
	}

	@Test
	public void supportFractionIsTheShareOfTheTraces() {
		assertArrayEquals(new double[] { 2 / 3.0, 1 / 3.0, 0 },
				set.values(PatternOccurrenceSummary::getSupportFraction), 1e-9);
	}
}
