package org.processmining.patternmining.visualization.descriptors;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

import org.processmining.patternmining.algorithms.description.descriptors.ActivityCountDescriptor;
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
 * Presents descriptor results by their shape: a {@link Scalar} as a tile, a {@link Distribution} as a bar chart. Per
 * key only a title and, for charts, a {@link ChartStyle} are configured; keys without them use the key id and the
 * default style. A key that needs a custom view can {@link #register} its own presenter.
 */
public final class DescriptorPresenters {

	private static final Map<DescriptorKey<?>, String> TITLES = new HashMap<>();
	private static final Map<DescriptorKey<?>, ChartStyle<?>> CHART_STYLES = new HashMap<>();
	private static final Map<DescriptorKey<?>, DescriptorPresenter<?>> CUSTOM = new HashMap<>();

	static {
		tile(PatternCountDescriptor.KEY, "Patterns");
		tile(ActivityCountDescriptor.KEY, "Activities");
		tile(AveragePatternSizeDescriptor.KEY, "Average activities per pattern");
		chart(AlphabetDescriptor.KEY, "Patterns containing each activity");
		chart(PatternTypeDescriptor.KEY, "Patterns by type").sortedBy(Comparator.naturalOrder());
		chart(PatternSizeDescriptor.KEY, "Patterns by number of activities").sortedBy(Comparator.naturalOrder())
				.format(n -> n + (n == 1 ? " activity" : " activities"));
	}

	private DescriptorPresenters() {
	}

	public static void tile(DescriptorKey<Scalar> key, String title) {
		TITLES.put(key, title);
	}

	public static <K> ChartStyle<K> chart(DescriptorKey<Distribution<K>> key, String title) {
		ChartStyle<K> style = new ChartStyle<>();
		TITLES.put(key, title);
		CHART_STYLES.put(key, style);
		return style;
	}

	/** Replaces the shape-based view of this key with a custom one. */
	public static <R extends DescriptorResult> void register(DescriptorKey<R> key, DescriptorPresenter<R> presenter) {
		CUSTOM.put(key, presenter);
	}

	@SuppressWarnings("unchecked") // safe by register
	static <R extends DescriptorResult> void present(DescriptorKey<R> key, PatternSetDescription description,
			DescriptionPanel panel) {
		R result = description.get(key);
		DescriptorPresenter<R> custom = (DescriptorPresenter<R>) CUSTOM.get(key);
		String title = TITLES.getOrDefault(key, key.getId());
		if (custom != null) {
			custom.present(result, panel);
		} else if (result instanceof Scalar) {
			panel.addTile(title, ((Scalar) result).getValue());
		} else if (result instanceof Distribution) {
			panel.addChart(title, bars(key, (Distribution<?>) result));
		}
	}

	@SuppressWarnings("unchecked") // safe by chart: a style is stored only under a key of the same category type
	private static <K> Map<String, Integer> bars(DescriptorKey<?> key, Distribution<K> distribution) {
		ChartStyle<K> style = (ChartStyle<K>) CHART_STYLES.get(key);
		return (style == null ? new ChartStyle<K>() : style).bars(distribution);
	}
}
