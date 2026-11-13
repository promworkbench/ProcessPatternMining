package org.processmining.patternmining.core.patterns;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * An episode: a partial order over activity occurrences. Nodes are referred to by index, so the same activity may occur
 * more than once.
 */
public class EpisodePattern implements Pattern {

	private final String name;
	private final List<String> nodeLabels;
	private final List<int[]> orderings;

	/**
	 * @param nodeLabels
	 *            the activity of each node; node {@code i} has label {@code nodeLabels.get(i)}
	 * @param orderings
	 *            pairs {@code {i, j}} meaning node {@code i} occurs before node {@code j}
	 */
	public EpisodePattern(String name, List<String> nodeLabels, List<int[]> orderings) {
		this.name = name;
		this.nodeLabels = Collections.unmodifiableList(new ArrayList<String>(nodeLabels));
		this.orderings = Collections.unmodifiableList(new ArrayList<int[]>(orderings));
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public String getType() {
		return "Episode";
	}

	@Override
	public Set<String> getAlphabet() {
		return new LinkedHashSet<String>(nodeLabels);
	}

	public List<String> getNodeLabels() {
		return nodeLabels;
	}

	public List<int[]> getOrderings() {
		return orderings;
	}

	/**
	 * The language is the set of linear extensions of the partial order (all orderings of the nodes that respect it).
	 */
	@Override
	public Set<List<String>> getLanguage(int maxLength) {
		// TODO: enumerate the linear extensions
		throw new UnsupportedOperationException("Not implemented yet");
	}
}
