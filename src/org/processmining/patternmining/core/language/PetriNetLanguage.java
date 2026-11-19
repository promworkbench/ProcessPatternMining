package org.processmining.patternmining.core.language;

import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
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

/**
 * The language of a Petri net is the set of visible-label sequences of runs from the initial marking to a final
 * marking. Found by a breadth-first playout, so shorter sequences come first. Invisible transitions add no label; only
 * regular arcs (with their weights) are considered. Sequences longer than {@link #MAX_LENGTH} are left out, which
 * keeps the language finite for nets with loops. Markings with more tokens in a place than the visible transitions
 * can still take out of it within that length are not followed, as no final marking is reachable from them. The net
 * must not be able to create tokens without bound in a place that an invisible transition takes tokens from, as the
 * playout would then not end.
 */
public class PetriNetLanguage implements Language<PetriNetPattern> {

	/** The longest sequence in the language. */
	public static final int MAX_LENGTH = 10;

	@Override
	public Set<List<String>> compute(PetriNetPattern pattern) {
		AcceptingPetriNet net = pattern.getNet();
		List<Place> places = new ArrayList<>(net.getNet().getPlaces());
		List<Transition> transitions = new ArrayList<>(net.getNet().getTransitions());
		int[][] consumed = new int[transitions.size()][places.size()];
		int[][] produced = new int[transitions.size()][places.size()];
		for (PetrinetEdge<? extends PetrinetNode, ? extends PetrinetNode> edge : net.getNet().getEdges()) {
			if (edge instanceof Arc) {
				int weight = ((Arc) edge).getWeight();
				if (edge.getSource() instanceof Place) {
					consumed[transitions.indexOf(edge.getTarget())][places.indexOf(edge.getSource())] += weight;
				} else {
					produced[transitions.indexOf(edge.getSource())][places.indexOf(edge.getTarget())] += weight;
				}
			}
		}
		Set<List<Integer>> finalMarkings = new HashSet<>();
		for (Marking marking : net.getFinalMarkings()) {
			finalMarkings.add(tokens(marking, places));
		}
		// per place: the most tokens in a final marking, and the most that one visible transition takes out of it
		int[] kept = new int[places.size()];
		int[] taken = new int[places.size()];
		for (int p = 0; p < places.size(); p++) {
			for (List<Integer> marking : finalMarkings) {
				kept[p] = Math.max(kept[p], marking.get(p));
			}
			for (int t = 0; t < transitions.size() && taken[p] >= 0; t++) {
				// no limit for a place that an invisible transition takes tokens from
				taken[p] = consumed[t][p] > 0 && transitions.get(t).isInvisible() ? -1 : Math.max(taken[p], consumed[t][p]);
			}
		}

		Set<List<String>> language = new LinkedHashSet<>();
		Map.Entry<List<Integer>, List<String>> start = new SimpleImmutableEntry<>(tokens(net.getInitialMarking(), places),
				new ArrayList<String>());
		Set<Map.Entry<List<Integer>, List<String>>> seen = new HashSet<>();
		Deque<Map.Entry<List<Integer>, List<String>>> todo = new ArrayDeque<>();
		seen.add(start);
		todo.add(start);
		while (!todo.isEmpty()) {
			Map.Entry<List<Integer>, List<String>> state = todo.poll();
			List<Integer> marking = state.getKey();
			List<String> trace = state.getValue();
			if (finalMarkings.contains(marking)) {
				language.add(trace);
			}
			for (int t = 0; t < transitions.size(); t++) {
				Transition transition = transitions.get(t);
				if (!enabled(marking, consumed[t]) || (!transition.isInvisible() && trace.size() == MAX_LENGTH)) {
					continue;
				}
				List<Integer> next = new ArrayList<>(marking);
				for (int p = 0; p < places.size(); p++) {
					next.set(p, next.get(p) - consumed[t][p] + produced[t][p]);
				}
				List<String> nextTrace = trace;
				if (!transition.isInvisible()) {
					nextTrace = new ArrayList<>(trace);
					nextTrace.add(transition.getLabel());
				}
				if (!canEmpty(next, kept, taken, MAX_LENGTH - nextTrace.size())) {
					continue;
				}
				Map.Entry<List<Integer>, List<String>> nextState = new SimpleImmutableEntry<>(next, nextTrace);
				if (seen.add(nextState)) {
					todo.add(nextState);
				}
			}
		}
		return language;
	}

	private static List<Integer> tokens(Marking marking, List<Place> places) {
		List<Integer> tokens = new ArrayList<>();
		for (Place place : places) {
			tokens.add(marking.occurrences(place));
		}
		return tokens;
	}

	/** Whether so many visible transitions can still bring every place down to its tokens in a final marking. */
	private static boolean canEmpty(List<Integer> marking, int[] kept, int[] taken, int left) {
		for (int p = 0; p < kept.length; p++) {
			if (taken[p] >= 0 && marking.get(p) > kept[p] + left * taken[p]) {
				return false;
			}
		}
		return true;
	}

	private static boolean enabled(List<Integer> marking, int[] consumed) {
		for (int p = 0; p < consumed.length; p++) {
			if (marking.get(p) < consumed[p]) {
				return false;
			}
		}
		return true;
	}
}
