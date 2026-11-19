package org.processmining.patternmining.algorithms.comparison.similarity;

import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatching;
import org.processmining.patternmining.algorithms.comparison.similarity.patternset.CollectiveSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.patternset.MatchedSimilarity;
import org.processmining.patternmining.core.patterns.PatternSet;

/** How alike two pattern sets are, between 0 and 1. Every measure is symmetric. */
public interface PatternSetSimilarity {

	double similarity(PatternSet a, PatternSet b);

	static PatternSetSimilarity collective(PatternSimilarity similarity) {
		return new CollectiveSimilarity(similarity);
	}

	static PatternSetSimilarity matched(PatternSimilarity similarity, SimilarityBasedMatching matching) {
		return new MatchedSimilarity(similarity, matching);
	}
}
