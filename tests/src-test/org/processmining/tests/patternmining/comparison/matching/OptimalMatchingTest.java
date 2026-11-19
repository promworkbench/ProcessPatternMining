package org.processmining.tests.patternmining.comparison.matching;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Random;

import org.junit.Test;
import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatching;

public class OptimalMatchingTest {

	private final SimilarityBasedMatching optimal = SimilarityBasedMatching.optimal();

	@Test
	public void givesTheHighestSumNotEveryRowItsBest() {
		// row 0 and row 1 both like column 1 best; 0.9 + 0.8 + 0.8 beats 1 + 0.7 + 0.8
		assertArrayEquals(new int[] { 1, 0, 2 },
				optimal.match(new double[][] { { 0.6, 0.9, 0.7 }, { 0.8, 1, 0.5 }, { 0.7, 0.8, 0.8 } }).getColumns());
	}

	@Test
	public void theFewerSideIsMatchedCompletely() {
		assertArrayEquals(new int[] { 2 }, optimal.match(new double[][] { { 0.5, 0.6, 0.9 } }).getColumns());
		// more rows than columns: the others stay unmatched
		assertArrayEquals(new int[] { -1, -1, 0 }, optimal.match(new double[][] { { 0.5 }, { 0.6 }, { 0.9 } }).getColumns());
	}

	@Test
	public void nothingToMatch() {
		assertArrayEquals(new int[] { -1, -1 }, optimal.match(new double[2][0]).getColumns());
		assertArrayEquals(new int[0], optimal.match(new double[0][0]).getColumns());
	}

	@Test
	public void matchesTheHighestSumFoundByTryingAll() {
		Random random = new Random(7);
		for (int run = 0; run < 300; run++) {
			int rows = 1 + random.nextInt(5);
			double[][] similarity = new double[rows][1 + random.nextInt(5)];
			for (double[] row : similarity) {
				for (int j = 0; j < row.length; j++) {
					row[j] = random.nextInt(10) / 10.0;
				}
			}
			int[] match = optimal.match(similarity).getColumns();
			double sum = 0;
			for (int i = 0; i < rows; i++) {
				if (match[i] >= 0) {
					sum += similarity[i][match[i]];
				}
			}
			int matched = Math.min(rows, similarity[0].length);
			assertEquals(matched, Arrays.stream(match).filter(column -> column >= 0).count());
			assertEquals(matched, Arrays.stream(match).filter(column -> column >= 0).distinct().count());
			assertEquals(highest(similarity, 0, new boolean[similarity[0].length]), sum, 1e-9);
		}
	}

	@Test
	public void atLeastDropsThePairsBelowTheThreshold() {
		double[][] similarity = { { 0.6, 0.9, 0.7 }, { 0.8, 1, 0.5 }, { 0.7, 0.8, 0.8 } };
		assertArrayEquals(new int[] { 1, -1, -1 }, optimal.match(similarity).atLeast(0.85).getColumns());
	}

	/** The highest sum of a one-to-one matching of the rows from the given one on, found by trying all. */
	private static double highest(double[][] similarity, int row, boolean[] taken) {
		if (row == similarity.length) {
			return 0;
		}
		// the row stays unmatched
		double best = highest(similarity, row + 1, taken);
		for (int j = 0; j < taken.length; j++) {
			if (!taken[j]) {
				taken[j] = true;
				best = Math.max(best, similarity[row][j] + highest(similarity, row + 1, taken));
				taken[j] = false;
			}
		}
		return best;
	}
}
