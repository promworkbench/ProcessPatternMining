package org.processmining.tests.patternmining.language;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Shared helpers for the language tests. */
final class LanguageAssert {

	private LanguageAssert() {
	}

	/** A word written as a space-separated string, such as {@code "a b c"}; {@code ""} is the empty word. */
	static List<String> word(String activities) {
		return activities.isEmpty() ? Arrays.<String>asList() : Arrays.asList(activities.split(" "));
	}

	/** Asserts the language is exactly the given words, each written as for {@link #word(String)}. */
	static void assertLanguage(Set<List<String>> language, String... words) {
		Set<List<String>> expected = new HashSet<>();
		for (String w : words) {
			expected.add(word(w));
		}
		assertEquals(expected, new HashSet<>(language));
	}
}
