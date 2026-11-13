package org.processmining.patternmining.visualization.renderers;

import java.util.ArrayList;
import java.util.List;

import org.processmining.patternmining.core.patterns.EpisodePattern;
import org.processmining.plugins.graphviz.dot.Dot;
import org.processmining.plugins.graphviz.dot.Dot.GraphDirection;
import org.processmining.plugins.graphviz.dot.DotNode;

/**
 * Draws an episode as its activities with an arrow for each ordering. Orderings implied by others (a before c, when a
 * before b and b before c are given) are left out to keep the drawing readable.
 */
public class EpisodeRenderer implements PatternRenderer<EpisodePattern> {

	@Override
	public Dot render(EpisodePattern pattern) {
		int n = pattern.getNodeLabels().size();
		boolean[][] before = new boolean[n][n];
		for (int[] ordering : pattern.getOrderings()) {
			before[ordering[0]][ordering[1]] = true;
		}
		for (int k = 0; k < n; k++) {
			for (int i = 0; i < n; i++) {
				for (int j = 0; j < n; j++) {
					before[i][j] |= before[i][k] && before[k][j];
				}
			}
		}

		Dot dot = new Dot();
		dot.setDirection(GraphDirection.leftRight);
		List<DotNode> nodes = new ArrayList<>();
		for (String label : pattern.getNodeLabels()) {
			nodes.add(PatternRenderers.activity(dot, label));
		}
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < n; j++) {
				if (i != j && before[i][j] && !implied(before, i, j)) {
					dot.addEdge(nodes.get(i), nodes.get(j));
				}
			}
		}
		return dot;
	}

	private static boolean implied(boolean[][] before, int i, int j) {
		for (int k = 0; k < before.length; k++) {
			if (k != i && k != j && before[i][k] && before[k][j]) {
				return true;
			}
		}
		return false;
	}
}
