package org.processmining.patternmining.plugins.conversion;

import java.util.ArrayList;
import java.util.List;

import org.processmining.acceptingpetrinet.models.AcceptingPetriNet;
import org.processmining.patternmining.core.patterns.PatternSet;
import org.processmining.patternmining.core.patterns.PetriNetPattern;

/** Wraps the nets that a discovery algorithm found into a pattern set. */
public final class PetriNetPatternSets {

	private PetriNetPatternSets() {
	}

	/** One pattern per net, named {@code "<name> 1"}, {@code "<name> 2"}, ... in the order of the nets. */
	public static PatternSet of(String name, List<AcceptingPetriNet> nets) {
		List<PetriNetPattern> patterns = new ArrayList<>();
		for (int i = 0; i < nets.size(); i++) {
			patterns.add(new PetriNetPattern(name + " " + (i + 1), nets.get(i)));
		}
		return new PatternSet(name, patterns);
	}
}
