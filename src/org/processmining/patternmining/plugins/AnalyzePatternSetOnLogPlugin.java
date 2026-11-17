package org.processmining.patternmining.plugins;

import java.util.ArrayList;
import java.util.List;

import org.deckfour.xes.classification.XEventClassifier;
import org.deckfour.xes.classification.XEventNameClassifier;
import org.deckfour.xes.model.XLog;
import org.processmining.contexts.uitopia.annotations.UITopiaVariant;
import org.processmining.framework.plugin.PluginContext;
import org.processmining.framework.plugin.annotations.Plugin;
import org.processmining.framework.plugin.annotations.PluginVariant;
import org.processmining.patternmining.algorithms.occurrences.GappedOccurrenceFinder;
import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;
import org.processmining.patternmining.core.patterns.PatternSet;

/** Finds where the patterns of a set occur in an event log. */
public class AnalyzePatternSetOnLogPlugin {

	public static final int DEFAULT_MAX_SPAN = 10;

	/**
	 * Uses the first classifier of the log and the default maximum span. Both can be changed in the view of the
	 * result, which finds the log through a {@link PatternSetOnLogConnection}.
	 */
	@Plugin(name = "Analyze Pattern Set on Event Log", parameterLabels = { "Pattern Set", "Event Log" }, returnLabels = {
			"Pattern Set on Log" }, returnTypes = {
					PatternSetOccurrenceSummary.class }, userAccessible = true, help = "Finds the occurrences of each pattern in the log and reports support and coverage. The classifier and the maximum span of an occurrence can be changed in the view of the result.")
	@UITopiaVariant(affiliation = "PADS, RWTH Aachen", author = "Viki Peeva", email = "peeva@pads.rwth-aachen.de")
	@PluginVariant(requiredParameterLabels = { 0, 1 })
	public PatternSetOccurrenceSummary analyze(PluginContext context, PatternSet set, XLog log) {
		context.getFutureResult(0).setLabel(set.getName() + " on log");
		PatternSetOccurrenceSummary occurrences = analyze(set, log, classifiers(log).get(0), DEFAULT_MAX_SPAN);
		context.getConnectionManager().addConnection(new PatternSetOnLogConnection(occurrences, log));
		return occurrences;
	}

	/** The classifiers of the log, or the event name if it has none. */
	public static List<XEventClassifier> classifiers(XLog log) {
		List<XEventClassifier> classifiers = new ArrayList<>(log.getClassifiers());
		if (classifiers.isEmpty()) {
			classifiers.add(new XEventNameClassifier());
		}
		return classifiers;
	}

	public static PatternSetOccurrenceSummary analyze(PatternSet set, XLog log, XEventClassifier classifier,
			int maxSpan) {
		ActivityLog activityLog = ActivityLog.of(log, classifier);
		return new PatternSetOccurrenceSummary(set, activityLog,
				new GappedOccurrenceFinder(maxSpan).find(set, activityLog));
	}
}
