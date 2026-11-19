package org.processmining.patternmining.algorithms.comparison.similarity.pattern;

import java.util.Arrays;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.SetSimilarity;
import org.processmining.patternmining.core.patterns.Pattern;

import java.util.Collections;

/**
 * The similarity of the eventually-follows relations of the two patterns: the pairs (x, y) such that y comes after x
 * in some word of the language. The relation of a pattern is computed once and kept.
 */
public class EventuallyFollowsSimilarity implements PatternSimilarity {

	private final SetSimilarity sets;
	private final Map<Pattern, Set<List<String>>> relations = Collections.synchronizedMap(new IdentityHashMap<>());

	public EventuallyFollowsSimilarity(SetSimilarity sets) {
		this.sets = sets;
	}

	@Override
	public double similarity(Pattern a, Pattern b) {
		return sets.similarity(relation(a), relation(b));
	}

	private Set<List<String>> relation(Pattern pattern) {
		return relations.computeIfAbsent(pattern, p -> {
			Set<List<String>> relation = new HashSet<>();
			for (List<String> word : p.getLanguage()) {
				for (int i = 0; i < word.size(); i++) {
					for (int j = i + 1; j < word.size(); j++) {
						relation.add(Arrays.asList(word.get(i), word.get(j)));
					}
				}
			}
			return relation;
		});
	}
}
