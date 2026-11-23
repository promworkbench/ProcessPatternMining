package org.processmining.patternmining.plugins.conversion;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.processmining.acceptingpetrinet.models.AcceptingPetriNet;
import org.processmining.contexts.uitopia.annotations.UITopiaVariant;
import org.processmining.framework.plugin.PluginContext;
import org.processmining.framework.plugin.annotations.Plugin;
import org.processmining.framework.plugin.annotations.PluginVariant;
import org.processmining.patternmining.core.patterns.PatternSet;
import org.processmining.placebasedlpmdiscovery.main.MultipleLPMDiscoveryResults;
import org.processmining.placebasedlpmdiscovery.model.LocalProcessModel;
import org.processmining.placebasedlpmdiscovery.model.Place;
import org.processmining.placebasedlpmdiscovery.model.discovery.LPMDiscoveryResult;
import org.processmining.placebasedlpmdiscovery.model.serializable.PlaceSet;
import org.processmining.placebasedlpmdiscovery.utils.LocalProcessModelUtils;

/**
 * The results of package LocalProcessModelDiscoveryByCombiningPlaces as pattern sets. Its LPM results (the
 * {@code LPMDiscoveryResult} of "LPM Discovery" and {@code LPMResult}) are {@code LPMDiscoveryResult}s, so one plugin
 * takes them; the {@code MultipleLPMDiscoveryResults} of the discovery on two event logs become two pattern sets, one
 * per log; place sets have their own plugin.
 */
public class PlaceBasedLPMsToPatternSetPlugin {

	@Plugin(name = "Convert LPM Discovery Result to Pattern Set", parameterLabels = {
			"LPM Discovery Result" }, returnLabels = { "Pattern Set" }, returnTypes = {
					PatternSet.class }, userAccessible = true, help = "One Petri net pattern per place-based local process model. Of multiple LPM discovery results, all local process models together.")
	@UITopiaVariant(affiliation = "PADS, RWTH Aachen", author = "Viki Peeva", email = "peeva@pads.rwth-aachen.de")
	@PluginVariant(requiredParameterLabels = { 0 })
	public PatternSet convert(PluginContext context, LPMDiscoveryResult result) {
		context.getFutureResult(0).setLabel("Place-based LPM pattern set");
		return PetriNetPatternSets.of("Place-based LPM", nets(result));
	}

	@Plugin(name = "Convert Multiple LPM Discovery Results to Pattern Sets", parameterLabels = {
			"Multiple LPM Discovery Results" }, returnLabels = { "Pattern Set 1", "Pattern Set 2" }, returnTypes = {
					PatternSet.class,
					PatternSet.class }, userAccessible = true, help = "One pattern set per result of the LPM discovery on two event logs, with one Petri net pattern per place-based local process model.")
	@UITopiaVariant(affiliation = "PADS, RWTH Aachen", author = "Viki Peeva", email = "peeva@pads.rwth-aachen.de")
	@PluginVariant(requiredParameterLabels = { 0 })
	public Object[] convert(PluginContext context, MultipleLPMDiscoveryResults results) {
		Map<String, List<AcceptingPetriNet>> nets = netsPerResult(results);
		if (nets.size() != 2) {
			throw new IllegalArgumentException("Expected two LPM discovery results, got " + nets.keySet());
		}
		Object[] sets = new Object[2];
		int i = 0;
		for (Map.Entry<String, List<AcceptingPetriNet>> result : nets.entrySet()) {
			context.getFutureResult(i).setLabel("Place-based LPM pattern set (" + result.getKey() + ")");
			sets[i++] = PetriNetPatternSets.of(result.getKey() + " LPM", result.getValue());
		}
		return sets;
	}

	@Plugin(name = "Convert Place Set to Pattern Set", parameterLabels = { "Place Set" }, returnLabels = {
			"Pattern Set" }, returnTypes = {
					PatternSet.class }, userAccessible = true, help = "One Petri net pattern per place: the place with its input and output transitions.")
	@UITopiaVariant(affiliation = "PADS, RWTH Aachen", author = "Viki Peeva", email = "peeva@pads.rwth-aachen.de")
	@PluginVariant(requiredParameterLabels = { 0 })
	public PatternSet convert(PluginContext context, PlaceSet places) {
		context.getFutureResult(0).setLabel("Place pattern set");
		return PetriNetPatternSets.of("Place", nets(places));
	}

	public static List<AcceptingPetriNet> nets(LPMDiscoveryResult result) {
		List<AcceptingPetriNet> nets = new ArrayList<>();
		for (LocalProcessModel lpm : result.getAllLPMs()) {
			nets.add(LocalProcessModelUtils.getAcceptingPetriNetRepresentation(lpm));
		}
		return nets;
	}

	/** The nets of every result, by the result's name ("Set 1", "Set 2", ...) in order of the names. */
	public static Map<String, List<AcceptingPetriNet>> netsPerResult(MultipleLPMDiscoveryResults results) {
		Map<String, List<AcceptingPetriNet>> nets = new TreeMap<>();
		for (Map.Entry<String, LPMDiscoveryResult> result : results.getResults().entrySet()) {
			nets.put(result.getKey(), nets(result.getValue()));
		}
		return nets;
	}

	/** In the order of the places' descriptions, since a place set has no order of its own. */
	public static List<AcceptingPetriNet> nets(PlaceSet places) {
		List<Place> sorted = new ArrayList<>(places.getElements());
		sorted.sort(Comparator.comparing(Place::getShortString));
		List<AcceptingPetriNet> nets = new ArrayList<>();
		for (Place place : sorted) {
			nets.add(LocalProcessModelUtils.getAcceptingPetriNetRepresentation(new LocalProcessModel(place)));
		}
		return nets;
	}
}
