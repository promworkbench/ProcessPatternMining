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
 * Matches the patterns of the two sets, in both directions, and returns the summed similarity of every pattern and its
 * match divided by the number of patterns: 1 if every pattern has an equal one. Patterns that stay unmatched lower the
 * similarity. With a one-to-one matching, this is twice the summed similarity of the pairs divided by the number of
 * patterns.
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
		return similarity(matching.match(similarities), matching.match(MatrixUtils.transpose(similarities)));
	}

	/**
	 * The same for any matrix, such as the words of two languages, from its match in both directions: the summed
	 * similarity of the pairs of both divided by the number of rows and columns. 1 if both are empty, 0 if one is.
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
