package org.processmining.tests.patternmining.comparison;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.processmining.tests.patternmining.Fixtures.LOG;
import static org.processmining.tests.patternmining.Fixtures.on;

import org.junit.Test;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparator;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparison;
import org.processmining.patternmining.algorithms.comparison.similarity.pattern.LanguageSimilarity;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

public class PatternSetComparisonTest {

	private static final PatternSetComparator COMPARATOR = new PatternSetComparator(new LanguageSimilarity());

	@Test
	public void splitsTheCoveredEvents() {
		PatternSetComparison c = COMPARATOR.compare(on("a b", "b c", "x y"), on("b c", "d e"));
		// b c twice is shared; a twice and x y only in A; d e twice only in B
		assertEquals(4, LOG.getEventCount(c.getSharedEvents()));
		assertEquals(4, LOG.getEventCount(c.getOnlyA()));
		assertEquals(4, LOG.getEventCount(c.getOnlyB()));
	}

	@Test
	public void reversedIsTheComparisonFromTheOtherSide() {
		PatternSetOccurrenceSummary a = on("a b", "b c", "x y");
		PatternSetOccurrenceSummary b = on("b c", "d e");
		PatternSetComparison reversed = COMPARATOR.compare(a, b).reversed();
		PatternSetComparison direct = COMPARATOR.compare(b, a);
		assertSame(b, reversed.getA());
		assertSame(a, reversed.getB());
		assertArrayEquals(direct.getSimilarities(), reversed.getSimilarities());
		assertArrayEquals(direct.getBest().getColumns(), reversed.getBest().getColumns());
		assertArrayEquals(direct.getBestBack().getColumns(), reversed.getBestBack().getColumns());
		assertArrayEquals(direct.getMutual().getColumns(), reversed.getMutual().getColumns());
		for (int i = 0; i < direct.getMutual().size(); i++) {
			assertEquals(direct.getMutual().getSimilarity(i), reversed.getMutual().getSimilarity(i), 1e-9);
		}
		assertEquals(direct.getSharedEvents(), reversed.getSharedEvents());
		assertEquals(direct.getOnlyA(), reversed.getOnlyA());
		assertEquals(direct.getOnlyB(), reversed.getOnlyB());
	}
}
