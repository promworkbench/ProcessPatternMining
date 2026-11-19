package org.processmining.tests.patternmining.comparison.overlap;

import static org.junit.Assert.assertEquals;
import static org.processmining.tests.patternmining.Fixtures.on;

import org.junit.Test;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparator;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparison;
import org.processmining.patternmining.algorithms.comparison.overlap.Overlap;
import org.processmining.patternmining.algorithms.comparison.similarity.pattern.LanguageSimilarity;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

public class OverlapTest {

	private static final PatternSetComparator COMPARATOR = new PatternSetComparator(new LanguageSimilarity());

	@Test
	public void countsTheSharedEventsInTheLog() {
		// A covers a b c twice and x y: 8 events; B covers b c d e twice: 8 events; they share b c twice
		PatternSetOccurrenceSummary a = on("a b", "b c", "x y");
		PatternSetComparison ab = COMPARATOR.compare(a, on("b c", "d e"));
		assertEquals(4.0 / 8, Overlap.inclusion(ab), 1e-9);
		assertEquals(4.0 / 8, Overlap.inclusion(ab.reversed()), 1e-9);
		assertEquals(4.0 / 12, Overlap.jaccard(ab), 1e-9);
		// a twice and x y, of the 12 events of the log
		assertEquals(4.0 / 12, Overlap.gain(ab), 1e-9);
		assertEquals(0, Overlap.gain(COMPARATOR.compare(a, a)), 1e-9);
	}
}
