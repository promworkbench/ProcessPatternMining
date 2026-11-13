package org.processmining.patternmining.visualization.descriptors;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import org.processmining.patternmining.algorithms.description.descriptors.AlphabetDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.AveragePatternSizeDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.PatternCountDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.PatternSizeDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.PatternTypeDescriptor;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.DescriptorResult;
import org.processmining.patternmining.core.descriptors.Distribution;
import org.processmining.patternmining.core.descriptors.PatternSetDescription;
import org.processmining.patternmining.core.descriptors.Scalar;

/**
 * Picks the presenter for a descriptor result by its key. Results without a registered presenter are shown by their
 * shape: a {@link Scalar} as a tile, a {@link Distribution} as a chart, both titled with the key id.
 */
public final class DescriptorPresenters {

	private static final Map<DescriptorKey<?>, DescriptorPresenter<?>> PRESENTERS = new HashMap<>();

	static {
		register(PatternCountDescriptor.KEY, (count, panel) -> panel.addTile("Patterns", count.getValue()));
		register(AlphabetDescriptor.KEY, (perActivity, panel) -> {
			panel.addTile("Activities", perActivity.getCounts().size());
			panel.addChart("Patterns containing each activity", byCountDescending(perActivity.getCounts()));
		});
		register(AveragePatternSizeDescriptor.KEY,
				(average, panel) -> panel.addTile("Average activities per pattern", average.getValue()));
		register(PatternTypeDescriptor.KEY,
				(perType, panel) -> panel.addChart("Patterns by type", new TreeMap<>(perType.getCounts())));
		register(PatternSizeDescriptor.KEY, (perSize, panel) -> {
			Map<String, Integer> bars = new LinkedHashMap<>();
			for (Map.Entry<Integer, Integer> entry : new TreeMap<>(perSize.getCounts()).entrySet()) {
				bars.put(entry.getKey() + (entry.getKey() == 1 ? " activity" : " activities"), entry.getValue());
			}
			panel.addChart("Patterns by number of activities", bars);
		});
	}

	private DescriptorPresenters() {
	}

	public static <R extends DescriptorResult> void register(DescriptorKey<R> key, DescriptorPresenter<R> presenter) {
		PRESENTERS.put(key, presenter);
	}

	@SuppressWarnings("unchecked") // safe by register
	static <R extends DescriptorResult> void present(DescriptorKey<R> key, PatternSetDescription description,
			DescriptionPanel panel) {
		R result = description.get(key);
		DescriptorPresenter<R> presenter = (DescriptorPresenter<R>) PRESENTERS.get(key);
		if (presenter != null) {
			presenter.present(result, panel);
		} else if (result instanceof Scalar) {
			panel.addTile(key.getId(), ((Scalar) result).getValue());
		} else if (result instanceof Distribution) {
			Map<String, Integer> counts = new HashMap<>();
			for (Map.Entry<?, Integer> entry : ((Distribution<?>) result).getCounts().entrySet()) {
				counts.put(String.valueOf(entry.getKey()), entry.getValue());
			}
			panel.addChart(key.getId(), byCountDescending(counts));
		}
	}

	/** Most frequent first, ties by name. */
	private static Map<String, Integer> byCountDescending(Map<String, Integer> counts) {
		Map<String, Integer> sorted = new LinkedHashMap<>();
		counts.entrySet().stream()
				.sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
						.thenComparing(Map.Entry.comparingByKey()))
				.forEachOrdered(entry -> sorted.put(entry.getKey(), entry.getValue()));
		return sorted;
	}
}
