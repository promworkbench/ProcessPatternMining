package org.processmining.patternmining.core.descriptors;

/**
 * Identifies a descriptor result in a {@link PatternSetDescription} and fixes its type, so results are stored and read
 * without casts. Keys are equal when their ids are equal; a descriptor with parameters should put them in the id (such
 * as {@code "redundancy(threshold=0.9)"}) so that runs with different parameters do not overwrite each other.
 *
 * @param <R>
 *            the type of the result
 */
public final class DescriptorKey<R extends DescriptorResult> {

	private final String id;

	public DescriptorKey(String id) {
		this.id = id;
	}

	public String getId() {
		return id;
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof DescriptorKey && id.equals(((DescriptorKey<?>) other).id);
	}

	@Override
	public int hashCode() {
		return id.hashCode();
	}

	@Override
	public String toString() {
		return id;
	}
}
