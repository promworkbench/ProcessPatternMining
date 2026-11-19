package org.processmining.tests.patternmining.comparison.matching;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatching;
import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatchingResult;

public class SimilarityBasedMatchingResultTest {

	/** Rows 0 and 1 are most alike to column 1; row 2 is alike to nothing and takes column 0. */
	private static final double[][] SIMILARITY = { { 0, 1 }, { 0, 0.6 }, { 0, 0 } };

	@Test
	public void keepsTheSimilarityOfEachRowAndItsColumn() {
		SimilarityBasedMatchingResult match = SimilarityBasedMatching.best().match(SIMILARITY);
		assertEquals(3, match.size());
		assertEquals(1, match.getSimilarity(0), 1e-9);
		assertEquals(0.6, match.getSimilarity(1), 1e-9);
		assertEquals(3, match.getMatchedCount());
		assertEquals(1, match.getMatchedFraction(), 1e-9);
	}

	@Test
	public void atLeastKeepsTheSimilarityOfThePairsItKeeps() {
		SimilarityBasedMatchingResult match = SimilarityBasedMatching.best().match(SIMILARITY).atLeast(0.6);
		assertEquals(0.6, match.getSimilarity(1), 1e-9);
		assertEquals(0, match.getSimilarity(2), 1e-9);
		assertEquals(2, match.getMatchedCount());
		assertEquals(2.0 / 3, match.getMatchedFraction(), 1e-9);
		assertEquals(1.0 / 3, SimilarityBasedMatching.best().match(SIMILARITY).atLeast(1).getMatchedFraction(), 1e-9);
	}

	@Test
	public void withoutRowsNothingIsMissing() {
		SimilarityBasedMatchingResult empty = SimilarityBasedMatching.best().match(new double[0][]);
		assertEquals(0, empty.getMatchedCount());
		assertEquals(1, empty.getMatchedFraction(), 1e-9);
	}

	@Test
	public void inverseGivesThePairsFromTheSideOfTheColumns() {
		// only row 0 and column 1 are each other's best
		SimilarityBasedMatchingResult mutual = SimilarityBasedMatching.mutual().match(SIMILARITY);
		SimilarityBasedMatchingResult inverse = mutual.inverse(2);
		assertArrayEquals(new int[] { -1, 0 }, inverse.getColumns());
		assertEquals(0, inverse.getSimilarity(0), 1e-9);
		assertEquals(1, inverse.getSimilarity(1), 1e-9);
	}
}
