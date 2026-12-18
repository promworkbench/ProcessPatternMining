package org.processmining.patternmining.algorithms.comparison.similarity.patternset;

import org.processmining.patternmining.algorithms.comparison.similarity.set.Dice;
import org.processmining.patternmining.utils.MatrixUtils;
import org.processmining.patternmining.utils.SetRelationUtils;
import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatchingResult;
import org.processmining.patternmining.algorithms.comparison.similarity.PatternSetSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarity;
import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatching;
import org.processmining.patternmining.core.patterns.PatternSet;

/**
 * Matches the patterns of the two sets, in both directions, and returns the best-match similarity of A in B and of B in
 * A, averaged: 1 if every pattern has an equal one in the other set. Patterns that stay unmatched lower the similarity.
 * Both directions weigh the same, whatever the sizes of the sets.
 * <p>
 * This is the set similarity of the framework, sim(A, B) = &frac12; (bm(A, B) + bm(B, A)), computed by
 * {@link #average}. The static {@link #similarity(SimilarityBasedMatchingResult, SimilarityBasedMatchingResult)}
 * weighs each direction by its size instead; it compares the words of two languages ({@code LanguageSimilarity}) and is
 * a different measure.
 */
public class MatchedSimilarity implements PatternSetSimilarity {

	private final PatternSimilarity similarity;
	private final SimilarityBasedMatching matching;

	public MatchedSimilarity(PatternSimilarity similarity, SimilarityBasedMatching matching) {
		this.similarity = similarity;
		this.matching = matching;
	}

	@Override
	public double similarity(PatternSet a, PatternSet b) {
		if (a.size() == 0 || b.size() == 0) {
			return a.size() == b.size() ? 1 : 0;
		}
		double[][] similarities = similarity.pairwise(a.getPatterns(), b.getPatterns());
		return average(matching.match(similarities), matching.match(MatrixUtils.transpose(similarities)));
	}

	/**
	 * The set similarity of the framework: the {@link #mean mean} similarity of the rows with their match and that of
	 * the columns with theirs, averaged, so that both directions weigh the same. Symmetric. 1 if every row and every
	 * column has an equal match; 1 if both are empty, 0 if exactly one is.
	 *
	 * @param forward  the match of the rows with the columns
	 * @param backward the match of the columns with the rows, on the transposed matrix
	 */
	public static double average(SimilarityBasedMatchingResult forward, SimilarityBasedMatchingResult backward) {
		int rows = forward.size();
		int columns = backward.size();
		if (rows == 0 || columns == 0) {
			return rows == columns ? 1 : 0;
		}
		return (mean(forward) + mean(backward)) / 2;
	}

	/**
	 * For any matrix, such as the words of two languages, from its match in both directions: the summed similarity of
	 * the pairs of both divided by the number of rows and columns, so that each direction weighs by its size. 1 if both
	 * are empty, 0 if one is. Not the set similarity of the framework, which is {@link #average}.
	 * <p>
	 * The approximate version of {@link Dice Dice}:
	 * for two sets, with a similarity of 1 for equal elements and 0 for different ones, it is Dice.
	 *
	 * @param forward  the match of the rows with the columns
	 * @param backward the match of the columns with the rows, on the transposed matrix
	 */
	public static double similarity(SimilarityBasedMatchingResult forward, SimilarityBasedMatchingResult backward) {
		int rows = forward.size();
		int columns = backward.size();
		if (rows == 0 || columns == 0) {
			return rows == columns ? 1 : 0;
		}
		return (sum(forward) + sum(backward)) / (rows + columns);
	}

	/**
	 * One direction only: the similarity of each row and its match, 0 if it has none, averaged over the rows; 1 if there
	 * are no rows. Not symmetric.
	 * <p>
	 * The approximate version of {@link SetRelationUtils#inclusion inclusion}: for two sets, with a similarity of 1 for
	 * equal elements and 0 for different ones, it is the fraction of the elements of the first set that are also in the
	 * second.
	 */
	public static double mean(SimilarityBasedMatchingResult match) {
		return match.size() == 0 ? 1 : sum(match) / match.size();
	}

	private static double sum(SimilarityBasedMatchingResult match) {
		double sum = 0;
		for (int i = 0; i < match.size(); i++) {
			sum += match.getSimilarity(i);
		}
		return sum;
	}
}
