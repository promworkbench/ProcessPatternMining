package org.processmining.patternmining.algorithms.comparison.overlap;

import org.processmining.patternmining.algorithms.comparison.PatternSetComparison;
import org.processmining.patternmining.core.log.ActivityLog;

/**
 * What two pattern sets share of the log: the events they cover. Events are counted in the log: an event counts once
 * for every trace of its variant, so if the variant a b c occurs in 5 traces, its b counts 5 times.
 */
public final class Overlap {

	private Overlap() {
	}

	/** The fraction of the events covered by A that B also covers; 1 if A covers none. Not symmetric. */
	public static double inclusion(PatternSetComparison c) {
		ActivityLog log = c.getA().getLog();
		long shared = log.getEventCount(c.getSharedEvents());
		long all = shared + log.getEventCount(c.getOnlyA());
		return all == 0 ? 1 : (double) shared / all;
	}

	/** The events covered by both sets divided by the events covered by either; 1 if both cover none. */
	public static double jaccard(PatternSetComparison c) {
		ActivityLog log = c.getA().getLog();
		long shared = log.getEventCount(c.getSharedEvents());
		long all = shared + log.getEventCount(c.getOnlyA()) + log.getEventCount(c.getOnlyB());
		return all == 0 ? 1 : (double) shared / all;
	}

	/** The fraction of all events of the log that A covers and B does not: the coverage that A adds to B. */
	public static double gain(PatternSetComparison c) {
		return c.getA().getLog().getEventFraction(c.getOnlyA());
	}

	/**
	 * The shared coverage compared with chance: lift(A, B) = |E_A &cap; E_B| &middot; |E_L| / (|E_A| &middot; |E_B|),
	 * the fraction of the events of A that B also covers divided by the coverage of B. Symmetric. 1 if the sets share
	 * as many events as two sets with these coverages would by chance; above 1 they share more, below 1 fewer. NaN if A
	 * or B covers no event.
	 */
	public static double lift(PatternSetComparison c) {
		ActivityLog log = c.getA().getLog();
		long shared = log.getEventCount(c.getSharedEvents());
		long a = shared + log.getEventCount(c.getOnlyA());
		long b = shared + log.getEventCount(c.getOnlyB());
		return a == 0 || b == 0 ? Double.NaN : (double) shared * log.getEventCount() / ((double) a * b);
	}
}
