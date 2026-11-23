package org.processmining.tests.patternmining.conversion;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import org.junit.Test;
import org.processmining.acceptingpetrinet.models.AcceptingPetriNet;
import org.processmining.patternmining.core.patterns.PatternSet;
import org.processmining.patternmining.plugins.conversion.PetriNetPatternSets;
import org.processmining.patternmining.plugins.conversion.PlaceBasedLPMsToPatternSetPlugin;
import org.processmining.placebasedlpmdiscovery.model.LocalProcessModel;
import org.processmining.placebasedlpmdiscovery.model.Place;
import org.processmining.placebasedlpmdiscovery.model.Transition;
import org.processmining.placebasedlpmdiscovery.model.inout.TwoStandardLPMDiscoveryResults;
import org.processmining.placebasedlpmdiscovery.model.serializable.LPMResult;
import org.processmining.placebasedlpmdiscovery.model.serializable.PlaceSet;

public class PlaceBasedLPMsToPatternSetTest {

	/** A place from the input activity to the output activity. */
	private static Place place(String id, String input, String output) {
		Place place = new Place(id);
		place.addInputTransition(new Transition(input, false));
		place.addOutputTransition(new Transition(output, false));
		return place;
	}

	@Test
	public void placeSetGivesOnePatternPerPlaceInOrderOfDescription() {
		PlaceSet places = new PlaceSet(new HashSet<>(Arrays.asList(place("p2", "c", "d"), place("p1", "a", "b"))));

		PatternSet set = PetriNetPatternSets.of("Place", PlaceBasedLPMsToPatternSetPlugin.nets(places));

		assertEquals(2, set.size());
		assertEquals(new LinkedHashSet<>(Arrays.asList("a", "b")), set.getPatterns().get(0).getAlphabet());
		assertEquals(new LinkedHashSet<>(Arrays.asList("c", "d")), set.getPatterns().get(1).getAlphabet());
	}

	@Test
	public void lpmResultGivesOnePatternPerModel() {
		LocalProcessModel ab = new LocalProcessModel(place("p1", "a", "b"));
		ab.addPlace(place("p2", "b", "c"));
		LPMResult result = new LPMResult();
		result.add(ab);
		result.add(new LocalProcessModel(place("p3", "x", "y")));

		PatternSet set = PetriNetPatternSets.of("LPM", PlaceBasedLPMsToPatternSetPlugin.nets(result));

		assertEquals(2, set.size());
		assertEquals(new HashSet<>(Arrays.asList("a", "b", "c")), new HashSet<>(set.getPatterns().get(0).getAlphabet()));
		assertEquals(new HashSet<>(Arrays.asList("x", "y")), new HashSet<>(set.getPatterns().get(1).getAlphabet()));
	}

	@Test
	public void multipleResultsGiveOneListOfNetsPerResult() {
		LPMResult first = new LPMResult();
		first.add(new LocalProcessModel(place("p1", "a", "b")));
		first.add(new LocalProcessModel(place("p2", "b", "c")));
		LPMResult second = new LPMResult();
		second.add(new LocalProcessModel(place("p3", "x", "y")));

		Map<String, List<AcceptingPetriNet>> nets = PlaceBasedLPMsToPatternSetPlugin
				.netsPerResult(new TwoStandardLPMDiscoveryResults(first, second));

		assertEquals(Arrays.asList("Set 1", "Set 2"), new ArrayList<>(nets.keySet()));
		assertEquals(2, nets.get("Set 1").size());
		PatternSet set = PetriNetPatternSets.of("Set 2 LPM", nets.get("Set 2"));
		assertEquals(1, set.size());
		assertEquals(new HashSet<>(Arrays.asList("x", "y")), new HashSet<>(set.getPatterns().get(0).getAlphabet()));
	}
}
