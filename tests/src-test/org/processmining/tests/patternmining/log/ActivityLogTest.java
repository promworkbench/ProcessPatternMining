package org.processmining.tests.patternmining.log;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;

import org.deckfour.xes.classification.XEventNameClassifier;
import org.deckfour.xes.extension.std.XConceptExtension;
import org.deckfour.xes.factory.XFactory;
import org.deckfour.xes.factory.XFactoryNaiveImpl;
import org.deckfour.xes.model.XEvent;
import org.deckfour.xes.model.XLog;
import org.deckfour.xes.model.XTrace;
import org.junit.Test;
import org.processmining.patternmining.core.log.ActivityLog;

public class ActivityLogTest {

	private static ActivityLog log(String... traces) {
		List<List<String>> log = new ArrayList<>();
		for (String trace : traces) {
			log.add(trace.isEmpty() ? Arrays.<String>asList() : Arrays.asList(trace.split(" ")));
		}
		return new ActivityLog(log);
	}

	/** The variant written with activity names, like {@code "a b c"}. */
	private static String variant(ActivityLog log, int variant) {
		StringBuilder names = new StringBuilder();
		for (int activity : log.getVariant(variant)) {
			names.append(names.length() == 0 ? "" : " ").append(log.getActivity(activity));
		}
		return names.toString();
	}

	private static BitSet variants(int... variants) {
		BitSet set = new BitSet();
		for (int variant : variants) {
			set.set(variant);
		}
		return set;
	}

	@Test
	public void activitiesAreNumberedInOrderOfFirstAppearance() {
		ActivityLog log = log("b a", "a c");
		assertEquals(0, log.getActivityId("b"));
		assertEquals(1, log.getActivityId("a"));
		assertEquals(2, log.getActivityId("c"));
		assertEquals("c", log.getActivity(2));
		assertArrayEquals(new int[] { 0, 1 }, log.getVariant(0));
		assertArrayEquals(new int[] { 1, 2 }, log.getVariant(1));
	}

	@Test
	public void unknownActivityHasNoNumber() {
		assertEquals(-1, log("a b").getActivityId("z"));
	}

	@Test
	public void equalTracesBecomeOneVariant() {
		ActivityLog log = log("a b", "b a", "a b", "a b");
		assertEquals(2, log.getVariantCount());
		assertEquals("a b", variant(log, 0));
		assertEquals(3, log.getTraceCount(0));
		assertEquals("b a", variant(log, 1));
		assertEquals(1, log.getTraceCount(1));
	}

	@Test
	public void countsIncludeEveryTraceOfEveryVariant() {
		ActivityLog log = log("a b", "a b c", "a b");
		assertEquals(3, log.getTraceCount());
		assertEquals(7, log.getEventCount());
	}

	@Test
	public void eventsAreCountedPerActivity() {
		// a b c occurs twice
		ActivityLog log = log("a b c", "a c", "a b c");
		int a = log.getActivityId("a");
		int b = log.getActivityId("b");
		int c = log.getActivityId("c");
		assertEquals(3, log.getActivityCount());
		assertEquals(3, log.getEventCount(a));
		assertEquals(2, log.getEventCount(b));
		assertEquals(3, log.getEventCount(c));
		// a and b of the variant a b c, c of the variant a c
		BitSet events = new BitSet();
		events.set(0);
		events.set(1);
		events.set(4);
		long[] counts = log.getEventCountPerActivity(events);
		assertEquals(2, counts[a]);
		assertEquals(2, counts[b]);
		assertEquals(1, counts[c]);
		assertArrayEquals(new long[3], log.getEventCountPerActivity(new BitSet()));
		assertEquals(0, log().getActivityCount());
	}

	@Test
	public void offsetsNumberTheEventsOfTheVariantsConsecutively() {
		ActivityLog log = log("a b c", "a c", "a b c", "b b a d");
		assertEquals(0, log.getOffset(0));
		assertEquals(3, log.getOffset(1));
		assertEquals(5, log.getOffset(2));
	}

	@Test
	public void variantsWithAnActivityAreKnown() {
		ActivityLog log = log("a b", "b c", "a a");
		assertEquals(variants(0, 2), log.getVariantsWith(log.getActivityId("a")));
		assertEquals(variants(0, 1), log.getVariantsWith(log.getActivityId("b")));
		assertEquals(variants(1), log.getVariantsWith(log.getActivityId("c")));
	}

	@Test
	public void emptyTraceIsAVariantWithoutEvents() {
		ActivityLog log = log("", "a", "");
		assertEquals(2, log.getVariantCount());
		assertEquals(0, log.getVariant(0).length);
		assertEquals(2, log.getTraceCount(0));
		assertEquals(3, log.getTraceCount());
		assertEquals(1, log.getEventCount());
	}

	@Test
	public void emptyLogHasNothing() {
		ActivityLog log = log();
		assertEquals(0, log.getVariantCount());
		assertEquals(0, log.getTraceCount());
		assertEquals(0, log.getEventCount());
	}

	@Test
	public void eventLogIsReadWithTheClassifier() {
		XFactory factory = new XFactoryNaiveImpl();
		XLog xlog = factory.createLog();
		for (String names : new String[] { "a b", "a b", "c" }) {
			XTrace trace = factory.createTrace();
			for (String name : names.split(" ")) {
				XEvent event = factory.createEvent();
				XConceptExtension.instance().assignName(event, name);
				trace.add(event);
			}
			xlog.add(trace);
		}
		ActivityLog log = ActivityLog.of(xlog, new XEventNameClassifier());
		assertEquals(2, log.getVariantCount());
		assertEquals("a b", variant(log, 0));
		assertEquals(2, log.getTraceCount(0));
		assertEquals("c", variant(log, 1));
		assertEquals(3, log.getTraceCount());
	}
}
