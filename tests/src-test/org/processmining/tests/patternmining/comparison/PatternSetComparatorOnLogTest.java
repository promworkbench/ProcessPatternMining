package org.processmining.tests.patternmining.comparison;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Arrays;
import java.util.EnumSet;

import org.deckfour.xes.in.XUniversalParser;
import org.deckfour.xes.model.XLog;
import org.junit.BeforeClass;
import org.junit.Test;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparator;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparison;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparisons;
import org.processmining.patternmining.algorithms.comparison.overlap.Overlap;
import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarityType;
import org.processmining.patternmining.algorithms.comparison.similarity.patternset.MatchedSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.set.Jaccard;
import org.processmining.patternmining.algorithms.occurrences.OccurrenceFinder;
import org.processmining.patternmining.core.io.PatternSetZipReader;
import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.patterns.PatternSet;

/** The comparison of the example pattern set with itself and with its first half, on the pizza log. */
public class PatternSetComparatorOnLogTest {

	private static final File FILES = new File(System.getProperty("test.testFileRoot", "tests/testfiles"));

	private static PatternSet set;
	private static PatternSet half;
	private static ActivityLog log;

	@BeforeClass
	public static void load() throws Exception {
		try (InputStream input = new FileInputStream(new File(FILES, "example-pattern-set.zip"))) {
			set = new PatternSetZipReader().read(input, "example");
		}
		half = new PatternSet("half", set.getPatterns().subList(0, (set.size() + 1) / 2));
		XLog xLog = new XUniversalParser().parse(new File(FILES, "pizza-log.xes")).iterator().next();
		log = ActivityLog.of(xLog);
	}

	private static PatternSetComparisons compare(PatternSet a, PatternSet b) {
		return PatternSetComparator.compare(a, b, log, OccurrenceFinder.getDefault(), Arrays.asList(PatternSimilarityType.values()), new Jaccard());
	}

	@Test
	public void comparesBothSetsOnOneLogWithEverySimilarity() {
		PatternSetComparisons comparisons = compare(set, half);
		assertSame(set, comparisons.getA().getPatternSet());
		assertSame(half, comparisons.getB().getPatternSet());
		assertSame(log, comparisons.getA().getLog());
		assertSame(log, comparisons.getB().getLog());
		assertEquals(EnumSet.allOf(PatternSimilarityType.class), comparisons.getTypes());
	}

	@Test
	public void aSetIsEqualToItself() {
		PatternSetComparisons comparisons = compare(set, set);
		for (PatternSimilarityType type : comparisons.getTypes()) {
			PatternSetComparison comparison = comparisons.get(type);
			assertEquals(type.toString(), 1, MatchedSimilarity.similarity(comparison.getBest(), comparison.getBestBack()),
					1e-9);
		}
		assertEquals(1, Overlap.jaccard(comparisons.get(PatternSimilarityType.ACTIVITY)), 1e-9);
	}

	@Test
	public void theHalfIsIncludedInTheWholeSet() {
		PatternSetComparison comparison = compare(half, set).get(PatternSimilarityType.LANGUAGE);
		assertEquals(1, MatchedSimilarity.mean(comparison.getBest()), 1e-9);
		assertEquals(1, Overlap.inclusion(comparison), 1e-9);
		assertTrue(MatchedSimilarity.mean(comparison.getBestBack()) <= 1);
	}
}
