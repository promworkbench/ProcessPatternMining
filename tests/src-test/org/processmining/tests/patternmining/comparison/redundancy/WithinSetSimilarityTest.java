package org.processmining.tests.patternmining.comparison.redundancy;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;
import org.processmining.patternmining.algorithms.comparison.redundancy.WithinSetSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.pattern.ActivitySimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.set.Jaccard;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.SequencePattern;
import org.processmining.tests.patternmining.Fixtures;

public class WithinSetSimilarityTest {

	private static final PatternSimilarity SIMILARITY = new ActivitySimilarity(new Jaccard());

	private static double[][] pairwise(String... sequences) {
		List<Pattern> patterns = new ArrayList<>();
		for (String sequence : sequences) {
			patterns.add(new SequencePattern(sequence, Fixtures.word(sequence)));
		}
		return SIMILARITY.pairwise(patterns);
	}

	@Test
	public void eachPatternHasItsBestMatchWithinTheSet() {
		// a b and a b c share 2 of 3 activities; x y shares none
		double[][] similarities = pairwise("a b", "a b c", "x y");
		assertArrayEquals(new double[] { 2.0 / 3, 2.0 / 3, 0 }, WithinSetSimilarity.bestWithin(similarities), 1e-9);
		assertEquals(4.0 / 9, WithinSetSimilarity.mean(similarities), 1e-9);
		assertEquals(2.0 / 3, WithinSetSimilarity.redundancy(similarities, 0.6), 1e-9);
		assertEquals(0, WithinSetSimilarity.redundancy(similarities, 0.7), 1e-9);
	}

	@Test
	public void equalPatternsAtDifferentPositionsAreRedundant() {
		double[][] similarities = pairwise("a b", "a b");
		assertEquals(1, WithinSetSimilarity.mean(similarities), 1e-9);
		assertEquals(1, WithinSetSimilarity.redundancy(similarities, 1), 1e-9);
	}

	@Test
	public void aSingleOrNoPatternIsNotRedundant() {
		double[][] single = pairwise("a b");
		assertArrayEquals(new double[] { 0 }, WithinSetSimilarity.bestWithin(single), 1e-9);
		assertEquals(0, WithinSetSimilarity.mean(single), 1e-9);
		assertEquals(0, WithinSetSimilarity.redundancy(single, 0.5), 1e-9);
		assertEquals(0, WithinSetSimilarity.redundancy(single, 0), 1e-9);
		assertEquals(0, WithinSetSimilarity.mean(new double[0][]), 1e-9);
		assertEquals(0, WithinSetSimilarity.redundancy(new double[0][], 0.5), 1e-9);
	}
}
