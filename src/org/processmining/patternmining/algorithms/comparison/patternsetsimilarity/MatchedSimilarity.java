package org.processmining.patternmining.algorithms.comparison.patternsetsimilarity;

import org.processmining.patternmining.utils.MatrixUtils;
import org.processmining.patternmining.algorithms.comparison.PatternSetSimilarity;
import org.processmining.patternmining.algorithms.comparison.PatternSimilarity;
import org.processmining.patternmining.algorithms.comparison.SimilarityBasedMatching;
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
		return similarity(similarity.pairwise(a.getPatterns(), b.getPatterns()));
	}

	/** The same, for similarities that are already computed: a row for each pattern of a, a column for each of b. */
	public double similarity(double[][] similarities) {
		return similarity(similarities, matching);
	}

	// TODO: replace this static method. LanguageSimilarity uses it on a matrix of words, which are not patterns, and
	//  ComparePatternSets and FrameworkTest use it on matrices they already computed. Find a better home for it, e.g.
	//  the instance method above, with the matching given to the constructor.
	/**
	 * The same for any matrix and matching, such as the words of two languages; a matrix without rows counts as two empty
	 * sides.
	 */
	public static double similarity(double[][] similarities, SimilarityBasedMatching matching) {
		int rows = similarities.length;
		int columns = rows == 0 ? 0 : similarities[0].length;
		if (rows == 0 || columns == 0) {
			return rows == columns ? 1 : 0;
		}
		double[][] transposed = MatrixUtils.transpose(similarities);
		return (sum(similarities, matching.match(similarities)) + sum(transposed, matching.match(transposed)))
				/ (rows + columns);
	}

	private static double sum(double[][] similarities, int[] match) {
		double sum = 0;
		for (int i = 0; i < match.length; i++) {
			if (match[i] >= 0) {
				sum += similarities[i][match[i]];
			}
		}
		return sum;
	}
}
