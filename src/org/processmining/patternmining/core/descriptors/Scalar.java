package org.processmining.patternmining.core.descriptors;

/** A descriptor result that is a single number. */
public final class Scalar implements DescriptorResult {

	private final double value;

	public Scalar(double value) {
		this.value = value;
	}

	public double getValue() {
		return value;
	}

	@Override
	public String toString() {
		return String.valueOf(value);
	}
}
