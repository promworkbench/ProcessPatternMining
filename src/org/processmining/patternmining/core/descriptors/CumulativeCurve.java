package org.processmining.patternmining.core.descriptors;

/**
 * A descriptor result that puts the patterns of a set in an order and gives a value of the first patterns in that
 * order, for each number of patterns, such as the coverage of the log by the first patterns. Positions are counted from
 * 1.
 */
public final class CumulativeCurve implements DescriptorResult {

	private final int[] order;
	private final int[] position;
	private final double[] values;

	/**
	 * @param order
	 *            the position in the set of each pattern, in the order of the curve
	 * @param values
	 *            the value of the first 1, 2, ... patterns of the order
	 */
	public CumulativeCurve(int[] order, double[] values) {
		this.order = order.clone();
		this.values = values.clone();
		position = new int[order.length];
		for (int i = 0; i < order.length; i++) {
			position[order[i]] = i + 1;
		}
	}

	/** The number of patterns. */
	public int size() {
		return order.length;
	}

	/** The value of the first {@code i} patterns, for 1 up to the number of patterns. */
	public double getValue(int i) {
		return values[i - 1];
	}

	/** The position in the set of the {@code i}-th pattern of the order. */
	public int getPattern(int i) {
		return order[i - 1];
	}

	/** Where the pattern at this position in the set comes in the order. */
	public int getPosition(int pattern) {
		return position[pattern];
	}

	@Override
	public String toString() {
		StringBuilder text = new StringBuilder("[");
		for (int i = 1; i <= size(); i++) {
			text.append(i > 1 ? ", " : "").append(getPattern(i)).append('=').append(getValue(i));
		}
		return text.append(']').toString();
	}
}
