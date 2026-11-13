package org.processmining.patternmining.core.patterns;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.processmining.patternmining.core.language.EpisodeLanguage;

/**
 * An episode: a partial order over activity occurrences. Nodes are referred to by index, so the same activity may occur
 * more than once.
 */
public class EpisodePattern extends AbstractPattern {

	private final List<String> nodeLabels;
	private final List<int[]> orderings;

	/**
	 * @param nodeLabels
	 *            the activity of each node; node {@code i} has label {@code nodeLabels.get(i)}
	 * @param orderings
	 *            pairs {@code {i, j}} meaning node {@code i} occurs before node {@code j}
	 */
	public EpisodePattern(String name, List<String> nodeLabels, List<int[]> orderings) {
		super(name);
		this.nodeLabels = Collections.unmodifiableList(new ArrayList<String>(nodeLabels));
		this.orderings = Collections.unmodifiableList(new ArrayList<int[]>(orderings));
	}

	@Override
	protected Set<List<String>> computeLanguage() {
		return new EpisodeLanguage().compute(this);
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
}
