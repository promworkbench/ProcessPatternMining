package org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.processmining.patternmining.algorithms.description.descriptors.OccurrenceDescriptor;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.Distribution;
import org.processmining.patternmining.core.occurrences.PatternOccurrenceSummary;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

/** For each word of the collective language, the number of traces of the log in which it occurs. */
public class WordSupportDescriptor implements OccurrenceDescriptor<Distribution<List<String>>> {

	public static final DescriptorKey<Distribution<List<String>>> KEY = new DescriptorKey<>("traces-per-word");

	@Override
	public DescriptorKey<Distribution<List<String>>> getKey() {
		return KEY;
	}

	@Override
	public Distribution<List<String>> describe(PatternSetOccurrenceSummary occurrences) {
		Map<List<String>, Integer> wordSupport = new LinkedHashMap<>();
		for (PatternOccurrenceSummary pattern : occurrences.getPatterns()) {
			wordSupport.putAll(pattern.getWordSupport());
		}
		return new Distribution<>(wordSupport);
	}
}
