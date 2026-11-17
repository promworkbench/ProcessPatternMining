package org.processmining.tests.patternmining.description;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.processmining.tests.patternmining.description.Fixtures.LOG;
import static org.processmining.tests.patternmining.description.Fixtures.on;

import java.util.BitSet;
import java.util.Random;

import org.junit.Test;
import org.processmining.patternmining.algorithms.description.PatternOrdering;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

public class AddedCoverageGreedyOrderingTest {

	private final PatternOrdering greedy = PatternOrdering.byAddedCoverageGreedy();

	@Test
	public void takesThePatternThatAddsTheMost() {
		// b c d covers 6 events; then a b, d e and x y all add 2, a b comes first; then x y and d e both add 2; b c
		// adds nothing
		assertArrayEquals(new int[] { 2, 0, 3, 4, 1 }, greedy.order(on("a b", "b c", "b c d", "x y", "d e")));
	}

	@Test
	public void aPatternThatAddsNothingComesAfterOneThatAddsLittle() {
		// a b c covers 6 events; then x y adds 2 and b c nothing, although b c covers 4 events on its own
		assertArrayEquals(new int[] { 1, 0, 2 }, greedy.order(on("x y", "a b c", "b c")));
	}

	@Test
	public void tiesGoToTheEarlierPattern() {
		// both cover 4 events and do not overlap
		assertArrayEquals(new int[] { 0, 1 }, greedy.order(on("d e", "a b")));
		assertArrayEquals(new int[] { 0, 1 }, greedy.order(on("a b", "d e")));
	}

	@Test
	public void aPatternWithoutOccurrencesComesLast() {
		assertArrayEquals(new int[] { 1, 2, 0 }, greedy.order(on("e a", "a b", "x y")));
	}

	@Test
	public void nothingToOrder() {
		assertArrayEquals(new int[0], greedy.order(on()));
	}

	@Test
	public void isTheOrderFoundByTryingEveryNextPattern() {
		Random random = new Random(3);
		String[] activities = "a b c d e x y".split(" ");
		for (int run = 0; run < 50; run++) {
			String[] sequences = new String[1 + random.nextInt(8)];
			for (int i = 0; i < sequences.length; i++) {
				int first = random.nextInt(activities.length - 1);
				sequences[i] = activities[first] + " "
						+ activities[first + 1 + random.nextInt(activities.length - first - 1)];
			}
			PatternSetOccurrenceSummary occurrences = on(sequences);
			int[] order = greedy.order(occurrences);
			BitSet covered = new BitSet();
			boolean[] taken = new boolean[sequences.length];
			for (int i = 0; i < sequences.length; i++) {
				int best = -1;
				long bestCount = -1;
				for (int p = 0; p < sequences.length; p++) {
					BitSet with = (BitSet) covered.clone();
					with.or(occurrences.getPatterns().get(p).getCoveredEvents());
					if (!taken[p] && LOG.getEventCount(with) > bestCount) {
						best = p;
						bestCount = LOG.getEventCount(with);
					}
				}
				taken[best] = true;
				covered.or(occurrences.getPatterns().get(best).getCoveredEvents());
				assertEquals(best, order[i]);
			}
		}
	}
}
