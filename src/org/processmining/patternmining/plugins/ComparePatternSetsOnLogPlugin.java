package org.processmining.patternmining.plugins;

import java.util.Arrays;

import org.deckfour.xes.model.XLog;
import org.processmining.contexts.uitopia.annotations.UITopiaVariant;
import org.processmining.framework.plugin.PluginContext;
import org.processmining.framework.plugin.annotations.Plugin;
import org.processmining.framework.plugin.annotations.PluginVariant;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparator;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparisons;
import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarityType;
import org.processmining.patternmining.algorithms.comparison.similarity.set.Jaccard;
import org.processmining.patternmining.algorithms.occurrences.OccurrenceFinder;
import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.patterns.PatternSet;

/** Compares two pattern sets on an event log. */
public class ComparePatternSetsOnLogPlugin {

	/**
	 * Uses the event name as activity, the default maximum span, Jaccard as set similarity and all pattern
	 * similarities. The classifier, the span and the set similarity can be changed in the view of the result, which
	 * finds the log through a {@link PatternSetComparisonOnLogConnection}.
	 */
	@Plugin(name = "Compare Pattern Sets on Event Log", parameterLabels = { "Pattern Set A", "Pattern Set B",
			"Event Log" }, returnLabels = { "Pattern Set Comparison" }, returnTypes = {
					PatternSetComparisons.class }, userAccessible = true, help = "Compares two pattern sets on their patterns, their languages and the events of the log they cover, and tells which set each criterion prefers. The classifier, the maximum span of an occurrence and the set similarity can be changed in the view of the result.")
	@UITopiaVariant(affiliation = "PADS, RWTH Aachen", author = "Viki Peeva", email = "peeva@pads.rwth-aachen.de")
	@PluginVariant(requiredParameterLabels = { 0, 1, 2 })
	public PatternSetComparisons compare(PluginContext context, PatternSet a, PatternSet b, XLog log) {
		context.getFutureResult(0).setLabel(a.getName() + " vs " + b.getName() + " on log");
		OccurrenceFinder finder = OccurrenceFinder.getDefault();
		PatternSetComparisons comparisons = PatternSetComparator.compare(a, b, ActivityLog.of(log), finder,
				Arrays.asList(PatternSimilarityType.values()), new Jaccard());
		context.getConnectionManager().addConnection(new PatternSetComparisonOnLogConnection(comparisons, log));
		return comparisons;
	}
}
