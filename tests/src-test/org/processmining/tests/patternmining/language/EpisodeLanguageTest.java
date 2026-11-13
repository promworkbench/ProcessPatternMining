package org.processmining.tests.patternmining.language;

import static org.processmining.tests.patternmining.language.LanguageAssert.assertLanguage;
import static org.processmining.tests.patternmining.language.LanguageAssert.word;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.junit.Test;
import org.processmining.patternmining.core.language.EpisodeLanguage;
import org.processmining.patternmining.core.patterns.EpisodePattern;

public class EpisodeLanguageTest {

	/** The language of an episode with the given node labels and orderings {i, j} (node i before node j). */
	private static Set<List<String>> language(String labels, int[]... orderings) {
		return new EpisodeLanguage().compute(new EpisodePattern("e", word(labels), Arrays.asList(orderings)));
	}

	@Test
	public void totalOrderGivesOneWord() {
		assertLanguage(language("a b c", new int[] { 0, 1 }, new int[] { 1, 2 }), "a b c");
	}

	@Test
	public void unorderedNodesGiveAllPermutations() {
		assertLanguage(language("a b c"), "a b c", "a c b", "b a c", "b c a", "c a b", "c b a");
	}

	@Test
	public void parallelBranchesInterleave() {
		// register before check and pay, both before ship
		assertLanguage(language("register check pay ship", new int[] { 0, 1 }, new int[] { 0, 2 }, new int[] { 1, 3 },
				new int[] { 2, 3 }), "register check pay ship", "register pay check ship");
	}

	@Test
	public void orderingsAreBetweenNodesNotLabels() {
		// the first a is before b, the second a is free
		assertLanguage(language("a a b", new int[] { 0, 2 }), "a a b", "a b a");
	}

	@Test
	public void identicalWordsAreListedOnce() {
		assertLanguage(language("a a"), "a a");
	}

	@Test
	public void cyclicOrderingsGiveEmptyLanguage() {
		assertLanguage(language("a b", new int[] { 0, 1 }, new int[] { 1, 0 }));
	}

	@Test
	public void emptyEpisodeAllowsTheEmptyWord() {
		assertLanguage(language(""), "");
	}
}
