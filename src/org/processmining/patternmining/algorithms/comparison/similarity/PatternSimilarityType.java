package org.processmining.patternmining.algorithms.comparison.similarity;

import org.processmining.patternmining.algorithms.comparison.similarity.pattern.ActivitySimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.pattern.EventuallyFollowsSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.pattern.LanguageSimilarity;

/** The pattern similarities that two pattern sets are compared with by default. */
public enum PatternSimilarityType {

	ACTIVITY, EVENTUALLY_FOLLOWS, LANGUAGE;

	/**
	 * @param sets
	 *            compares the activities or the relations of two patterns; the language similarity does not use it
	 */
	public PatternSimilarity create(SetSimilarity sets) {
		switch (this) {
			case ACTIVITY :
				return new ActivitySimilarity(sets);
			case EVENTUALLY_FOLLOWS :
				return new EventuallyFollowsSimilarity(sets);
			default :
				return new LanguageSimilarity();
		}
	}
}
