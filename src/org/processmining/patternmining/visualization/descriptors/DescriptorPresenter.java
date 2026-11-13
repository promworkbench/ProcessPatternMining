package org.processmining.patternmining.visualization.descriptors;

/**
 * Shows the result of one descriptor in a {@link DescriptionPanel}: decides its title, labels, ordering and whether it
 * becomes a tile or a chart.
 *
 * @param <R>
 *            the descriptor's result type
 */
public interface DescriptorPresenter<R> {

	void present(R result, DescriptionPanel panel);
}
