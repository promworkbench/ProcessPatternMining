package org.processmining.patternmining.core.occurrences;

import java.util.Arrays;

/**
 * One occurrence of a pattern in a log: the variant it is in and the positions of its events in that variant, in
 * increasing order. Other events may lie between them.
 */
public final class PatternOccurrence {

	private final int variant;
	private final int[] events;

	public PatternOccurrence(int variant, int[] events) {
		this.variant = variant;
		this.events = events.clone();
	}

	public int getVariant() {
		return variant;
	}

	public int[] getEvents() {
		return events.clone();
	}

	@Override
	public boolean equals(Object other) {
		if (!(other instanceof PatternOccurrence)) {
			return false;
		}
		PatternOccurrence that = (PatternOccurrence) other;
		return variant == that.variant && Arrays.equals(events, that.events);
	}

	@Override
	public int hashCode() {
		return 31 * variant + Arrays.hashCode(events);
	}

	@Override
	public String toString() {
		return "variant " + variant + ": " + Arrays.toString(events);
	}
}
