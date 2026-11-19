package org.processmining.patternmining.algorithms.comparison.similarity.patternset;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.processmining.patternmining.algorithms.comparison.similarity.PatternSetSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarity;
import org.processmining.patternmining.algorithms.description.descriptors.set.AlphabetDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.set.LanguageDescriptor;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;

/**
 * Compares two pattern sets as if each were one pattern, whose activities and language are those of all its
 * patterns together. The combined pattern of a set is built once and kept.
 */
public class CollectiveSimilarity implements PatternSetSimilarity {

	private final PatternSimilarity similarity;
	private final Map<PatternSet, Pattern> combined = new IdentityHashMap<>();

	public CollectiveSimilarity(PatternSimilarity similarity) {
		this.similarity = similarity;
	}

	@Override
	public double similarity(PatternSet a, PatternSet b) {
		return similarity.similarity(combined.computeIfAbsent(a, CollectiveSimilarity::combine),
				combined.computeIfAbsent(b, CollectiveSimilarity::combine));
	}

	private static Pattern combine(PatternSet set) {
		Set<String> alphabet = new AlphabetDescriptor().describe(set).getCounts().keySet();
		Set<List<String>> language = new LanguageDescriptor().describe(set).getCounts().keySet();
		return new Pattern() {
			@Override
			public String getName() {
				return set.getName();
			}

			@Override
			public String getType() {
				return "Pattern set";
			}

			@Override
			public Set<String> getAlphabet() {
				return alphabet;
			}

			@Override
			public Set<List<String>> getLanguage() {
				return language;
			}
		};
	}
}
