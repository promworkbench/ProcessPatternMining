package org.processmining.patternmining.core.language;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.processmining.patternmining.core.patterns.EpisodePattern;

/**
 * The language of an episode is the set of linear extensions of its partial order: every ordering of all nodes that
 * respects it. It is empty if the orderings contain a cycle.
 */
public class EpisodeLanguage implements Language<EpisodePattern> {

	@Override
	public Set<List<String>> compute(EpisodePattern episode) {
		Set<List<String>> language = new LinkedHashSet<>();
		extend(episode, new ArrayList<String>(), new boolean[episode.getNodeLabels().size()], language);
		return language;
	}

	/** Extends the trace with each node whose predecessors are all placed, until all nodes are placed. */
	private static void extend(EpisodePattern episode, List<String> trace, boolean[] placed,
			Set<List<String>> language) {
		if (trace.size() == placed.length) {
			language.add(new ArrayList<>(trace));
			return;
		}
		for (int node = 0; node < placed.length; node++) {
			if (!placed[node] && predecessorsPlaced(episode, node, placed)) {
				placed[node] = true;
				trace.add(episode.getNodeLabels().get(node));
				extend(episode, trace, placed, language);
				trace.remove(trace.size() - 1);
				placed[node] = false;
			}
		}
	}

	private static boolean predecessorsPlaced(EpisodePattern episode, int node, boolean[] placed) {
		for (int[] ordering : episode.getOrderings()) {
			if (ordering[1] == node && !placed[ordering[0]]) {
				return false;
			}
		}
		return true;
	}
}
