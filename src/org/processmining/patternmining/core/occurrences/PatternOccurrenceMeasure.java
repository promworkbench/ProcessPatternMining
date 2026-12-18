package org.processmining.patternmining.core.occurrences;

import java.util.function.ToDoubleFunction;

/**
 * A value of a pattern on the log, between 0 and 1, where higher is better; read for all patterns of a set with
 * {@link PatternSetOccurrenceSummary#values}.
 */
public enum PatternOccurrenceMeasure {

	COVERAGE(PatternOccurrenceSummary::getCoverage),
	SUPPORT(PatternOccurrenceSummary::getSupportFraction),
	/** The fraction of the words of the pattern that occur in the log. */
	LANGUAGE_FIT(PatternOccurrenceSummary::getPrecision),
	/** The harmonic mean, over the activities of the pattern, of the fraction of their events that it covers. */
	CONFIDENCE(PatternOccurrenceSummary::getConfidence);

	private final ToDoubleFunction<PatternOccurrenceSummary> value;

	PatternOccurrenceMeasure(ToDoubleFunction<PatternOccurrenceSummary> value) {
		this.value = value;
	}

	/** The value of a pattern on this measure. */
	public ToDoubleFunction<PatternOccurrenceSummary> getValue() {
		return value;
	}
}
