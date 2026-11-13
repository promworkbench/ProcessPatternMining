package org.processmining.patternmining.visualization.descriptors;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import org.processmining.patternmining.algorithms.description.descriptors.AlphabetDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.AveragePatternSizeDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.PatternCountDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.PatternSizeDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.PatternTypeDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.SetDescriptor;

/**
 * Picks the presenter for a descriptor result by the descriptor's class. Results without a presenter are not shown.
 */
public final class DescriptorPresenters {

	private static final Map<Class<?>, DescriptorPresenter<?>> PRESENTERS = new LinkedHashMap<>();

	static {
		register(PatternCountDescriptor.class, (count, panel) -> panel.addTile("Patterns", count));
		register(AlphabetDescriptor.class, (perActivity, panel) -> {
			panel.addTile("Activities", perActivity.size());
			panel.addChart("Patterns containing each activity", byCountDescending(perActivity));
		});
		register(AveragePatternSizeDescriptor.class,
				(average, panel) -> panel.addTile("Average activities per pattern", average));
		register(PatternTypeDescriptor.class,
				(perType, panel) -> panel.addChart("Patterns by type", new TreeMap<>(perType)));
		register(PatternSizeDescriptor.class, (perSize, panel) -> {
			Map<String, Integer> bars = new LinkedHashMap<>();
			for (Map.Entry<Integer, Integer> entry : new TreeMap<>(perSize).entrySet()) {
				bars.put(entry.getKey() + (entry.getKey() == 1 ? " activity" : " activities"), entry.getValue());
			}
			panel.addChart("Patterns by number of activities", bars);
		});
	}

	private DescriptorPresenters() {
	}

	public static <R> void register(Class<? extends SetDescriptor<R>> descriptor, DescriptorPresenter<R> presenter) {
		PRESENTERS.put(descriptor, presenter);
	}

	@SuppressWarnings("unchecked")
	static void present(Class<?> descriptor, Object result, DescriptionPanel panel) {
		DescriptorPresenter<Object> presenter = (DescriptorPresenter<Object>) PRESENTERS.get(descriptor);
		if (presenter != null) {
			presenter.present(result, panel);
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
