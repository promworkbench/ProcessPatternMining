package org.processmining.patternmining.plugins;

import org.deckfour.xes.model.XLog;
import org.processmining.framework.connections.impl.AbstractConnection;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparisons;

/** Remembers the event log on which two pattern sets were compared. */
public class PatternSetComparisonOnLogConnection extends AbstractConnection {

	public static final String COMPARISONS = "Comparisons";
	public static final String LOG = "Log";

	public PatternSetComparisonOnLogConnection(PatternSetComparisons comparisons, XLog log) {
		super("Pattern sets compared on log");
		put(COMPARISONS, comparisons);
		put(LOG, log);
	}
}
