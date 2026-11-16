package org.processmining.patternmining.plugins;

import org.deckfour.xes.model.XLog;
import org.processmining.framework.connections.impl.AbstractConnection;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

/** Remembers the event log on which the occurrences of a pattern set were found. */
public class PatternSetOnLogConnection extends AbstractConnection {

	public static final String OCCURRENCES = "Occurrences";
	public static final String LOG = "Log";

	public PatternSetOnLogConnection(PatternSetOccurrenceSummary occurrences, XLog log) {
		super("Pattern set on log");
		put(OCCURRENCES, occurrences);
		put(LOG, log);
	}
}
