package org.processmining.tests.patternmining.description;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;
import static org.processmining.tests.patternmining.description.Fixtures.LOG;
import static org.processmining.tests.patternmining.description.Fixtures.on;

import java.util.Arrays;
import java.util.Random;

import org.junit.Test;
import org.processmining.patternmining.algorithms.description.PatternOrdering;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

public class OwnCoverageOrderingTest {

	private final PatternOrdering byOwnCoverage = PatternOrdering.byOwnCoverage();

	@Test
	public void ordersByTheEventsEachPatternCoversOnItsOwn() {
		// b c d covers 6 events; a b, b c and d e 4 each, in the order of the set; x y 2
		assertArrayEquals(new int[] { 2, 0, 1, 4, 3 }, byOwnCoverage.order(on("a b", "b c", "b c d", "x y", "d e")));
	}

	@Test
	public void ignoresWhatOtherPatternsAlreadyCover() {
		// b c covers 4 events, all of them also covered by a b c, and still comes before x y, which covers 2
		assertArrayEquals(new int[] { 1, 2, 0 }, byOwnCoverage.order(on("x y", "a b c", "b c")));
	}

	@Test
	public void tiesKeepTheOrderOfTheSet() {
		assertArrayEquals(new int[] { 0, 1 }, byOwnCoverage.order(on("d e", "a b")));
		assertArrayEquals(new int[] { 0, 1 }, byOwnCoverage.order(on("a b", "d e")));
	}

	@Test
	public void aPatternWithoutOccurrencesComesLast() {
		assertArrayEquals(new int[] { 1, 2, 0 }, byOwnCoverage.order(on("e a", "a b", "x y")));
	}

	@Test
	public void nothingToOrder() {
		assertArrayEquals(new int[0], byOwnCoverage.order(on()));
	}

	@Test
	public void isEveryPatternOnceWithTheMostCoveredEventsFirst() {
		Random random = new Random(5);
		String[] activities = "a b c d e x y".split(" ");
		for (int run = 0; run < 50; run++) {
			String[] sequences = new String[1 + random.nextInt(8)];
			for (int i = 0; i < sequences.length; i++) {
				int first = random.nextInt(activities.length - 1);
				sequences[i] = activities[first] + " "
						+ activities[first + 1 + random.nextInt(activities.length - first - 1)];
			}
			PatternSetOccurrenceSummary occurrences = on(sequences);
			int[] order = byOwnCoverage.order(occurrences);
			int[] sorted = order.clone();
			Arrays.sort(sorted);
			for (int i = 0; i < sorted.length; i++) {
				assertTrue(sorted[i] == i);
			}
			for (int i = 1; i < order.length; i++) {
				long before = events(occurrences, order[i - 1]);
				long after = events(occurrences, order[i]);
				assertTrue(before > after || before == after && order[i - 1] < order[i]);
			}
		}
	}

	private static long events(PatternSetOccurrenceSummary occurrences, int pattern) {
		return LOG.getEventCount(occurrences.getPatterns().get(pattern).getCoveredEvents());
	}
}
