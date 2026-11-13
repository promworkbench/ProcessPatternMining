package org.processmining.patternmining.visualization.renderers;

import org.processmining.patternmining.core.patterns.SequencePattern;
import org.processmining.plugins.graphviz.dot.Dot;
import org.processmining.plugins.graphviz.dot.Dot.GraphDirection;
import org.processmining.plugins.graphviz.dot.DotNode;

/** Draws a sequence as a chain of activities. */
public class SequenceRenderer implements PatternRenderer<SequencePattern> {

	@Override
	public Dot render(SequencePattern pattern) {
		Dot dot = new Dot();
		dot.setDirection(GraphDirection.leftRight);
		DotNode previous = null;
		for (String activity : pattern.getActivities()) {
			DotNode node = PatternRenderers.activity(dot, activity);
			if (previous != null) {
				dot.addEdge(previous, node);
			}
			previous = node;
		}
		return dot;
	}
}
