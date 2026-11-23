package org.processmining.tests.patternmining.conversion;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.LinkedHashSet;

import org.junit.Test;
import org.processmining.acceptingpetrinet.models.AcceptingPetriNet;
import org.processmining.acceptingpetrinet.models.AcceptingPetriNetArray;
import org.processmining.acceptingpetrinet.models.impl.AcceptingPetriNetArrayFactory;
import org.processmining.acceptingpetrinet.models.impl.AcceptingPetriNetFactory;
import org.processmining.models.graphbased.directed.petrinet.Petrinet;
import org.processmining.models.graphbased.directed.petrinet.elements.Place;
import org.processmining.models.graphbased.directed.petrinet.elements.Transition;
import org.processmining.models.graphbased.directed.petrinet.impl.PetrinetFactory;
import org.processmining.models.semantics.petrinet.Marking;
import org.processmining.patternmining.core.patterns.PatternSet;
import org.processmining.patternmining.plugins.conversion.AcceptingPetriNetArrayToPatternSetPlugin;
import org.processmining.patternmining.plugins.conversion.PetriNetPatternSets;

public class AcceptingPetriNetArrayToPatternSetTest {

	/** A net that does the activities one after the other. */
	private static AcceptingPetriNet sequence(String... activities) {
		Petrinet net = PetrinetFactory.newPetrinet("test");
		Place place = net.addPlace("p0");
		Marking initial = new Marking(Arrays.asList(place));
		for (int i = 0; i < activities.length; i++) {
			Transition transition = net.addTransition(activities[i]);
			net.addArc(place, transition);
			place = net.addPlace("p" + (i + 1));
			net.addArc(transition, place);
		}
		return AcceptingPetriNetFactory.createAcceptingPetriNet(net, initial, new Marking(Arrays.asList(place)));
	}

	@Test
	public void onePatternPerNetInOrder() {
		AcceptingPetriNetArray array = AcceptingPetriNetArrayFactory
				.createAcceptingPetriNetArray(Arrays.asList(sequence("a", "b"), sequence("c")));

		PatternSet set = PetriNetPatternSets.of("Net", AcceptingPetriNetArrayToPatternSetPlugin.nets(array));

		assertEquals("Net", set.getName());
		assertEquals(2, set.size());
		assertEquals("Net 1", set.getPatterns().get(0).getName());
		assertEquals("Net 2", set.getPatterns().get(1).getName());
		assertEquals(new LinkedHashSet<>(Arrays.asList("a", "b")), set.getPatterns().get(0).getAlphabet());
		assertEquals(new LinkedHashSet<>(Arrays.asList("c")), set.getPatterns().get(1).getAlphabet());
		assertEquals(new LinkedHashSet<>(Arrays.asList(Arrays.asList("a", "b"))),
				set.getPatterns().get(0).getLanguage());
	}
}
