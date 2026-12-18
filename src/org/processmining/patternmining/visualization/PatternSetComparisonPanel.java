package org.processmining.patternmining.visualization;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import org.processmining.patternmining.algorithms.comparison.PatternSetComparison;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparisons;
import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatchingResult;
import org.processmining.patternmining.algorithms.comparison.overlap.Overlap;
import org.processmining.patternmining.algorithms.comparison.preference.Preference;
import org.processmining.patternmining.algorithms.comparison.redundancy.WithinSetSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarityType;
import org.processmining.patternmining.algorithms.comparison.similarity.SetSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.patternset.CollectiveSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.patternset.MatchedSimilarity;
import org.processmining.patternmining.algorithms.description.PatternOrdering;
import org.processmining.patternmining.algorithms.description.PatternSetDescriber;
import org.processmining.patternmining.algorithms.description.descriptors.set.LanguageDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.CoverageCurveDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.CoverageDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.PrecisionDescriptor;
import org.processmining.patternmining.core.occurrences.PatternOccurrenceMeasure;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.utils.SetRelationUtils;
import org.processmining.patternmining.visualization.descriptors.DescriptionPanel;
import org.processmining.patternmining.visualization.renderers.PatternRenderers;
import org.processmining.plugins.graphviz.dot.Dot;
import org.processmining.plugins.graphviz.visualisation.DotPanel;

/**
 * Shows two pattern sets compared on a log in four tabs: the measures on cards, the profile of each set next to that of
 * the other, the best match of each pattern, and which set each criterion prefers. Above the tabs, the user chooses the
 * pattern similarity, the threshold from which two patterns count as a match, and the direction of the measures that
 * have one; these change the view at once.
 */
public class PatternSetComparisonPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	public static final double DEFAULT_THRESHOLD = 0.8;
	private static final String A_TO_B = "A \u2192 B";
	private static final String B_TO_A = "B \u2192 A";
	private static final String BOTH = "Both directions";
	/** The highest k of the coverage by at least k patterns. */
	private static final int MAX_K = 3;
	/** Prefix of the ids of the cards, which keep their place and visibility apart from those of other panels. */
	private static final String ID = "comparison.";

	private final JComboBox<PatternSimilarityType> similarity = new JComboBox<>();
	private final SpinnerNumberModel threshold = new SpinnerNumberModel(DEFAULT_THRESHOLD, 0.0, 1.0, 0.05);
	private final JComboBox<String> direction = new JComboBox<>(new String[] { A_TO_B, B_TO_A, BOTH });
	private final JLabel names = new JLabel();
	private final JTabbedPane tabs = new JTabbedPane();

	private PatternSetComparisons comparisons;
	/** While the choices are filled in, they do not refresh the view. */
	private boolean updating;
	/** What does not depend on the choices above the tabs, computed once per comparison. */
	private final Map<PatternSetOccurrenceSummary, Set<List<String>>> languages = new IdentityHashMap<>();
	private final Map<PatternSetOccurrenceSummary, Set<List<String>>> observedLanguages = new IdentityHashMap<>();
	private final Map<PatternSimilarityType, Double> collective = new EnumMap<>(PatternSimilarityType.class);
	/** By similarity: the similarity of every pair of patterns within A, then within B, computed on first use. */
	private final Map<PatternSimilarityType, double[][][]> withinSets = new EnumMap<>(PatternSimilarityType.class);
	/** The rows of the preference table that only depend on the sets. */
	private final List<Object[]> fixedPreferences = new ArrayList<>();
	/** The profiles of A and B side by side; they do not depend on the choices above the tabs. */
	private JComponent profiles;

	public PatternSetComparisonPanel(PatternSetComparisons comparisons) {
		super(new BorderLayout());
		similarity.setRenderer(PatternSetComparisonPanel.<PatternSimilarityType>labels(PatternSetComparisonPanel::label));
		JSpinner thresholdField = new JSpinner(threshold);
		((JSpinner.DefaultEditor) thresholdField.getEditor()).getTextField().setColumns(4);
		thresholdField.setToolTipText("Two patterns count as a match if they are at least this alike");
		direction.setToolTipText("The direction of the measures that have one: A \u2192 B tells how much of A is in B");
		similarity.addActionListener(event -> refresh());
		threshold.addChangeListener(event -> refresh());
		direction.addActionListener(event -> refresh());
		JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		bar.add(new JLabel("Patterns are compared by"));
		bar.add(similarity);
		bar.add(new JLabel("Match threshold"));
		bar.add(thresholdField);
		bar.add(direction);
		bar.add(names);
		add(bar, BorderLayout.NORTH);
		add(tabs, BorderLayout.CENTER);
		setComparisons(comparisons);
	}

	/** Shows other comparisons of two sets, such as the same sets with other settings; the choices above stay. */
	public void setComparisons(PatternSetComparisons comparisons) {
		this.comparisons = comparisons;
		languages.clear();
		observedLanguages.clear();
		collective.clear();
		withinSets.clear();
		for (PatternSetOccurrenceSummary set : Arrays.asList(comparisons.getA(), comparisons.getB())) {
			languages.put(set, new LanguageDescriptor().describe(set.getPatternSet()).getCounts().keySet());
			observedLanguages.put(set, set.getObservedLanguage());
		}
		fixedPreferences.clear();
		fixedPreferences.addAll(fixedPreferences(comparisons.getA(), comparisons.getB()));
		profiles = profiles();
		names.setText("A: " + comparisons.getA().getPatternSet().getName() + "    B: "
				+ comparisons.getB().getPatternSet().getName());
		Object chosen = similarity.getSelectedItem();
		updating = true;
		similarity.removeAllItems();
		for (PatternSimilarityType type : comparisons.getTypes()) {
			similarity.addItem(type);
		}
		if (chosen != null) {
			similarity.setSelectedItem(chosen);
		}
		updating = false;
		refresh();
	}

	private void refresh() {
		if (updating || similarity.getSelectedItem() == null) {
			return;
		}
		int selected = Math.max(0, tabs.getSelectedIndex());
		tabs.removeAll();
		tabs.addTab("Overview", new DescriptionPanel("comparison", this::overview));
		tabs.addTab("Profiles", profiles);
		tabs.addTab("Matching", matching());
		tabs.addTab("Preference", preference());
		tabs.setSelectedIndex(selected);
	}

	private PatternSimilarityType type() {
		return (PatternSimilarityType) similarity.getSelectedItem();
	}

	private double threshold() {
		return threshold.getNumber().doubleValue();
	}

	/** The comparison with the chosen similarity in each chosen direction. */
	private List<PatternSetComparison> directions() {
		PatternSetComparison comparison = comparisons.get(type());
		Object chosen = direction.getSelectedItem();
		return chosen.equals(A_TO_B) ? Collections.singletonList(comparison)
				: chosen.equals(B_TO_A) ? Collections.singletonList(comparison.reversed())
						: Arrays.asList(comparison, comparison.reversed());
	}

	private String letter(PatternSetOccurrenceSummary set) {
		return set == comparisons.getA() ? "A" : "B";
	}

	private void overview(DescriptionPanel panel) {
		PatternSetComparison comparison = comparisons.get(type());
		SetSimilarity sets = comparisons.getSetSimilarity();
		String measure = sets.getClass().getSimpleName();
		PatternSetOccurrenceSummary a = comparisons.getA();
		PatternSetOccurrenceSummary b = comparisons.getB();
		panel.addTile(ID + "set-similarity", "Set similarity",
				"The best-match similarity of A in B and of B in A, averaged: 1 if every pattern has an equal one in"
						+ " the other set.",
				MatchedSimilarity.average(comparison.getBest(), comparison.getBestBack()));
		if (type() != PatternSimilarityType.LANGUAGE) {
			panel.addTile(ID + "collective-similarity", "Collective similarity",
					"The similarity of the two sets as if each were one pattern, with the activities and the language"
							+ " of all its patterns together.",
					collective.computeIfAbsent(type(), type -> new CollectiveSimilarity(type.create(sets))
							.similarity(a.getPatternSet(), b.getPatternSet())));
		}
		panel.addTile(ID + "mutual-matches", "Mutual matches",
				"The number of pairs of patterns that are each other's best match and at least as alike as the"
						+ " threshold.",
				comparison.getMutual().atLeast(threshold()).getMatchedCount());
		panel.addTile(ID + "language-similarity", "Language similarity",
				measure + " of the collective languages: the words that at least one pattern of the set allows.",
				sets.similarity(languages.get(a), languages.get(b)));
		panel.addTile(ID + "observed-language-similarity", "Observed language similarity",
				measure + " of the words of the collective languages that occur in the log.",
				sets.similarity(observedLanguages.get(a), observedLanguages.get(b)));
		panel.addTile(ID + "shared-coverage", "Shared coverage",
				"The events of the log covered by both sets divided by the events covered by either.",
				Overlap.jaccard(comparison));
		panel.addTile(ID + "shared-coverage-lift", "Shared coverage compared with chance",
				"The events covered by both sets, divided by what two sets with these coverages would share by chance:"
						+ " 1 as many as by chance, above 1 more, below 1 fewer. NaN if a set covers no event.",
				Overlap.lift(comparison));
		double[][][] within = withinSets.computeIfAbsent(type(), type -> new double[][][] {
				type.create(sets).pairwise(a.getPatternSet().getPatterns()),
				type.create(sets).pairwise(b.getPatternSet().getPatterns()) });
		for (int s = 0; s < 2; s++) {
			String x = s == 0 ? "A" : "B";
			panel.addTile(ID + "redundancy." + x, "Redundancy of " + x,
					"The fraction of the patterns of " + x + " whose best match among the other patterns of " + x
							+ " is at least as alike as the threshold. 0 if " + x + " has fewer than two patterns.",
					WithinSetSimilarity.redundancy(within[s], threshold()));
			panel.addTile(ID + "best-match-within." + x, "Best-match similarity within " + x,
					"Each pattern of " + x + " with the similarity of its best match among the other patterns of " + x
							+ ", averaged: 1 if every pattern has an equal one in " + x + ", 0 if " + x
							+ " has fewer than two patterns.",
					WithinSetSimilarity.mean(within[s]));
		}
		for (PatternSetComparison directed : directions()) {
			String x = letter(directed.getA());
			String y = letter(directed.getB());
			String id = "." + x + y;
			panel.addTile(ID + "best-match" + id, "Best-match similarity of " + x + " in " + y,
					"Each pattern of " + x + " with the similarity of its best match in " + y + ", averaged over the"
							+ " patterns of " + x + ": 1 if every pattern of " + x + " has an equal one in " + y + ".",
					MatchedSimilarity.mean(directed.getBest()));
			panel.addTile(ID + "matched" + id, "Patterns of " + x + " matched in " + y,
					"The fraction of the patterns of " + x + " whose best match in " + y + " is at least as alike as"
							+ " the threshold.",
					directed.getBest().atLeast(threshold()).getMatchedFraction());
			panel.addTile(ID + "language-inclusion" + id, "Language of " + x + " in " + y,
					"The fraction of the words of the collective language of " + x + " that " + y + " also allows.",
					SetRelationUtils.inclusion(languages.get(directed.getA()), languages.get(directed.getB())));
			panel.addTile(ID + "observed-language-inclusion" + id, "Observed language of " + x + " in " + y,
					"Of the words of " + x + " that occur in the log, the fraction that are also words of " + y
							+ " that occur in the log.",
					SetRelationUtils.inclusion(observedLanguages.get(directed.getA()),
							observedLanguages.get(directed.getB())));
			panel.addTile(ID + "coverage-inclusion" + id, "Coverage of " + x + " shared by " + y,
					"The fraction of the events covered by " + x + " that " + y + " also covers.",
					Overlap.inclusion(directed));
			panel.addTile(ID + "gain" + id, "Coverage " + x + " adds to " + y,
					"The fraction of all events of the log that " + x + " covers and " + y + " does not.",
					Overlap.gain(directed));
		}
	}

	/** The overview of each set on its own, as the view of a single set shows it, A on the left and B on the right. */
	private JComponent profiles() {
		JComponent[] sides = new JComponent[2];
		for (int s = 0; s < 2; s++) {
			PatternSetOccurrenceSummary set = s == 0 ? comparisons.getA() : comparisons.getB();
			JLabel title = new JLabel(letter(set) + ": " + set.getPatternSet().getName());
			title.setFont(title.getFont().deriveFont(Font.BOLD));
			sides[s] = titled(title, new DescriptionPanel(PatternSetDescriber.describe(set)));
		}
		JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sides[0], sides[1]);
		split.setResizeWeight(0.5);
		return split;
	}

	/** A table of each pattern with its best match, next to drawings of the selected pattern and its match. */
	private JComponent matching() {
		List<Pattern[]> pairs = new ArrayList<>();
		// per row: above the drawing of the pattern and of its match, which set each comes from
		List<String[]> titles = new ArrayList<>();
		DefaultTableModel model = table("Set", "Pattern", "Best match", "Similarity", "Mutual");
		for (PatternSetComparison directed : directions()) {
			List<Pattern> rows = directed.getA().getPatternSet().getPatterns();
			List<Pattern> columns = directed.getB().getPatternSet().getPatterns();
			SimilarityBasedMatchingResult best = directed.getBest();
			int[] matches = best.getColumns();
			int[] mutual = directed.getMutual().getColumns();
			for (int i = 0; i < rows.size(); i++) {
				Pattern match = matches[i] < 0 ? null : columns.get(matches[i]);
				pairs.add(new Pattern[] { rows.get(i), match });
				titles.add(new String[] { "Pattern of " + from(directed.getA()) + ": " + rows.get(i).getName(),
						match == null ? "No match in " + from(directed.getB())
								: "Best match in " + from(directed.getB()) + ": " + match.getName() });
				model.addRow(new Object[] { letter(directed.getA()), rows.get(i).getName(),
						match == null ? null : match.getName(), match == null ? null : best.getSimilarity(i),
						mutual[i] >= 0 });
			}
		}
		JTable table = sortable(model);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		DotPanel pattern = new DotPanel(new Dot());
		DotPanel match = new DotPanel(new Dot());
		JLabel patternName = new JLabel(" ");
		JLabel matchName = new JLabel(" ");
		table.getSelectionModel().addListSelectionListener(event -> {
			int row = table.getSelectedRow();
			if (!event.getValueIsAdjusting() && row >= 0) {
				int chosen = table.convertRowIndexToModel(row);
				Pattern[] pair = pairs.get(chosen);
				patternName.setText(titles.get(chosen)[0]);
				pattern.changeDot(PatternRenderers.render(pair[0]), true);
				matchName.setText(titles.get(chosen)[1]);
				match.changeDot(pair[1] == null ? new Dot() : PatternRenderers.render(pair[1]), true);
			}
		});
		JPanel drawings = new JPanel(new GridLayout(1, 2, 6, 0));
		drawings.add(titled(patternName, pattern));
		drawings.add(titled(matchName, match));
		JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(table), drawings);
		split.setResizeWeight(0.4);
		if (!pairs.isEmpty()) {
			table.setRowSelectionInterval(0, 0);
		}
		return split;
	}

	/** The set with its letter and its name, such as "set A (Frequent patterns)". */
	private String from(PatternSetOccurrenceSummary set) {
		return "set " + letter(set) + " (" + set.getPatternSet().getName() + ")";
	}

	private static JPanel titled(JLabel title, Component content) {
		title.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
		JPanel panel = new JPanel(new BorderLayout());
		panel.add(title, BorderLayout.NORTH);
		panel.add(content, BorderLayout.CENTER);
		return panel;
	}

	/** Which set each criterion prefers, in the chosen directions, under an explanation of the measures. */
	private JComponent preference() {
		Object chosen = direction.getSelectedItem();
		boolean forward = !chosen.equals(B_TO_A);
		boolean backward = !chosen.equals(A_TO_B);
		List<String> columns = new ArrayList<>(Arrays.asList("Measure", "Criterion", "A", "B"));
		if (forward) {
			columns.add("A over B");
		}
		if (backward) {
			columns.add("B over A");
		}
		DefaultTableModel model = table(columns.toArray(new String[0]));
		List<Object[]> rows = new ArrayList<>(fixedPreferences);
		PatternSetComparison comparison = comparisons.get(type());
		int[] mutualA = comparison.getMutual().atLeast(threshold()).getColumns();
		int[] mutualB = comparison.reversed().getMutual().atLeast(threshold()).getColumns();
		for (PatternOccurrenceMeasure criterion : PatternOccurrenceMeasure.values()) {
			double[] a = comparisons.getA().values(criterion.getValue());
			double[] b = comparisons.getB().values(criterion.getValue());
			rows.add(new Object[] { "Dominance", label(criterion), null, null,
					number(Preference.dominance(a, b, mutualA)), number(Preference.dominance(b, a, mutualB)) });
		}
		for (Object[] row : rows) {
			List<Object> shown = new ArrayList<>(Arrays.asList(row).subList(0, 4));
			if (forward) {
				shown.add(row[4]);
			}
			if (backward) {
				shown.add(row[5]);
			}
			model.addRow(shown.toArray());
		}
		JLabel help = new JLabel("<html>For each criterion, higher values are better. <b>Set</b>: the value of each"
				+ " set; the preferred set gets 1, a tie 0.5. <b>Superiority</b>: the mean value of the patterns of each"
				+ " set, and the chance that a pattern of one set beats a pattern of the other. <b>Dominance</b>: the"
				+ " share of the mutual matches, at least as alike as the threshold, in which the pattern of one set"
				+ " beats its match; empty if there are none.</html>");
		help.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
		JPanel panel = new JPanel(new BorderLayout());
		panel.add(help, BorderLayout.NORTH);
		panel.add(new JScrollPane(sortable(model)), BorderLayout.CENTER);
		return panel;
	}

	/**
	 * The preferences that depend only on the sets: the criteria on the sets and the superiority on the patterns. Each
	 * row is the measure, the criterion, the values of A and B, and the preference for A over B and for B over A.
	 */
	private static List<Object[]> fixedPreferences(PatternSetOccurrenceSummary a, PatternSetOccurrenceSummary b) {
		List<Object[]> rows = new ArrayList<>();
		for (int k = 1; k <= MAX_K; k++) {
			rows.add(prefer(k == 1 ? "Coverage" : "Coverage by at least " + k + " patterns",
					new CoverageDescriptor(k).describe(a).getValue(), new CoverageDescriptor(k).describe(b).getValue()));
		}
		PrecisionDescriptor precision = new PrecisionDescriptor();
		rows.add(prefer("Language seen in the log", precision.describe(a).getValue(),
				precision.describe(b).getValue()));
		int size = Math.min(a.getPatternSet().size(), b.getPatternSet().size());
		if (size > 0) {
			CoverageCurveDescriptor curve = new CoverageCurveDescriptor(PatternOrdering.byAddedCoverageGreedy());
			rows.add(prefer("Coverage of the best " + size + " patterns", curve.describe(a).getValue(size),
					curve.describe(b).getValue(size)));
		}
		for (PatternOccurrenceMeasure criterion : PatternOccurrenceMeasure.values()) {
			double[] valuesA = a.values(criterion.getValue());
			double[] valuesB = b.values(criterion.getValue());
			rows.add(new Object[] { "Superiority", label(criterion), number(mean(valuesA)), number(mean(valuesB)),
					Preference.superiority(valuesA, valuesB), Preference.superiority(valuesB, valuesA) });
		}
		return rows;
	}

	private static Object[] prefer(String criterion, double a, double b) {
		double aOverB = a > b ? 1 : a == b ? 0.5 : 0;
		return new Object[] { "Set", criterion, a, b, aOverB, 1 - aOverB };
	}

	private static double mean(double[] values) {
		return Arrays.stream(values).average().orElse(Double.NaN);
	}

	/** The value, or {@code null}, shown as an empty cell, if it is not a number. */
	private static Double number(double value) {
		return Double.isNaN(value) ? null : value;
	}

	/** A table model that cannot be edited and whose columns after the second hold numbers, except a last flag. */
	private static DefaultTableModel table(String... columns) {
		return new DefaultTableModel(columns, 0) {

			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}

			@Override
			public Class<?> getColumnClass(int column) {
				return columns[column].equals("Mutual") ? Boolean.class
						: column >= 2 && !columns[column].equals("Best match") ? Double.class : String.class;
			}
		};
	}

	private static JTable sortable(DefaultTableModel model) {
		JTable table = new JTable(model);
		table.setAutoCreateRowSorter(true);
		return table;
	}

	public static String label(PatternSimilarityType type) {
		switch (type) {
			case ACTIVITY :
				return "Activities";
			case EVENTUALLY_FOLLOWS :
				return "Eventually-follows relation";
			default :
				return "Language";
		}
	}

	private static String label(PatternOccurrenceMeasure criterion) {
		switch (criterion) {
			case COVERAGE:
				return "Coverage";
			case SUPPORT:
				return "Support";
			case LANGUAGE_FIT:
				return "Language seen in the log";
			case CONFIDENCE:
				return "Confidence";
			default:
				return criterion.name();
		}
	}

	/** Shows the items of a list by their label. */
	@SuppressWarnings("unchecked") // the list only holds items of the type
	public static <T> DefaultListCellRenderer labels(Function<T, String> label) {
		return new DefaultListCellRenderer() {

			private static final long serialVersionUID = 1L;

			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected,
					boolean focused) {
				return super.getListCellRendererComponent(list, value == null ? null : label.apply((T) value), index,
						selected, focused);
			}
		};
	}
}
