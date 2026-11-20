package org.processmining.patternmining.algorithms.comparison;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarityType;
import org.processmining.patternmining.algorithms.comparison.similarity.SetSimilarity;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

/**
 * Two pattern sets on the same log, compared with several pattern similarities: one {@link PatternSetComparison} per
 * similarity. Computed by {@link PatternSetComparator#compare(PatternSetOccurrenceSummary, PatternSetOccurrenceSummary,
 * Iterable, SetSimilarity)}.
 */
public class PatternSetComparisons {

	private final PatternSetOccurrenceSummary a;
	private final PatternSetOccurrenceSummary b;
	private final SetSimilarity setSimilarity;
	private final Map<PatternSimilarityType, PatternSetComparison> comparisons;

	/**
	 * @param setSimilarity
	 *            the set similarity the pattern similarities were built with
	 */
	public PatternSetComparisons(PatternSetOccurrenceSummary a, PatternSetOccurrenceSummary b, SetSimilarity setSimilarity,
			Map<PatternSimilarityType, PatternSetComparison> comparisons) {
		this.a = a;
		this.b = b;
		this.setSimilarity = setSimilarity;
		this.comparisons = Collections.unmodifiableMap(new EnumMap<>(comparisons));
	}

	public PatternSetOccurrenceSummary getA() {
		return a;
	}

	public PatternSetOccurrenceSummary getB() {
		return b;
	}

	public SetSimilarity getSetSimilarity() {
		return setSimilarity;
	}

	/** The similarities the sets were compared with. */
	public Set<PatternSimilarityType> getTypes() {
		return comparisons.keySet();
	}

	/** The comparison with the similarity, or {@code null} if the sets were not compared with it. */
	public PatternSetComparison get(PatternSimilarityType type) {
		return comparisons.get(type);
	}

	/** The same comparisons from B's side; nothing is matched again. */
	public PatternSetComparisons reversed() {
		Map<PatternSimilarityType, PatternSetComparison> reversed = new EnumMap<>(PatternSimilarityType.class);
		comparisons.forEach((type, comparison) -> reversed.put(type, comparison.reversed()));
		return new PatternSetComparisons(b, a, setSimilarity, reversed);
	}

	@Override
	public String toString() {
		return a.getPatternSet().getName() + " vs " + b.getPatternSet().getName();
	}
}
