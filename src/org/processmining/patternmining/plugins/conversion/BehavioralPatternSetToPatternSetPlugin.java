package org.processmining.patternmining.plugins.conversion;

import java.util.ArrayList;
import java.util.List;

import org.processmining.acceptingpetrinet.models.AcceptingPetriNet;
import org.processmining.behavioralpatternmining.models.BehavioralPattern;
import org.processmining.behavioralpatternmining.models.BehavioralPatternSet;
import org.processmining.behavioralpatternmining.util.ProcessTreeUtils;
import org.processmining.contexts.uitopia.annotations.UITopiaVariant;
import org.processmining.framework.plugin.PluginContext;
import org.processmining.framework.plugin.annotations.Plugin;
import org.processmining.framework.plugin.annotations.PluginVariant;
import org.processmining.patternmining.core.patterns.PatternSet;

/** The behavioral patterns of COBPAM (package BehavioralPatternMining) as a pattern set. */
public class BehavioralPatternSetToPatternSetPlugin {

	@Plugin(name = "Convert Behavioral Pattern Set to Pattern Set", parameterLabels = {
			"Behavioral Patterns Set" }, returnLabels = { "Pattern Set" }, returnTypes = {
					PatternSet.class }, userAccessible = true, help = "One Petri net pattern per behavioral pattern, from its process tree.")
	@UITopiaVariant(affiliation = "PADS, RWTH Aachen", author = "Viki Peeva", email = "peeva@pads.rwth-aachen.de")
	@PluginVariant(requiredParameterLabels = { 0 })
	public PatternSet convert(PluginContext context, BehavioralPatternSet patterns) {
		context.getFutureResult(0).setLabel("COBPAM pattern set");
		return PetriNetPatternSets.of("COBPAM", nets(context, patterns));
	}

	public static List<AcceptingPetriNet> nets(PluginContext context, BehavioralPatternSet patterns) {
		List<AcceptingPetriNet> nets = new ArrayList<>();
		for (BehavioralPattern pattern : patterns) {
			nets.add(ProcessTreeUtils.processTreeToAPN(context, pattern.getRoot(), patterns.getActivityMap(),
					patterns.getActivityXorMap()));
		}
		return nets;
	}
}
