package org.processmining.tests.patternmining.comparison.matching;

import static org.junit.Assert.assertArrayEquals;

import org.junit.Test;
import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatching;

public class BestMatchingTest {

	private final SimilarityBasedMatching best = SimilarityBasedMatching.best();

	@Test
	public void everyRowTakesItsMostAlikeColumn() {
		// rows 0 and 1 share column 1; row 2 is alike to nothing and takes the first column
		double[][] similarity = { { 0, 1 }, { 0, 0.6 }, { 0, 0 } };
		assertArrayEquals(new int[] { 1, 1, 0 }, best.match(similarity).getColumns());
	}

	@Test
	public void theEarlierColumnWinsATie() {
		assertArrayEquals(new int[] { 1 }, best.match(new double[][] { { 0.2, 0.5, 0.5 } }).getColumns());
	}

	@Test
	public void nothingToMatch() {
		assertArrayEquals(new int[] { -1, -1 }, best.match(new double[2][0]).getColumns());
		assertArrayEquals(new int[0], best.match(new double[0][0]).getColumns());
	}

	@Test
	public void atLeastDropsThePairsBelowTheThreshold() {
		double[][] similarity = { { 0, 1 }, { 0, 0.6 }, { 0, 0 } };
		assertArrayEquals(new int[] { 1, -1, -1 }, best.match(similarity).atLeast(1).getColumns());
		assertArrayEquals(new int[] { 1, 1, -1 }, best.match(similarity).atLeast(0.6).getColumns());
		assertArrayEquals(new int[] { 1, 1, 0 }, best.match(similarity).atLeast(0).getColumns());
	}
}
