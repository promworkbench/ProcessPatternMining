package org.processmining.patternmining.plugins;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingWorker;

import org.deckfour.xes.classification.XEventClassifier;
import org.deckfour.xes.model.XLog;
import org.processmining.contexts.uitopia.annotations.Visualizer;
import org.processmining.framework.connections.ConnectionCannotBeObtained;
import org.processmining.framework.plugin.PluginContext;
import org.processmining.framework.plugin.annotations.Plugin;
import org.processmining.framework.plugin.annotations.PluginVariant;
import org.processmining.patternmining.algorithms.description.PatternSetDescriber;
import org.processmining.patternmining.algorithms.occurrences.GappedOccurrenceFinder;
import org.processmining.patternmining.algorithms.occurrences.OccurrenceFinder;
import org.processmining.patternmining.core.descriptors.PatternSetDescription;
import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;
import org.processmining.patternmining.core.patterns.PatternSet;
import org.processmining.patternmining.visualization.PatternBrowserPanel;
import org.processmining.patternmining.visualization.descriptors.DescriptionPanel;

public class PatternSetVisualizer {

	@Plugin(name = "Visualize Pattern Set", returnLabels = { "Pattern Set View" }, returnTypes = {
			JComponent.class }, parameterLabels = { "Pattern Set" }, userAccessible = true)
	@Visualizer
	@PluginVariant(requiredParameterLabels = { 0 })
	public JComponent visualize(PluginContext context, PatternSet set) {
		JTabbedPane tabs = new JTabbedPane();
		tabs.addTab("Overview", new DescriptionPanel(PatternSetDescriber.describe(set)));
		tabs.addTab("Patterns", new PatternBrowserPanel(set));
		return tabs;
	}

	/**
	 * If the event log is still known, the classifier and the maximum span can be changed above the tabs; the
	 * occurrences are then found again for the view. The object in the workspace keeps the default settings.
	 */
	@Plugin(name = "Visualize Pattern Set on Log", returnLabels = { "Pattern Set on Log View" }, returnTypes = {
			JComponent.class }, parameterLabels = { "Pattern Set on Log" }, userAccessible = true)
	@Visualizer
	@PluginVariant(requiredParameterLabels = { 0 })
	public JComponent visualize(PluginContext context, PatternSetOccurrenceSummary occurrences) {
		JTabbedPane tabs = new JTabbedPane();
		show(occurrences, tabs);
		XLog log = null;
		try {
			log = context.getConnectionManager()
					.getFirstConnection(PatternSetOnLogConnection.class, context, occurrences)
					.getObjectWithRole(PatternSetOnLogConnection.LOG);
		} catch (ConnectionCannotBeObtained e) {
			// without the log the settings cannot be changed
		}
		if (log == null) {
			return tabs;
		}
		JPanel view = new JPanel(new BorderLayout());
		view.add(settings(occurrences.getPatternSet(), log, tabs), BorderLayout.NORTH);
		view.add(tabs);
		return view;
	}

	private static void show(PatternSetOccurrenceSummary occurrences, JTabbedPane tabs) {
		int selected = Math.max(0, tabs.getSelectedIndex());
		tabs.removeAll();
		PatternSetDescription description = PatternSetDescriber.describe(occurrences);
		tabs.addTab("Overview", new DescriptionPanel(description));
		tabs.addTab("Patterns", new PatternBrowserPanel(occurrences, description));
		tabs.setSelectedIndex(selected);
	}

	private static JPanel settings(PatternSet set, XLog log, JTabbedPane tabs) {
		JComboBox<XEventClassifier> classifier = new JComboBox<>(
				ClassifiersUtil.of(log).toArray(new XEventClassifier[0]));
		SpinnerNumberModel maxSpan = new SpinnerNumberModel(GappedOccurrenceFinder.DEFAULT_MAX_SPAN, 1,
				Integer.MAX_VALUE, 1);
		JSpinner maxSpanField = new JSpinner(maxSpan);
		((JSpinner.DefaultEditor) maxSpanField.getEditor()).getTextField().setColumns(4);
		JButton recompute = new JButton("Recompute");
		// the settings of the occurrences that are shown; the button is enabled only while the chosen ones differ
		Object[] shown = { classifier.getSelectedItem(), maxSpan.getNumber() };
		Runnable update = () -> recompute.setEnabled(
				!shown[0].equals(classifier.getSelectedItem()) || !shown[1].equals(maxSpan.getNumber()));
		update.run();
		classifier.addActionListener(event -> update.run());
		maxSpan.addChangeListener(event -> update.run());
		recompute.addActionListener(event -> {
			XEventClassifier chosenClassifier = (XEventClassifier) classifier.getSelectedItem();
			Number chosenMaxSpan = maxSpan.getNumber();
			for (JComponent control : new JComponent[] { classifier, maxSpanField, recompute }) {
				control.setEnabled(false);
			}
			new SwingWorker<PatternSetOccurrenceSummary, Void>() {
				@Override
				protected PatternSetOccurrenceSummary doInBackground() {
					OccurrenceFinder finder = OccurrenceFinder.gapped(chosenMaxSpan.intValue());
					return finder.find(set, ActivityLog.of(log, chosenClassifier));
				}

				@Override
				protected void done() {
					classifier.setEnabled(true);
					maxSpanField.setEnabled(true);
					try {
						show(get(), tabs);
						shown[0] = chosenClassifier;
						shown[1] = chosenMaxSpan;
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
		settings.add(recompute);
		return settings;
	}
}
