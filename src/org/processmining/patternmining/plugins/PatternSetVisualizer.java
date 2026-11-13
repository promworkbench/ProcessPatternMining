package org.processmining.patternmining.plugins;

import javax.swing.JComponent;
import javax.swing.JTabbedPane;

import org.processmining.contexts.uitopia.annotations.Visualizer;
import org.processmining.framework.plugin.PluginContext;
import org.processmining.framework.plugin.annotations.Plugin;
import org.processmining.framework.plugin.annotations.PluginVariant;
import org.processmining.patternmining.algorithms.description.PatternSetDescriber;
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
}
