package org.processmining.patternmining.algorithms.comparison;

import java.util.BitSet;

import org.processmining.patternmining.algorithms.comparison.matching.MutualMatching;
import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatching;
import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatchingResult;
import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarity;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;
import org.processmining.patternmining.utils.MatrixUtils;

/** Compares two pattern sets on the same log, with one pattern similarity. */
public class PatternSetComparator {

	private static final SimilarityBasedMatching BEST = SimilarityBasedMatching.best();

	private final PatternSimilarity similarity;

	public PatternSetComparator(PatternSimilarity similarity) {
		this.similarity = similarity;
	}

	public PatternSetComparison compare(PatternSetOccurrenceSummary a, PatternSetOccurrenceSummary b) {
		double[][] similarities = similarity.pairwise(a.getPatternSet().getPatterns(), b.getPatternSet().getPatterns());
		BitSet eventsA = a.getCoveredEvents();
		BitSet eventsB = b.getCoveredEvents();
		BitSet shared = (BitSet) eventsA.clone();
		shared.and(eventsB);
		eventsA.andNot(shared);
		eventsB.andNot(shared);
		SimilarityBasedMatchingResult best = BEST.match(similarities);
		SimilarityBasedMatchingResult bestBack = BEST.match(MatrixUtils.transpose(similarities));
		return new PatternSetComparison(a, b, similarities, best, bestBack,
				MutualMatching.of(similarities, best, bestBack), shared, eventsA, eventsB);
	}
}
