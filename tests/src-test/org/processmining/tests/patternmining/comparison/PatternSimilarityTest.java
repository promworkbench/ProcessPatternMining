package org.processmining.tests.patternmining.comparison;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Random;

import org.junit.Test;
import org.processmining.patternmining.algorithms.comparison.patternsimilarity.ActivitySimilarity;
import org.processmining.patternmining.algorithms.comparison.Assignment;
import org.processmining.patternmining.algorithms.comparison.patternsetsimilarity.CollectiveSimilarity;
import org.processmining.patternmining.algorithms.comparison.setsimilarity.Dice;
import org.processmining.patternmining.algorithms.comparison.patternsimilarity.EventuallyFollowsSimilarity;
import org.processmining.patternmining.algorithms.comparison.setsimilarity.Jaccard;
import org.processmining.patternmining.algorithms.comparison.patternsimilarity.LanguageSimilarity;
import org.processmining.patternmining.algorithms.comparison.patternsetsimilarity.MatchedSimilarity;
import org.processmining.patternmining.algorithms.comparison.PatternSimilarity;
import org.processmining.patternmining.algorithms.comparison.PatternSetSimilarity;
import org.processmining.patternmining.algorithms.comparison.patternsimilarity.WeightedSimilarity;
import org.processmining.patternmining.core.patterns.EpisodePattern;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;
import org.processmining.patternmining.core.patterns.SequencePattern;

public class PatternSimilarityTest {

	private static Pattern sequence(String activities) {
		return new SequencePattern("s", Arrays.asList(activities.split(" ")));
	}

	/** a, then b and c in any order: the language is a b c and a c b. */
	private static Pattern episode() {
		return new EpisodePattern("e", Arrays.asList("a", "b", "c"),
				Arrays.asList(new int[] { 0, 1 }, new int[] { 0, 2 }));
	}

	@Test
	public void activitySimilarityIsTheOverlapOfTheAlphabets() {
		PatternSimilarity similarity = new ActivitySimilarity(new Dice());
		assertEquals(1, similarity.similarity(sequence("a b c"), sequence("c b a")), 1e-9);
		assertEquals(2.0 * 2 / 5, similarity.similarity(sequence("a b c"), sequence("b c")), 1e-9);
		assertEquals(0, similarity.similarity(sequence("a b"), sequence("x y")), 1e-9);
	}

	@Test
	public void eventuallyFollowsSimilarityLooksAtTheOrder() {
		PatternSimilarity similarity = new EventuallyFollowsSimilarity(new Dice());
		assertEquals(1, similarity.similarity(sequence("a b c"), sequence("a b c")), 1e-9);
		assertEquals(0, similarity.similarity(sequence("a b c"), sequence("c b a")), 1e-9);
		// ab ac bc against ab ac bc cb
		assertEquals(2.0 * 3 / 7, similarity.similarity(sequence("a b c"), episode()), 1e-9);
		// neither has a pair
		assertEquals(1, similarity.similarity(sequence("a"), sequence("b")), 1e-9);
	}

	@Test
	public void languageSimilarityMatchesTheWords() {
		PatternSimilarity similarity = new LanguageSimilarity();
		assertEquals(1, similarity.similarity(sequence("a b c"), sequence("a b c")), 1e-9);
		assertEquals(1, similarity.similarity(episode(), episode()), 1e-9);
		// one substitution in three activities
		assertEquals(2.0 / 3, similarity.similarity(sequence("a b c"), sequence("a b d")), 1e-9);
		// a b c is matched to itself, a c b stays unmatched
		assertEquals(2.0 * 1 / 3, similarity.similarity(sequence("a b c"), episode()), 1e-9);
		assertEquals(similarity.similarity(sequence("a b c"), episode()),
				similarity.similarity(episode(), sequence("a b c")), 1e-9);
		assertEquals(0, similarity.similarity(sequence("a b"), sequence("x y")), 1e-9);
	}

	@Test
	public void weightedSimilarityAveragesByWeight() {
		PatternSimilarity similarity = new WeightedSimilarity().add(new ActivitySimilarity(new Dice()), 3)
				.add(new EventuallyFollowsSimilarity(new Dice()), 1);
		assertEquals(0.75, similarity.similarity(sequence("a b c"), sequence("c b a")), 1e-9);
	}

	@Test
	public void pairwiseIsSymmetricWithOnesOnTheDiagonal() {
		double[][] similarities = new LanguageSimilarity()
				.pairwise(Arrays.asList(sequence("a b c"), sequence("a b d"), episode()));
		for (int i = 0; i < 3; i++) {
			assertEquals(1, similarities[i][i], 1e-9);
			for (int j = 0; j < 3; j++) {
				assertEquals(similarities[i][j], similarities[j][i], 1e-9);
			}
		}
		assertEquals(2.0 / 3, similarities[0][1], 1e-9);
	}

	@Test
	public void jaccardDividesByTheUnion() {
		PatternSimilarity similarity = new ActivitySimilarity(new Jaccard());
		assertEquals(1, similarity.similarity(sequence("a b c"), sequence("c b a")), 1e-9);
		assertEquals(2.0 / 3, similarity.similarity(sequence("a b c"), sequence("b c")), 1e-9);
		assertEquals(0, similarity.similarity(sequence("a b"), sequence("x y")), 1e-9);
	}

	@Test
	public void collectiveSimilarityComparesTheSetsAsOnePattern() {
		PatternSet one = new PatternSet("one", Arrays.asList(sequence("a b"), sequence("b c")));
		PatternSet split = new PatternSet("split", Arrays.asList(sequence("b c"), sequence("a b"), sequence("a b")));
		PatternSet other = new PatternSet("other", Arrays.asList(sequence("a b"), sequence("c d")));
		PatternSetSimilarity activities = new CollectiveSimilarity(new ActivitySimilarity(new Jaccard()));
		PatternSetSimilarity language = new CollectiveSimilarity(new LanguageSimilarity());
		assertEquals(1, activities.similarity(one, split), 1e-9);
		assertEquals(1, language.similarity(one, split), 1e-9);
		// a b c against a b c d
		assertEquals(0.75, activities.similarity(one, other), 1e-9);
		// a b is matched to itself, b c and c d share nothing at the same place
		assertEquals(0.5, language.similarity(one, other), 1e-9);
	}

	@Test
	public void matchedSimilarityPairsThePatterns() {
		PatternSet one = new PatternSet("one", Arrays.asList(sequence("a b"), sequence("b c")));
		PatternSet split = new PatternSet("split", Arrays.asList(sequence("b c"), sequence("a b"), sequence("a b")));
		PatternSet other = new PatternSet("other", Arrays.asList(sequence("x y"), sequence("a b")));
		PatternSetSimilarity similarity = new MatchedSimilarity(new LanguageSimilarity());
		assertEquals(1, similarity.similarity(one, one), 1e-9);
		// two pairs of equal patterns, one a b stays unmatched
		assertEquals(2.0 * 2 / 5, similarity.similarity(one, split), 1e-9);
		assertEquals(similarity.similarity(one, split), similarity.similarity(split, one), 1e-9);
		assertEquals(0.5, similarity.similarity(one, other), 1e-9);
		assertEquals(0, similarity.similarity(one, new PatternSet("empty", Arrays.<Pattern>asList())), 1e-9);
	}

	@Test
	public void assignmentIsTheCheapestOne() {
		assertArrayEquals(new int[] { 1, 0, 2 },
				Assignment.cheapest(new double[][] { { 4, 1, 3 }, { 2, 0, 5 }, { 3, 2, 2 } }));
		assertArrayEquals(new int[] { 2 }, Assignment.cheapest(new double[][] { { 5, 4, 1 } }));
		Random random = new Random(7);
		for (int run = 0; run < 200; run++) {
			int rows = 1 + random.nextInt(5);
			double[][] cost = new double[rows][rows + random.nextInt(3)];
			for (double[] row : cost) {
				for (int j = 0; j < row.length; j++) {
					row[j] = random.nextInt(10);
				}
			}
			int[] columns = Assignment.cheapest(cost);
			double sum = 0;
			for (int i = 0; i < rows; i++) {
				sum += cost[i][columns[i]];
			}
			assertEquals(rows, Arrays.stream(columns).distinct().count());
			assertEquals(cheapest(cost, 0, new boolean[cost[0].length]), sum, 1e-9);
		}
	}

	/** The cheapest assignment of the rows from the given one on, found by trying all. */
	private static double cheapest(double[][] cost, int row, boolean[] taken) {
		if (row == cost.length) {
			return 0;
		}
		double best = Double.POSITIVE_INFINITY;
		for (int j = 0; j < taken.length; j++) {
			if (!taken[j]) {
				taken[j] = true;
				best = Math.min(best, cost[row][j] + cheapest(cost, row + 1, taken));
				taken[j] = false;
			}
		}
		return best;
	}
}
