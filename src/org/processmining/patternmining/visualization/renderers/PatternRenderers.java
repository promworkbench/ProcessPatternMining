package org.processmining.patternmining.visualization.renderers;

import java.util.LinkedHashMap;
import java.util.Map;

import org.processmining.patternmining.core.patterns.EpisodePattern;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PetriNetPattern;
import org.processmining.patternmining.core.patterns.SequencePattern;
import org.processmining.plugins.graphviz.dot.Dot;
import org.processmining.plugins.graphviz.dot.DotNode;

/**
 * Picks the renderer for a pattern by its class. Patterns without a renderer are drawn as their activities only.
 */
public final class PatternRenderers {

	private static final Map<Class<?>, PatternRenderer<?>> RENDERERS = new LinkedHashMap<>();

	static {
		register(SequencePattern.class, new SequenceRenderer());
		register(EpisodePattern.class, new EpisodeRenderer());
		register(PetriNetPattern.class, new PetriNetRenderer());
	}

	private PatternRenderers() {
	}

	public static <P extends Pattern> void register(Class<P> type, PatternRenderer<? super P> renderer) {
		RENDERERS.put(type, renderer);
	}

	@SuppressWarnings("unchecked")
	public static Dot render(Pattern pattern) {
		for (Map.Entry<Class<?>, PatternRenderer<?>> entry : RENDERERS.entrySet()) {
			if (entry.getKey().isInstance(pattern)) {
				return ((PatternRenderer<Pattern>) entry.getValue()).render(pattern);
			}
		}
		Dot dot = new Dot();
		for (String activity : pattern.getAlphabet()) {
			activity(dot, activity);
		}
		return dot;
	}

	/** Adds an activity node in the style shared by all renderers. */
	static DotNode activity(Dot dot, String label) {
		DotNode node = dot.addNode(label);
		node.setOption("shape", "box");
		node.setOption("style", "rounded,filled");
		node.setOption("fillcolor", "#e8eef7");
		return node;
	}
}
