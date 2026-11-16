package org.processmining.patternmining.algorithms.comparison;

import org.processmining.patternmining.core.patterns.PatternSet;

/** How alike two pattern sets are, between 0 and 1. Every measure is symmetric. */
public interface PatternSetSimilarity {

	double similarity(PatternSet a, PatternSet b);
}
