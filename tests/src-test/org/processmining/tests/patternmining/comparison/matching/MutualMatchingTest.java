package org.processmining.tests.patternmining.comparison.matching;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import java.util.Random;

import org.junit.Test;
import org.processmining.patternmining.utils.MatrixUtils;
import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatching;

public class MutualMatchingTest {

	private final SimilarityBasedMatching mutual = SimilarityBasedMatching.mutual();

	@Test
	public void rowAndColumnMustBeEachOthersBest() {
		// row 0 and column 1 are each other's best; row 1 also likes column 1 best, but column 1 prefers row 0; row 2
		// likes column 0 best (on the tie), but column 0 prefers row 0 (on the tie)
		double[][] similarity = { { 0, 1 }, { 0, 0.6 }, { 0, 0 } };
		assertArrayEquals(new int[] { 1, -1, -1 }, mutual.match(similarity).getColumns());
		assertArrayEquals(new int[] { -1, 0 }, mutual.match(MatrixUtils.transpose(similarity)).getColumns());
	}

	@Test
	public void isOneToOneAndTheSameBothWays() {
		Random random = new Random(5);
		for (int run = 0; run < 100; run++) {
			double[][] similarity = new double[1 + random.nextInt(5)][1 + random.nextInt(5)];
			for (double[] row : similarity) {
				for (int j = 0; j < row.length; j++) {
					row[j] = random.nextInt(10) / 10.0;
				}
			}
			int[] match = mutual.match(similarity).getColumns();
			int[] back = mutual.match(MatrixUtils.transpose(similarity)).getColumns();
			for (int i = 0; i < match.length; i++) {
				if (match[i] >= 0) {
					assertEquals(i, back[match[i]]);
				}
			}
			for (int j = 0; j < back.length; j++) {
				if (back[j] >= 0) {
					assertEquals(j, match[back[j]]);
				}
			}
		}
	}

	@Test
	public void atLeastDropsThePairsBelowTheThreshold() {
		double[][] similarity = { { 0.4, 0 }, { 0, 0.9 } };
		assertArrayEquals(new int[] { 0, 1 }, mutual.match(similarity).getColumns());
		assertArrayEquals(new int[] { -1, 1 }, mutual.match(similarity).atLeast(0.5).getColumns());
	}
}
