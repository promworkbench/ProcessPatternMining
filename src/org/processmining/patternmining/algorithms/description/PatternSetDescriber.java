package org.processmining.patternmining.algorithms.description;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.processmining.patternmining.algorithms.description.descriptors.*;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.DescriptorResult;
import org.processmining.patternmining.core.descriptors.Distribution;
import org.processmining.patternmining.core.descriptors.PatternSetDescription;
import org.processmining.patternmining.core.descriptors.Scalar;
import org.processmining.patternmining.core.occurrences.PatternOccurrenceSummary;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;
import org.processmining.patternmining.core.patterns.PatternSet;

/** Runs a list of descriptors on a pattern set and stores their results. */
public final class PatternSetDescriber {

	/** The fraction of the events of a log that are part of an occurrence of at least one pattern of the set. */
	public static final DescriptorKey<Scalar> COVERAGE = new DescriptorKey<>("coverage");

	/** The fraction of the traces of a log in which at least one pattern of the set occurs. */
	public static final DescriptorKey<Scalar> SUPPORT = new DescriptorKey<>("support");

	/** For each word of the collective language of the set, the number of traces of a log in which it occurs. */
	public static final DescriptorKey<Distribution<List<String>>> WORD_SUPPORT = new DescriptorKey<>("traces-per-word");

	private PatternSetDescriber() {
	}

	/** The descriptors that need only the set itself. */
	public static List<SetDescriptor<?>> defaultDescriptors() {
		return Arrays.<SetDescriptor<?>>asList(new PatternCountDescriptor(), new ActivityCountDescriptor(),
				new AlphabetDescriptor(),
				new AveragePatternSizeDescriptor(), new PatternTypeDescriptor(), new PatternSizeDescriptor(),
				new LanguageDescriptor());
	}

	public static PatternSetDescription describe(PatternSet set) {
		return describe(set, defaultDescriptors());
	}

	/** The description of the set, with what is known from its occurrences in a log. */
	public static PatternSetDescription describe(PatternSetOccurrenceSummary occurrences) {
		PatternSetDescription description = describe(occurrences.getPatternSet());
		description.put(COVERAGE, new Scalar(occurrences.getCoverage()));
		int traces = occurrences.getLog().getTraceCount();
		description.put(SUPPORT, new Scalar(traces == 0 ? 0 : (double) occurrences.getSupport() / traces));
		Map<List<String>, Integer> wordSupport = new LinkedHashMap<>();
		for (PatternOccurrenceSummary pattern : occurrences.getPatterns()) {
			wordSupport.putAll(pattern.getWordSupport());
		}
		description.put(WORD_SUPPORT, new Distribution<>(wordSupport));
		return description;
	}

	public static PatternSetDescription describe(PatternSet set, List<SetDescriptor<?>> descriptors) {
		PatternSetDescription description = new PatternSetDescription(set.getName());
		for (SetDescriptor<?> descriptor : descriptors) {
			run(descriptor, set, description);
		}
		return description;
	}

	private static <R extends DescriptorResult> void run(SetDescriptor<R> descriptor, PatternSet set,
			PatternSetDescription description) {
		description.put(descriptor.getKey(), descriptor.describe(set));
	}
}
