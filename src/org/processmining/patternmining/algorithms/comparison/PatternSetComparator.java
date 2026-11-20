package org.processmining.patternmining.algorithms.comparison;

import java.util.BitSet;
import java.util.EnumMap;
import java.util.Map;

import org.processmining.patternmining.algorithms.comparison.matching.MutualMatching;
import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatching;
import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatchingResult;
import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarityType;
import org.processmining.patternmining.algorithms.comparison.similarity.SetSimilarity;
import org.processmining.patternmining.algorithms.occurrences.OccurrenceFinder;
import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;
import org.processmining.patternmining.core.patterns.PatternSet;
import org.processmining.patternmining.utils.MatrixUtils;

/** Compares two pattern sets on the same log, with one pattern similarity. */
public class PatternSetComparator {

	private static final SimilarityBasedMatching BEST = SimilarityBasedMatching.best();

	private final PatternSimilarity similarity;

	public PatternSetComparator(PatternSimilarity similarity) {
		this.similarity = similarity;
	}

	/**
	 * Finds the occurrences of both sets in the log and compares them with each of the similarities, built with the
	 * set similarity.
	 */
	public static PatternSetComparisons compare(PatternSet a, PatternSet b, ActivityLog log, OccurrenceFinder finder,
			Iterable<PatternSimilarityType> types, SetSimilarity sets) { // TODO: See if all these are necessary
		return compare(finder.find(a, log), finder.find(b, log), types, sets);
	}

	/** Compares the sets with each of the similarities, built with the set similarity. */
	public static PatternSetComparisons compare(PatternSetOccurrenceSummary a, PatternSetOccurrenceSummary b,
			Iterable<PatternSimilarityType> types, SetSimilarity sets) {
		Map<PatternSimilarityType, PatternSetComparison> comparisons = new EnumMap<>(PatternSimilarityType.class);
		for (PatternSimilarityType type : types) {
			comparisons.put(type, new PatternSetComparator(type.create(sets)).compare(a, b));
		}
		return new PatternSetComparisons(a, b, sets, comparisons);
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
