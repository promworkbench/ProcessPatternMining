package org.processmining.patternmining.core.patterns;

import java.util.List;
import java.util.Set;

import org.processmining.acceptingpetrinet.models.AcceptingPetriNet;

/**
 * A pattern given as an accepting Petri net (a net with an initial and final markings).
 */
public class PetriNetPattern implements Pattern {

	private final String name;
	private final AcceptingPetriNet net;

	public PetriNetPattern(String name, AcceptingPetriNet net) {
		this.name = name;
		this.net = net;
	}

	@Override
	public String getName() {
		return name;
	}

	public AcceptingPetriNet getNet() {
		return net;
	}

	/**
	 * The language is the set of visible-label sequences of runs from the initial marking to a final marking.
	 */
	@Override
	public Set<List<String>> getLanguage(int maxLength) {
		// TODO: bounded breadth-first playout from the initial marking to a final marking
		throw new UnsupportedOperationException("Not implemented yet");
	}
}
