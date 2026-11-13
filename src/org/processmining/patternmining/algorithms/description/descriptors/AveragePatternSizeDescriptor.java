package org.processmining.patternmining.algorithms.description.descriptors;

import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;

/** The average number of distinct activities per pattern (0 for an empty set). */
public class AveragePatternSizeDescriptor implements SetDescriptor<Double> {

	@Override
	public Double describe(PatternSet set) {
		long total = 0;
		for (Pattern pattern : set.getPatterns()) {
			total += pattern.getAlphabet().size();
		}
		return set.size() == 0 ? 0 : (double) total / set.size();
	}
}
