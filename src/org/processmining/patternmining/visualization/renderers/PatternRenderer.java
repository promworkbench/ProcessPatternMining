package org.processmining.patternmining.visualization.renderers;

import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.plugins.graphviz.dot.Dot;

/** Draws one pattern type as a Graphviz graph. */
public interface PatternRenderer<P extends Pattern> {

	Dot render(P pattern);
}
