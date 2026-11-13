package org.processmining.patternmining.visualization.renderers;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.processmining.acceptingpetrinet.models.AcceptingPetriNet;
import org.processmining.models.graphbased.directed.petrinet.PetrinetEdge;
import org.processmining.models.graphbased.directed.petrinet.PetrinetNode;
import org.processmining.models.graphbased.directed.petrinet.elements.Arc;
import org.processmining.models.graphbased.directed.petrinet.elements.Place;
import org.processmining.models.graphbased.directed.petrinet.elements.Transition;
import org.processmining.models.semantics.petrinet.Marking;
import org.processmining.patternmining.core.patterns.PetriNetPattern;
import org.processmining.plugins.graphviz.dot.Dot;
import org.processmining.plugins.graphviz.dot.Dot.GraphDirection;
import org.processmining.plugins.graphviz.dot.DotNode;

/**
 * Draws an accepting Petri net. Places in the initial marking are green and show their tokens; places in a final
 * marking have a double border. Invisible transitions are small black boxes.
 */
public class PetriNetRenderer implements PatternRenderer<PetriNetPattern> {

	@Override
	public Dot render(PetriNetPattern pattern) {
		AcceptingPetriNet net = pattern.getNet();
		Set<Place> finalPlaces = new HashSet<>();
		for (Marking marking : net.getFinalMarkings()) {
			finalPlaces.addAll(marking.baseSet());
		}

		Dot dot = new Dot();
		dot.setDirection(GraphDirection.leftRight);
		Map<PetrinetNode, DotNode> nodes = new HashMap<>();
		for (Place place : net.getNet().getPlaces()) {
			int tokens = net.getInitialMarking().occurrences(place);
			DotNode node = dot.addNode(tokens == 0 ? "" : tokens == 1 ? "●" : String.valueOf(tokens));
			node.setOption("shape", "circle");
			node.setOption("width", "0.35");
			node.setOption("fixedsize", "true");
			if (tokens > 0) {
				node.setOption("style", "filled");
				node.setOption("fillcolor", "#cfe8cf");
			}
			if (finalPlaces.contains(place)) {
				node.setOption("peripheries", "2");
			}
			nodes.put(place, node);
		}
		for (Transition transition : net.getNet().getTransitions()) {
			DotNode node;
			if (transition.isInvisible()) {
				node = dot.addNode("");
				node.setOption("shape", "box");
				node.setOption("style", "filled");
				node.setOption("fillcolor", "black");
				node.setOption("width", "0.15");
				node.setOption("height", "0.35");
			} else {
				node = PatternRenderers.activity(dot, transition.getLabel());
			}
			nodes.put(transition, node);
		}
		for (PetrinetEdge<? extends PetrinetNode, ? extends PetrinetNode> edge : net.getNet().getEdges()) {
			int weight = edge instanceof Arc ? ((Arc) edge).getWeight() : 1;
			dot.addEdge(nodes.get(edge.getSource()), nodes.get(edge.getTarget()), weight > 1 ? String.valueOf(weight) : "");
		}
		return dot;
	}
}
