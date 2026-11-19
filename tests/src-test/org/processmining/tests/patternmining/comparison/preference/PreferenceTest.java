package org.processmining.tests.patternmining.comparison.preference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Random;

import org.junit.Test;
import org.processmining.patternmining.algorithms.comparison.preference.Preference;

public class PreferenceTest {

	@Test
	public void superiorityCountsTheWinsOverAllPairs() {
		// 3 beats 1 and 2, 2 beats 1 and ties with 2, 0 loses
		assertEquals((2 + 1.5 + 0) / 6, Preference.superiority(new double[] { 3, 2, 0 }, new double[] { 1, 2 }), 1e-9);
		assertEquals(0.5, Preference.superiority(new double[] { 1, 1 }, new double[] { 1 }), 1e-9);
		Random random = new Random(5);
		for (int run = 0; run < 100; run++) {
			double[] a = new double[1 + random.nextInt(6)];
			double[] b = new double[1 + random.nextInt(6)];
			for (int i = 0; i < a.length; i++) {
				a[i] = random.nextInt(4);
			}
			for (int i = 0; i < b.length; i++) {
				b[i] = random.nextInt(4);
			}
			double wins = 0;
			for (double x : a) {
				for (double y : b) {
					wins += x > y ? 1 : x == y ? 0.5 : 0;
				}
			}
			assertEquals(wins / (a.length * b.length), Preference.superiority(a, b), 1e-9);
			assertEquals(1, Preference.superiority(a, b) + Preference.superiority(b, a), 1e-9);
		}
	}

	@Test
	public void dominanceCountsTheWinsOverTheGivenPairs() {
		double[] a = { 3, 2, 0 };
		double[] b = { 1, 2 };
		// 3 against 1 and 2 against 2; 0 is unmatched
		assertEquals(0.75, Preference.dominance(a, b, new int[] { 0, 1, -1 }), 1e-9);
		assertTrue(Double.isNaN(Preference.dominance(a, b, new int[] { -1, -1, -1 })));
	}
}
