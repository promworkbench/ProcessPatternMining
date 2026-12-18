package org.processmining.patternmining.visualization.descriptors;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.prefs.Preferences;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import org.processmining.patternmining.algorithms.description.descriptors.set.ActivityCountDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.set.AlphabetDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.set.AveragePatternSizeDescriptor;
import org.processmining.patternmining.algorithms.description.PatternOrdering;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.ActivityCoverageDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.CoverageCurveDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.CoverageDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.PrecisionDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.set.LanguageDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.set.PatternCountDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.set.PatternSizeDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.set.PatternTypeDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.SupportDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.WordSupportDescriptor;
import org.processmining.patternmining.core.descriptors.CumulativeCurve;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.DescriptorResult;
import org.processmining.patternmining.core.descriptors.Distribution;
import org.processmining.patternmining.core.descriptors.PatternSetDescription;
import org.processmining.patternmining.core.descriptors.Scalar;
import org.processmining.patternmining.visualization.LanguageView;
import org.processmining.patternmining.visualization.LineChart;

/**
 * Presents descriptor results by their shape: a {@link Scalar} as a tile, a {@link Distribution} as a bar chart, a
 * {@link CumulativeCurve} as a line chart, all curves together on one card with a list to choose the ordering. Per
 * key only a title, an explanation and, for charts, a {@link ChartStyle} are configured; keys without them use the key id and the
 * default style. A key that needs a custom view can {@link #register} its own presenter.
 */
public final class DescriptorPresenters {

	private static final Map<DescriptorKey<?>, String> TITLES = new HashMap<>();
	private static final Map<DescriptorKey<?>, String> HELP = new HashMap<>();
	private static final Map<DescriptorKey<?>, ChartStyle<?>> CHART_STYLES = new HashMap<>();
	private static final Map<DescriptorKey<?>, DescriptorPresenter<?>> CUSTOM = new HashMap<>();
	/** The name of each coverage curve in the list of the curve card. */
	private static final Map<DescriptorKey<?>, String> CHOICES = new HashMap<>();
	private static final Preferences PREFERENCES = Preferences.userNodeForPackage(DescriptorPresenters.class);
	/** The preference with the key id of the coverage curve that was chosen last. */
	private static final String CHOSEN_CURVE = "curve";
	private static final String CURVE_TITLE = "Coverage curve";
	private static final String CURVE_HELP = "The log coverage of the first patterns, for each number of patterns."
			+ " Which patterns come first depends on the chosen order; hover over the list to see what the order"
			+ " means. Customize decides which orders are in the list.";

	static {
		tile(PatternCountDescriptor.KEY, "Patterns", "The number of patterns in the set.");
		tile(ActivityCountDescriptor.KEY, "Activities",
				"The number of different activities that appear in at least one pattern.");
		tile(AveragePatternSizeDescriptor.KEY, "Average activities per pattern",
				"The number of different activities of a pattern, averaged over all patterns.");
		tile(CoverageDescriptor.key(1), "Log coverage",
				"The fraction of the events of the log that are part of an occurrence of at least one pattern.");
		tile(CoverageDescriptor.key(2), "Duplicate coverage",
				"The fraction of the events of the log that are part of occurrences of at least two different patterns.");
		tile(PrecisionDescriptor.KEY, "Language seen in the log",
				"The fraction of the words of the collective language that occur in at least one trace of the log.");
		tile(SupportDescriptor.KEY, "Share of traces with a pattern",
				"The fraction of the traces of the log in which at least one pattern occurs.");
		tile(ActivityCoverageDescriptor.KEY, "Activities covered",
				"The share of the activities of the log with at least one covered event.");
		chart(AlphabetDescriptor.KEY, "Patterns containing each activity",
				"For each activity, the number of patterns that contain it.");
		chart(PatternTypeDescriptor.KEY, "Patterns by type",
				"The number of patterns of each kind of model, such as Petri nets or sequences.")
						.sortedBy(Comparator.naturalOrder());
		chart(PatternSizeDescriptor.KEY, "Patterns by number of activities",
				"The number of patterns of each size, where the size of a pattern is its number of different activities.")
						.sortedBy(Comparator.naturalOrder())
						.format(n -> n + (n == 1 ? " activity" : " activities"));
		curve(CoverageCurveDescriptor.key(PatternOrdering.byAddedCoverageGreedy()), "Coverage curve by added coverage",
				"By added coverage", "Greedy for collective coverage: each next pattern is the one that adds the most"
						+ " coverage to the ones before it. Where the curve flattens, the remaining patterns cover mostly"
						+ " what the ones before them already cover.");
		curve(CoverageCurveDescriptor.key(PatternOrdering.byOwnCoverage()), "Coverage curve by own coverage",
				"By own coverage", "The patterns are ordered by their own coverage, most first. Where the curve rises"
						+ " less than the next pattern covers on its own, that pattern covers what the ones before it"
						+ " already cover.");
		register(LanguageDescriptor.KEY, "Collective language",
				"The words (sequences of activities) that the patterns allow. For each word, Patterns is the number of"
						+ " patterns that allow it. Words allowed by the most patterns come first.",
				DescriptorPresenters::presentLanguage);
		// shown as a column of the collective language
		register(WordSupportDescriptor.KEY, "Support of each word",
				"The Support column of the collective language: the number of traces of the log in which the word"
						+ " occurs.",
				(result, description, panel) -> {
				});
	}

	private DescriptorPresenters() {
	}

	/**
	 * @param help
	 *            explains to the user what the descriptor covers
	 */
	public static void tile(DescriptorKey<Scalar> key, String title, String help) {
		TITLES.put(key, title);
		HELP.put(key, help);
	}

	public static <K> ChartStyle<K> chart(DescriptorKey<Distribution<K>> key, String title, String help) {
		ChartStyle<K> style = new ChartStyle<>();
		TITLES.put(key, title);
		HELP.put(key, help);
		CHART_STYLES.put(key, style);
		return style;
	}

	/** Replaces the shape-based view of this key with a custom one. */
	public static <R extends DescriptorResult> void register(DescriptorKey<R> key, String title, String help,
			DescriptorPresenter<R> presenter) {
		TITLES.put(key, title);
		HELP.put(key, help);
		CUSTOM.put(key, presenter);
	}

	/**
	 * Configures a coverage curve. All curves share one card, on which the user chooses the ordering.
	 *
	 * @param choice
	 *            the name of the ordering in the list of the card
	 * @param help
	 *            explains the ordering
	 */
	public static void curve(DescriptorKey<CumulativeCurve> key, String title, String choice, String help) {
		TITLES.put(key, title);
		HELP.put(key, help);
		CHOICES.put(key, choice);
	}

	/** The title of the descriptor: the configured one, or the key id. */
	public static String title(DescriptorKey<?> key) {
		return TITLES.getOrDefault(key, key.getId());
	}

	/** The explanation of the descriptor, or {@code null} if it has none. */
	static String help(DescriptorKey<?> key) {
		return HELP.get(key);
	}

	@SuppressWarnings("unchecked") // safe by register
	static <R extends DescriptorResult> void present(DescriptorKey<R> key, PatternSetDescription description,
			DescriptionPanel panel) {
		R result = description.get(key);
		DescriptorPresenter<R> custom = (DescriptorPresenter<R>) CUSTOM.get(key);
		if (custom != null) {
			custom.present(result, description, panel);
		} else if (result instanceof Scalar) {
			panel.addTile(key, ((Scalar) result).getValue());
		} else if (result instanceof Distribution) {
			panel.addChart(key, bars(key, (Distribution<?>) result));
		} else if (result instanceof CumulativeCurve) {
			presentCurves(key, description, panel);
		}
	}

	/**
	 * One card for all coverage curves that the user wants to see, with a list to choose the ordering. The card belongs
	 * to the first of those curves; the others add nothing.
	 */
	private static void presentCurves(DescriptorKey<?> key, PatternSetDescription description,
			DescriptionPanel panel) {
		List<DescriptorKey<?>> keys = new ArrayList<>();
		for (DescriptorKey<?> other : description.getKeys()) {
			if (description.get(other) instanceof CumulativeCurve && DescriptionPanel.isShown(other)) {
				keys.add(other);
			}
		}
		if (keys.isEmpty() || !keys.get(0).equals(key)) {
			return;
		}
		JComboBox<String> choice = new JComboBox<>();
		for (DescriptorKey<?> curve : keys) {
			choice.addItem(CHOICES.getOrDefault(curve, title(curve)));
		}
		JPanel view = new JPanel(new BorderLayout());
		choice.addActionListener(event -> {
			if (choice.getSelectedIndex() < 0) {
				return;
			}
			DescriptorKey<?> chosen = keys.get(choice.getSelectedIndex());
			PREFERENCES.put(CHOSEN_CURVE, chosen.getId());
			choice.setToolTipText(help(chosen) == null ? null
					: "<html><div style='width:260px'>" + help(chosen) + "</div></html>");
			view.removeAll();
			view.add(chart((CumulativeCurve) description.get(chosen)));
			view.revalidate();
			view.repaint();
		});
		int remembered = 0;
		for (int i = 0; i < keys.size(); i++) {
			if (keys.get(i).getId().equals(PREFERENCES.get(CHOSEN_CURVE, null))) {
				remembered = i;
			}
		}
		choice.setSelectedIndex(-1);
		choice.setSelectedIndex(remembered);
		JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
		bar.add(new JLabel("Order of the patterns:"));
		bar.add(choice);
		JPanel section = new JPanel(new BorderLayout(0, 6));
		section.add(bar, BorderLayout.NORTH);
		section.add(view, BorderLayout.CENTER);
		panel.addSection("coverage-curve", CURVE_TITLE, CURVE_HELP, section);
	}

	/** The value over the number of patterns. */
	private static LineChart chart(CumulativeCurve curve) {
		double[] values = new double[curve.size()];
		for (int i = 1; i <= curve.size(); i++) {
			values[i - 1] = curve.getValue(i);
		}
		return new LineChart(values, "patterns");
	}

	/**
	 * The collective language: words shared by most patterns first, then shorter words first. If the support of the
	 * words in a log is known, it is shown as well.
	 */
	private static void presentLanguage(Distribution<List<String>> result, PatternSetDescription description,
			DescriptionPanel panel) {
		Distribution<List<String>> wordSupport = DescriptionPanel.isShown(WordSupportDescriptor.KEY)
				? description.get(WordSupportDescriptor.KEY)
				: null;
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
		panel.addSection(LanguageDescriptor.KEY, view);
	}

	@SuppressWarnings("unchecked") // safe by chart: a style is stored only under a key of the same category type
	private static <K> Map<String, Integer> bars(DescriptorKey<?> key, Distribution<K> distribution) {
		ChartStyle<K> style = (ChartStyle<K>) CHART_STYLES.get(key);
		return (style == null ? new ChartStyle<K>() : style).bars(distribution);
	}
}
