package org.processmining.tests.patternmining.comparison.matching;

import static org.junit.Assert.assertArrayEquals;

import org.junit.Test;
import org.processmining.patternmining.algorithms.comparison.SimilarityBasedMatching;

public class BestMatchingTest {

	private final SimilarityBasedMatching best = SimilarityBasedMatching.best();

	@Test
	public void everyRowTakesItsMostAlikeColumn() {
		// rows 0 and 1 share column 1; row 2 is alike to nothing and takes the first column
		double[][] similarity = { { 0, 1 }, { 0, 0.6 }, { 0, 0 } };
		assertArrayEquals(new int[] { 1, 1, 0 }, best.match(similarity));
	}

	@Test
	public void theEarlierColumnWinsATie() {
		assertArrayEquals(new int[] { 1 }, best.match(new double[][] { { 0.2, 0.5, 0.5 } }));
	}

	@Test
	public void nothingToMatch() {
		assertArrayEquals(new int[] { -1, -1 }, best.match(new double[2][0]));
		assertArrayEquals(new int[0], best.match(new double[0][0]));
	}

	@Test
	public void atLeastDropsThePairsBelowTheThreshold() {
		double[][] similarity = { { 0, 1 }, { 0, 0.6 }, { 0, 0 } };
		assertArrayEquals(new int[] { 1, -1, -1 }, best.atLeast(1).match(similarity));
		assertArrayEquals(new int[] { 1, 1, -1 }, best.atLeast(0.6).match(similarity));
		assertArrayEquals(new int[] { 1, 1, 0 }, best.atLeast(0).match(similarity));
	}
}
