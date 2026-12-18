package org.processmining.tests.patternmining.comparison;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;

import org.junit.Test;
import org.processmining.patternmining.algorithms.comparison.similarity.pattern.ActivitySimilarity;
import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatching;
import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatchingResult;
import org.processmining.patternmining.algorithms.comparison.similarity.patternset.MatchedSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.set.Dice;
import org.processmining.patternmining.algorithms.comparison.similarity.pattern.EventuallyFollowsSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.set.Jaccard;
import org.processmining.patternmining.algorithms.comparison.similarity.pattern.LanguageSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.PatternSetSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.pattern.WeightedSimilarity;
import org.processmining.patternmining.core.patterns.EpisodePattern;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;
import org.processmining.patternmining.core.patterns.SequencePattern;
import org.processmining.patternmining.utils.MatrixUtils;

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
		PatternSetSimilarity activities = PatternSetSimilarity.collective(new ActivitySimilarity(new Jaccard()));
		PatternSetSimilarity language = PatternSetSimilarity.collective(new LanguageSimilarity());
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
		PatternSetSimilarity similarity = PatternSetSimilarity.matched(new LanguageSimilarity(),
				SimilarityBasedMatching.optimal());
		assertEquals(1, similarity.similarity(one, one), 1e-9);
		// both patterns of one are matched; one a b of split stays unmatched: (1 + 2/3) / 2
		assertEquals((1 + 2.0 / 3) / 2, similarity.similarity(one, split), 1e-9);
		assertEquals(similarity.similarity(one, split), similarity.similarity(split, one), 1e-9);
		assertEquals(0.5, similarity.similarity(one, other), 1e-9);
		PatternSet empty = new PatternSet("empty", Arrays.<Pattern>asList());
		assertEquals(0, similarity.similarity(one, empty), 1e-9);
		assertEquals(0, similarity.similarity(empty, one), 1e-9);
		// with best matches, the second a b has its equal as well
		PatternSetSimilarity best = PatternSetSimilarity.matched(new LanguageSimilarity(),
				SimilarityBasedMatching.best());
		assertEquals(1, best.similarity(one, split), 1e-9);
	}

	@Test
	public void matchedSimilarityFromTheMatchesOfBothSides() {
		// rows: 1, 0.6 and 0 with their best column; columns: 0 and 1 with their best row
		double[][] similarity = { { 0, 1 }, { 0, 0.6 }, { 0, 0 } };
		SimilarityBasedMatchingResult forward = SimilarityBasedMatching.best().match(similarity);
		SimilarityBasedMatchingResult backward = SimilarityBasedMatching.best().match(MatrixUtils.transpose(similarity));
		assertEquals(1.6 / 3, MatchedSimilarity.mean(forward), 1e-9);
		assertEquals(0.5, MatchedSimilarity.mean(backward), 1e-9);
		// all five patterns and their matches, the same from both sides
		assertEquals(2.6 / 5, MatchedSimilarity.similarity(forward, backward), 1e-9);
		assertEquals(2.6 / 5, MatchedSimilarity.similarity(backward, forward), 1e-9);
		// the set similarity: both directions weigh the same
		assertEquals((1.6 / 3 + 0.5) / 2, MatchedSimilarity.average(forward, backward), 1e-9);
		assertEquals((1.6 / 3 + 0.5) / 2, MatchedSimilarity.average(backward, forward), 1e-9);
		// without rows nothing is missing
		assertEquals(1, MatchedSimilarity.mean(SimilarityBasedMatching.best().match(new double[0][])), 1e-9);
	}

	@Test
	public void setSimilarityWeighsBothDirectionsEqually() {
		PatternSet a = new PatternSet("a", Arrays.asList(sequence("a b")));
		PatternSet b = new PatternSet("b", Arrays.asList(sequence("a b"), sequence("c d"), sequence("e f")));
		PatternSetSimilarity similarity = PatternSetSimilarity.matched(new ActivitySimilarity(new Jaccard()),
				SimilarityBasedMatching.best());
		// bm(A, B) = 1, bm(B, A) = 1/3; weighing each direction by its size would give 0.5
		assertEquals(2.0 / 3, similarity.similarity(a, b), 1e-9);
		assertEquals(2.0 / 3, similarity.similarity(b, a), 1e-9);
		// both empty: 1; exactly one empty: 0
		SimilarityBasedMatchingResult none = SimilarityBasedMatching.best().match(new double[0][]);
		SimilarityBasedMatchingResult one = SimilarityBasedMatching.best().match(new double[][] { {} });
		assertEquals(1, MatchedSimilarity.average(none, none), 1e-9);
		assertEquals(0, MatchedSimilarity.average(one, none), 1e-9);
		assertEquals(0, MatchedSimilarity.average(none, one), 1e-9);
	}
}
