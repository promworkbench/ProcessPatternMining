package org.processmining.patternmining.plugins;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingWorker;

import org.deckfour.xes.classification.XEventClassifier;
import org.deckfour.xes.model.XLog;
import org.processmining.contexts.uitopia.annotations.Visualizer;
import org.processmining.framework.connections.ConnectionCannotBeObtained;
import org.processmining.framework.plugin.PluginContext;
import org.processmining.framework.plugin.annotations.Plugin;
import org.processmining.framework.plugin.annotations.PluginVariant;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparator;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparisons;
import org.processmining.patternmining.algorithms.comparison.similarity.SetSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.set.Dice;
import org.processmining.patternmining.algorithms.comparison.similarity.set.Jaccard;
import org.processmining.patternmining.algorithms.occurrences.GappedOccurrenceFinder;
import org.processmining.patternmining.algorithms.occurrences.OccurrenceFinder;
import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.patterns.PatternSet;
import org.processmining.patternmining.visualization.PatternSetComparisonPanel;

public class PatternSetComparisonVisualizer {

	/**
	 * If the event log is still known, the classifier, the maximum span and the set similarity can be changed above
	 * the view; the sets are then compared again for the view. The object in the workspace keeps its settings.
	 */
	@Plugin(name = "Visualize Pattern Set Comparison", returnLabels = { "Pattern Set Comparison View" }, returnTypes = {
			JComponent.class }, parameterLabels = { "Pattern Set Comparison" }, userAccessible = true)
	@Visualizer
	@PluginVariant(requiredParameterLabels = { 0 })
	public JComponent visualize(PluginContext context, PatternSetComparisons comparisons) {
		PatternSetComparisonPanel panel = new PatternSetComparisonPanel(comparisons);
		XLog log = null;
		try {
			log = context.getConnectionManager()
					.getFirstConnection(PatternSetComparisonOnLogConnection.class, context, comparisons)
					.getObjectWithRole(PatternSetComparisonOnLogConnection.LOG);
		} catch (ConnectionCannotBeObtained e) {
			// without the log the settings cannot be changed
		}
		if (log == null) {
			return panel;
		}
		JPanel view = new JPanel(new BorderLayout());
		view.add(settings(comparisons, log, panel), BorderLayout.NORTH);
		view.add(panel);
		return view;
	}

	private static JPanel settings(PatternSetComparisons comparisons, XLog log, PatternSetComparisonPanel panel) {
		PatternSet a = comparisons.getA().getPatternSet();
		PatternSet b = comparisons.getB().getPatternSet();
		JComboBox<XEventClassifier> classifier = new JComboBox<>(
				ClassifiersUtil.of(log).toArray(new XEventClassifier[0]));
		SpinnerNumberModel maxSpan = new SpinnerNumberModel(GappedOccurrenceFinder.DEFAULT_MAX_SPAN, 1,
				Integer.MAX_VALUE, 1);
		JSpinner maxSpanField = new JSpinner(maxSpan);
		((JSpinner.DefaultEditor) maxSpanField.getEditor()).getTextField().setColumns(4);
		JComboBox<SetSimilarity> sets = new JComboBox<>(new SetSimilarity[] { new Jaccard(), new Dice() });
		sets.setRenderer(PatternSetComparisonPanel.<SetSimilarity>labels(set -> set.getClass().getSimpleName()));
		for (int i = 0; i < sets.getItemCount(); i++) {
			if (sets.getItemAt(i).getClass() == comparisons.getSetSimilarity().getClass()) {
				sets.setSelectedIndex(i);
			}
		}
		sets.setToolTipText("Compares the activities or the relations of two patterns, and the languages of the sets");
		JButton recompute = new JButton("Recompute");
		JComponent[] controls = { classifier, maxSpanField, sets, recompute };
		// the settings of the comparisons that are shown; the button is enabled only while the chosen ones differ
		Object[] shown = { classifier.getSelectedItem(), maxSpan.getNumber(), sets.getSelectedItem().getClass() };
		Runnable update = () -> recompute.setEnabled(!shown[0].equals(classifier.getSelectedItem())
				|| !shown[1].equals(maxSpan.getNumber()) || shown[2] != sets.getSelectedItem().getClass());
		update.run();
		classifier.addActionListener(event -> update.run());
		maxSpan.addChangeListener(event -> update.run());
		sets.addActionListener(event -> update.run());
		recompute.addActionListener(event -> {
			XEventClassifier chosenClassifier = (XEventClassifier) classifier.getSelectedItem();
			Number chosenMaxSpan = maxSpan.getNumber();
			SetSimilarity chosenSets = (SetSimilarity) sets.getSelectedItem();
			for (JComponent control : controls) {
				control.setEnabled(false);
			}
			new SwingWorker<PatternSetComparisons, Void>() {
				@Override
				protected PatternSetComparisons doInBackground() {
					OccurrenceFinder finder = OccurrenceFinder.gapped(chosenMaxSpan.intValue());
					return PatternSetComparator.compare(a, b, ActivityLog.of(log, chosenClassifier), finder,
							comparisons.getTypes(), chosenSets);
				}

				@Override
				protected void done() {
					classifier.setEnabled(true);
					maxSpanField.setEnabled(true);
					sets.setEnabled(true);
					try {
						panel.setComparisons(get());
						shown[0] = chosenClassifier;
						shown[1] = chosenMaxSpan;
						shown[2] = chosenSets.getClass();
					} catch (Exception e) {
						throw new IllegalStateException(e);
					} finally {
						update.run();
					}
				}
			}.execute();
		});
		JPanel settings = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		settings.add(new JLabel("Activities are given by"));
		settings.add(classifier);
		settings.add(new JLabel("Maximum span of an occurrence (events)"));
		settings.add(maxSpanField);
		settings.add(new JLabel("Set similarity"));
		settings.add(sets);
		settings.add(recompute);
		return settings;
	}
}
