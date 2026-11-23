package org.processmining.patternmining.plugins.conversion;

import java.util.ArrayList;
import java.util.List;

import org.processmining.acceptingpetrinet.models.AcceptingPetriNet;
import org.processmining.contexts.uitopia.annotations.UITopiaVariant;
import org.processmining.framework.plugin.PluginContext;
import org.processmining.framework.plugin.annotations.Plugin;
import org.processmining.framework.plugin.annotations.PluginVariant;
import org.processmining.lpm.util.LocalProcessModelRanking;
import org.processmining.patternmining.core.patterns.PatternSet;

/** The local process models of Tax et al. (package LocalProcessModelDiscovery) as a pattern set. */
public class LocalProcessModelRankingToPatternSetPlugin {

	@Plugin(name = "Convert Local Process Model Ranking to Pattern Set", parameterLabels = {
			"Local Process Model Ranking" }, returnLabels = { "Pattern Set" }, returnTypes = {
					PatternSet.class }, userAccessible = true, help = "One Petri net pattern per local process model, in the order of the ranking.")
	@UITopiaVariant(affiliation = "PADS, RWTH Aachen", author = "Viki Peeva", email = "peeva@pads.rwth-aachen.de")
	@PluginVariant(requiredParameterLabels = { 0 })
	public PatternSet convert(PluginContext context, LocalProcessModelRanking ranking) {
		context.getFutureResult(0).setLabel("LPM pattern set");
		return PetriNetPatternSets.of("LPM", nets(ranking));
	}

	public static List<AcceptingPetriNet> nets(LocalProcessModelRanking ranking) {
		List<AcceptingPetriNet> nets = new ArrayList<>();
		for (int i = 0; i < ranking.getSize(); i++) {
			nets.add(ranking.getElement(i).getAcceptingPetriNet());
		}
		return nets;
	}
}
