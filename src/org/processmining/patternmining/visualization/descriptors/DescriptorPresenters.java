package org.processmining.patternmining.visualization.descriptors;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.processmining.patternmining.algorithms.description.descriptors.set.ActivityCountDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.set.AlphabetDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.set.AveragePatternSizeDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.CoverageDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.set.LanguageDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.set.PatternCountDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.set.PatternSizeDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.set.PatternTypeDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.SupportDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.WordSupportDescriptor;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.DescriptorResult;
import org.processmining.patternmining.core.descriptors.Distribution;
import org.processmining.patternmining.core.descriptors.PatternSetDescription;
import org.processmining.patternmining.core.descriptors.Scalar;
import org.processmining.patternmining.visualization.LanguageView;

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
		tile(CoverageDescriptor.KEY, "Log coverage");
		chart(AlphabetDescriptor.KEY, "Patterns containing each activity");
		chart(PatternTypeDescriptor.KEY, "Patterns by type").sortedBy(Comparator.naturalOrder());
		chart(PatternSizeDescriptor.KEY, "Patterns by number of activities").sortedBy(Comparator.naturalOrder())
				.format(n -> n + (n == 1 ? " activity" : " activities"));
		register(LanguageDescriptor.KEY, DescriptorPresenters::presentLanguage);
		// shown as a column of the collective language
		register(WordSupportDescriptor.KEY, (result, description, panel) -> {
		});
		tile(SupportDescriptor.KEY, "Share of traces with a pattern");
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
			custom.present(result, description, panel);
		} else if (result instanceof Scalar) {
			panel.addTile(title, ((Scalar) result).getValue());
		} else if (result instanceof Distribution) {
			panel.addChart(title, bars(key, (Distribution<?>) result));
		}
	}

	/**
	 * The collective language: words shared by most patterns first, then shorter words first. If the support of the
	 * words in a log is known, it is shown as well.
	 */
	private static void presentLanguage(Distribution<List<String>> result, PatternSetDescription description,
			DescriptionPanel panel) {
		Distribution<List<String>> wordSupport = description.get(WordSupportDescriptor.KEY);
		List<Map.Entry<List<String>, Integer>> entries = new ArrayList<>(result.getCounts().entrySet());
		entries.sort(Comparator.<Map.Entry<List<String>, Integer>>comparingInt(e -> -e.getValue())
				.thenComparingInt(e -> e.getKey().size()).thenComparing(e -> e.getKey().toString()));
		List<List<String>> words = new ArrayList<>();
		List<Integer> counts = new ArrayList<>();
		List<Integer> support = new ArrayList<>();
		for (Map.Entry<List<String>, Integer> entry : entries) {
			words.add(entry.getKey());
			counts.add(entry.getValue());
			support.add(wordSupport == null ? 0 : wordSupport.getCount(entry.getKey()));
		}
		LanguageView view;
		if (wordSupport == null) {
			view = new LanguageView("Patterns");
			view.setWords(words, counts);
		} else {
			view = new LanguageView("Patterns", "Support");
			view.setWords(words, counts, support);
		}
		panel.addSection("Collective language", view);
	}

	@SuppressWarnings("unchecked") // safe by chart: a style is stored only under a key of the same category type
	private static <K> Map<String, Integer> bars(DescriptorKey<?> key, Distribution<K> distribution) {
		ChartStyle<K> style = (ChartStyle<K>) CHART_STYLES.get(key);
		return (style == null ? new ChartStyle<K>() : style).bars(distribution);
	}
}
