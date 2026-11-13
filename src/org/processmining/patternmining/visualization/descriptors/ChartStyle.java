package org.processmining.patternmining.visualization.descriptors;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.processmining.patternmining.core.descriptors.Distribution;

/**
 * How the bars of a {@link Distribution} chart are labelled and ordered. By default a category is labelled with its
 * {@code toString} and the bars are ordered by count, highest first, ties by label.
 *
 * @param <K>
 *            the category type
 */
public final class ChartStyle<K> {

	private Function<? super K, String> format = String::valueOf;
	private Comparator<? super K> order;

	public ChartStyle<K> format(Function<? super K, String> format) {
		this.format = format;
		return this;
	}

	/** Orders the bars by category instead of by count. */
	public ChartStyle<K> sortedBy(Comparator<? super K> order) {
		this.order = order;
		return this;
	}

	Map<String, Integer> bars(Distribution<K> distribution) {
		List<Map.Entry<K, Integer>> entries = new ArrayList<>(distribution.getCounts().entrySet());
		if (order != null) {
			entries.sort((a, b) -> order.compare(a.getKey(), b.getKey()));
		} else {
			Comparator<Map.Entry<K, Integer>> byLabel = Comparator.comparing(entry -> format.apply(entry.getKey()));
			entries.sort(Map.Entry.<K, Integer>comparingByValue(Comparator.reverseOrder()).thenComparing(byLabel));
		}
		Map<String, Integer> bars = new LinkedHashMap<>();
		for (Map.Entry<K, Integer> entry : entries) {
			bars.put(format.apply(entry.getKey()), entry.getValue());
		}
		return bars;
	}
}
