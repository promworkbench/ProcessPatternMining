package org.processmining.patternmining.core.patterns;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.processmining.acceptingpetrinet.models.AcceptingPetriNet;
import org.processmining.models.graphbased.directed.petrinet.elements.Transition;
import org.processmining.patternmining.core.language.PetriNetLanguage;

/**
 * A pattern given as an accepting Petri net (a net with an initial and final markings).
 */
public class PetriNetPattern extends AbstractPattern {

	private final AcceptingPetriNet net;

	public PetriNetPattern(String name, AcceptingPetriNet net) {
		super(name);
		this.net = net;
	}

	@Override
	protected Set<List<String>> computeLanguage() {
		return new PetriNetLanguage().compute(this);
	}

	@Override
	public String getType() {
		return "Petri net";
	}

	/** The labels of the visible transitions. */
	@Override
	public Set<String> getAlphabet() {
		Set<String> alphabet = new LinkedHashSet<>();
		for (Transition transition : net.getNet().getTransitions()) {
			if (!transition.isInvisible()) {
				alphabet.add(transition.getLabel());
			}
		}
		return alphabet;
	}

	public AcceptingPetriNet getNet() {
		return net;
	}
}
