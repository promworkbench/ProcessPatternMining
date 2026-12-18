package org.processmining.tests.patternmining.language;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.processmining.tests.patternmining.language.LanguageAssert.assertLanguage;
import static org.processmining.tests.patternmining.language.LanguageAssert.word;

import org.junit.Test;
import org.processmining.patternmining.core.language.Language;
import org.processmining.patternmining.core.language.SequenceLanguage;
import org.processmining.patternmining.core.patterns.SequencePattern;

public class SequenceLanguageTest {

	private static SequencePattern sequence(String activities) {
		return new SequencePattern("s", word(activities));
	}

	@Test
	public void languageIsTheSequenceItself() {
		assertLanguage(new SequenceLanguage().compute(sequence("a b c")), "a b c");
	}

	@Test
	public void repeatedActivitiesAreKept() {
		assertLanguage(new SequenceLanguage().compute(sequence("a b a")), "a b a");
	}

	@Test
	public void emptySequenceAllowsTheEmptyWord() {
		assertLanguage(new SequenceLanguage().compute(sequence("")), "");
	}

	@Test
	public void patternComputesItsLanguageOnce() {
		SequencePattern pattern = sequence("a b");
		assertLanguage(pattern.getLanguage(), "a b");
		assertSame(pattern.getLanguage(), pattern.getLanguage());
	}

	@Test
	public void boundedLanguageLeavesOutTheEmptyWord() {
		assertTrue(sequence("").getLanguage().isEmpty());
	}

	@Test
	public void boundedLanguageLeavesOutWordsLongerThanTheBound() {
		assertEquals(10, Language.MAX_LENGTH);
		assertLanguage(sequence("a b c d e f g h i j").getLanguage(), "a b c d e f g h i j");
		assertTrue(sequence("a b c d e f g h i j k").getLanguage().isEmpty());
	}
}
