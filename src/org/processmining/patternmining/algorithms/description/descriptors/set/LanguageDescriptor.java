package org.processmining.patternmining.algorithms.description.descriptors.set;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.processmining.patternmining.algorithms.description.descriptors.SetDescriptor;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.Distribution;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;

/**
 * The collective language of the set: for each word in the language of some pattern, the number of patterns whose
 * language contains it.
 */
public class LanguageDescriptor implements SetDescriptor<Distribution<List<String>>> {

	public static final DescriptorKey<Distribution<List<String>>> KEY = new DescriptorKey<>("patterns-per-word");

	@Override
	public DescriptorKey<Distribution<List<String>>> getKey() {
		return KEY;
	}

	@Override
	public Distribution<List<String>> describe(PatternSet set) {
		Map<List<String>, Integer> patternsPerWord = new HashMap<>();
		for (Pattern pattern : set.getPatterns()) {
			for (List<String> word : pattern.getLanguage()) {
				patternsPerWord.merge(word, 1, Integer::sum);
			}
		}
		return new Distribution<>(patternsPerWord);
	}
}
