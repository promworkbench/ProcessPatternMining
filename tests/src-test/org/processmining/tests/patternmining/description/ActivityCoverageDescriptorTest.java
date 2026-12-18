package org.processmining.tests.patternmining.description;

import static org.junit.Assert.assertEquals;
import static org.processmining.tests.patternmining.Fixtures.on;

import org.junit.Test;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.ActivityCoverageDescriptor;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

public class ActivityCoverageDescriptorTest {

	private static double activityCoverage(PatternSetOccurrenceSummary occurrences) {
		return new ActivityCoverageDescriptor().describe(occurrences).getValue();
	}

	@Test
	public void countsTheActivitiesWithACoveredEvent() {
		// the log has the 7 activities a b c d e x y
		assertEquals(2.0 / 7, activityCoverage(on("a b")), 1e-9);
		assertEquals(4.0 / 7, activityCoverage(on("a b", "x y")), 1e-9);
	}

	@Test
	public void activitiesThatAreNeverCoveredDoNotCount() {
		// b a does not occur, so neither a nor b is covered
		assertEquals(0, activityCoverage(on("b a")), 1e-9);
		assertEquals(0, activityCoverage(on()), 1e-9);
	}
}
