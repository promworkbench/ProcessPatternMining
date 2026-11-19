package org.processmining.tests.patternmining.language;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.processmining.tests.patternmining.language.LanguageAssert.assertLanguage;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;
import org.processmining.acceptingpetrinet.models.impl.AcceptingPetriNetFactory;
import org.processmining.models.graphbased.directed.petrinet.Petrinet;
import org.processmining.models.graphbased.directed.petrinet.elements.Place;
import org.processmining.models.graphbased.directed.petrinet.elements.Transition;
import org.processmining.models.graphbased.directed.petrinet.impl.PetrinetFactory;
import org.processmining.models.semantics.petrinet.Marking;
import org.processmining.patternmining.core.language.PetriNetLanguage;
import org.processmining.patternmining.core.patterns.PetriNetPattern;

public class PetriNetLanguageTest {

	private Petrinet net;
	private Map<String, Place> places;

	@Before
	public void newNet() {
		net = PetrinetFactory.newPetrinet("test");
		places = new HashMap<>();
	}

	private Place place(String name) {
		Place place = places.get(name);
		if (place == null) {
			place = net.addPlace(name);
			places.put(name, place);
		}
		return place;
	}

	/** Adds a transition from the input places to the output places; a {@code null} label makes it invisible. */
	private void transition(String label, String[] inputs, String... outputs) {
		Transition transition = net.addTransition(label == null ? "tau" : label);
		transition.setInvisible(label == null);
		for (String input : inputs) {
			net.addArc(place(input), transition);
		}
		for (String output : outputs) {
			net.addArc(transition, place(output));
		}
	}

	private static String[] from(String... places) {
		return places;
	}

	private Marking marking(String... names) {
		Marking marking = new Marking();
		for (String name : names) {
			marking.add(place(name));
		}
		return marking;
	}

	/** The language from one token in "start" to one token in "end". */
	private Set<List<String>> language() {
		Marking initial = marking("start");
		Marking end = marking("end");
		return new PetriNetLanguage().compute(new PetriNetPattern("net",
				AcceptingPetriNetFactory.createAcceptingPetriNet(net, initial, Collections.singleton(end))));
	}

	@Test
	public void sequenceGivesOneWord() {
		transition("a", from("start"), "p");
		transition("b", from("p"), "end");
		assertLanguage(language(), "a b");
	}

	@Test
	public void choiceGivesOneWordPerBranch() {
		transition("a", from("start"), "end");
		transition("b", from("start"), "end");
		assertLanguage(language(), "a", "b");
	}

	@Test
	public void parallelBranchesInterleave() {
		transition("split", from("start"), "p1", "p2");
		transition("a", from("p1"), "q1");
		transition("b", from("p2"), "q2");
		transition("join", from("q1", "q2"), "end");
		assertLanguage(language(), "split a b join", "split b a join");
	}

	@Test
	public void invisibleTransitionsAddNoLabel() {
		transition(null, from("start"), "p");
		transition("a", from("p"), "end");
		assertLanguage(language(), "a");
	}

	@Test
	public void finalMarkingMustBeReachedExactly() {
		// a leaves a token in "p" that nothing consumes
		transition("a", from("start"), "end", "p");
		assertLanguage(language());
	}

	@Test
	public void unreachableFinalMarkingGivesEmptyLanguage() {
		transition("a", from("start"), "p");
		assertLanguage(language());
	}

	@Test
	public void loopsAreBoundedByMaxLength() {
		// a (b a)* c, with a silent cycle on p that must not stop the playout
		transition("a", from("start"), "p");
		transition("b", from("p"), "start");
		transition(null, from("p"), "q");
		transition(null, from("q"), "p");
		transition("c", from("p"), "end");
		Set<List<String>> language = language();
		assertTrue(language.contains(LanguageAssert.word("a c")));
		assertTrue(language.contains(LanguageAssert.word("a b a c")));
		int longest = 0;
		for (List<String> word : language) {
			longest = Math.max(longest, word.size());
		}
		// a (b a)^k c has length 2k + 2, so the longest is the largest such length within the bound
		assertEquals(PetriNetLanguage.MAX_LENGTH - PetriNetLanguage.MAX_LENGTH % 2, longest);
		assertEquals(PetriNetLanguage.MAX_LENGTH / 2, language.size());
	}

	@Test(timeout = 10000)
	public void tokensThatCannotBeTakenOutEndThePlayout() {
		// a silent transition without input places fills p without bound, but b can take only so many tokens out
		transition("a", from("start"), "p");
		transition(null, from(), "p");
		transition("b", from("p"), "end");
		assertLanguage(language(), "a b");
	}
}
