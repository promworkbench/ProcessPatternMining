package org.processmining.patternmining.plugins.conversion;

import java.util.ArrayList;
import java.util.List;

import org.processmining.acceptingpetrinet.models.AcceptingPetriNet;
import org.processmining.acceptingpetrinet.models.AcceptingPetriNetArray;
import org.processmining.contexts.uitopia.annotations.UITopiaVariant;
import org.processmining.framework.plugin.PluginContext;
import org.processmining.framework.plugin.annotations.Plugin;
import org.processmining.framework.plugin.annotations.PluginVariant;
import org.processmining.patternmining.core.patterns.PatternSet;

/**
 * An array of accepting Petri nets as a pattern set, such as the context-rich local process models of the package
 * LPMSupportedWords.
 */
public class AcceptingPetriNetArrayToPatternSetPlugin {

	@Plugin(name = "Convert Accepting Petri Net Array to Pattern Set", parameterLabels = {
			"Accepting Petri Net Array" }, returnLabels = { "Pattern Set" }, returnTypes = {
					PatternSet.class }, userAccessible = true, help = "One Petri net pattern per net of the array.")
	@UITopiaVariant(affiliation = "PADS, RWTH Aachen", author = "Viki Peeva", email = "peeva@pads.rwth-aachen.de")
	@PluginVariant(requiredParameterLabels = { 0 })
	public PatternSet convert(PluginContext context, AcceptingPetriNetArray array) {
		context.getFutureResult(0).setLabel("Net array pattern set");
		return PetriNetPatternSets.of("Net", nets(array));
	}

	public static List<AcceptingPetriNet> nets(AcceptingPetriNetArray array) {
		List<AcceptingPetriNet> nets = new ArrayList<>();
		for (int i = 0; i < array.getSize(); i++) {
			nets.add(array.getNet(i));
		}
		return nets;
	}
}
