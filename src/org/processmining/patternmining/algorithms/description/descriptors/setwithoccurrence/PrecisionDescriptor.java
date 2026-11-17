package org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence;

import java.util.List;
import java.util.Set;

import org.processmining.patternmining.algorithms.description.descriptors.OccurrenceDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.set.LanguageDescriptor;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.Scalar;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

/** The fraction of the words of the collective language that occur in the log; 0 if the language is empty. */
public class PrecisionDescriptor implements OccurrenceDescriptor<Scalar> {

	public static final DescriptorKey<Scalar> KEY = new DescriptorKey<>("precision");

	@Override
	public DescriptorKey<Scalar> getKey() {
		return KEY;
	}

	@Override
	public Scalar describe(PatternSetOccurrenceSummary occurrences) {
		Set<List<String>> words = new LanguageDescriptor().describe(occurrences.getPatternSet()).getCounts().keySet();
		return new Scalar(words.isEmpty() ? 0 : (double) occurrences.getObservedLanguage().size() / words.size());
	}
}
