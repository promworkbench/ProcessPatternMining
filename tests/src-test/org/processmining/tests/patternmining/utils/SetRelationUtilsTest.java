package org.processmining.tests.patternmining.utils;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import org.junit.Test;
import org.processmining.patternmining.utils.SetRelationUtils;

public class SetRelationUtilsTest {

	private static Set<String> set(String... elements) {
		return new HashSet<>(Arrays.asList(elements));
	}

	@Test
	public void intersectionSizeCountsTheSharedElements() {
		assertEquals(2, SetRelationUtils.intersectionSize(set("x", "y", "z"), set("y", "z", "w")));
		assertEquals(0, SetRelationUtils.intersectionSize(set("x"), set("y")));
		assertEquals(0, SetRelationUtils.intersectionSize(set(), set("y")));
	}

	@Test
	public void inclusionIsTheSharedFractionOfTheFirstSet() {
		assertEquals(2.0 / 3, SetRelationUtils.inclusion(set("x", "y", "z"), set("y", "z")), 1e-9);
		assertEquals(1, SetRelationUtils.inclusion(set("y", "z"), set("x", "y", "z")), 1e-9);
		assertEquals(0, SetRelationUtils.inclusion(set("x"), set()), 1e-9);
		// nothing of an empty set is missing
		assertEquals(1, SetRelationUtils.inclusion(set(), set("x")), 1e-9);
	}
}
