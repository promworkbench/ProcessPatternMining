package org.processmining.patternmining.visualization.descriptors;

import org.processmining.patternmining.core.descriptors.PatternSetDescription;

/**
 * Shows the result of one descriptor in a {@link DescriptionPanel}: decides its title, labels, ordering and whether it
 * becomes a tile or a chart.
 *
 * @param <R>
 *            the descriptor's result type
 */
public interface DescriptorPresenter<R> {

	/**
	 * @param description
	 *            the description the result is part of, for views that combine several results
	 */
	void present(R result, PatternSetDescription description, DescriptionPanel panel);
}
