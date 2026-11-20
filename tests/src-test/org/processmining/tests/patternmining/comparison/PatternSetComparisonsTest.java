package org.processmining.tests.patternmining.comparison;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.processmining.tests.patternmining.Fixtures.on;

import java.util.Arrays;
import java.util.EnumSet;

import org.junit.Test;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparator;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparison;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparisons;
import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarityType;
import org.processmining.patternmining.algorithms.comparison.similarity.set.Dice;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

public class PatternSetComparisonsTest {

	private final PatternSetOccurrenceSummary a = on("a b", "b c", "x y");
	private final PatternSetOccurrenceSummary b = on("b c", "d e");

	@Test
	public void comparesWithEachSimilarity() {
		Dice dice = new Dice();
		PatternSetComparisons comparisons = PatternSetComparator.compare(a, b,
				Arrays.asList(PatternSimilarityType.values()), dice);
		assertSame(a, comparisons.getA());
		assertSame(b, comparisons.getB());
		assertSame(dice, comparisons.getSetSimilarity());
		assertEquals(EnumSet.allOf(PatternSimilarityType.class), comparisons.getTypes());
		for (PatternSimilarityType type : PatternSimilarityType.values()) {
			PatternSetComparison direct = new PatternSetComparator(type.create(dice)).compare(a, b);
			assertArrayEquals(direct.getSimilarities(), comparisons.get(type).getSimilarities());
		}
	}

	@Test
	public void keepsOnlyTheChosenSimilarities() {
		PatternSetComparisons comparisons = PatternSetComparator.compare(a, b,
				Arrays.asList(PatternSimilarityType.LANGUAGE), new Dice());
		assertEquals(EnumSet.of(PatternSimilarityType.LANGUAGE), comparisons.getTypes());
		assertEquals(null, comparisons.get(PatternSimilarityType.ACTIVITY));
	}

	@Test
	public void reversedComparesFromTheOtherSide() {
		PatternSetComparisons comparisons = PatternSetComparator.compare(a, b,
				Arrays.asList(PatternSimilarityType.values()), new Dice());
		PatternSetComparisons reversed = comparisons.reversed();
		assertSame(b, reversed.getA());
		assertSame(a, reversed.getB());
		assertSame(comparisons.getSetSimilarity(), reversed.getSetSimilarity());
		for (PatternSimilarityType type : PatternSimilarityType.values()) {
			assertSame(b, reversed.get(type).getA());
			assertArrayEquals(comparisons.get(type).getBestBack().getColumns(),
					reversed.get(type).getBest().getColumns());
		}
	}
}
