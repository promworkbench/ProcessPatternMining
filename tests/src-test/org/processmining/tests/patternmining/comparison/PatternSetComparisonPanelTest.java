package org.processmining.tests.patternmining.comparison;

import static org.junit.Assert.assertEquals;
import static org.processmining.tests.patternmining.Fixtures.on;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

import org.junit.Test;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparator;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparisons;
import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarityType;
import org.processmining.patternmining.algorithms.comparison.similarity.set.Jaccard;
import org.processmining.patternmining.visualization.PatternSetComparisonPanel;
import org.processmining.patternmining.visualization.descriptors.DescriptionPanel;

/** Builds the view in memory, never on the screen, and changes its choices as the user would. */
public class PatternSetComparisonPanelTest {

	private final PatternSetComparisons comparisons = PatternSetComparator.compare(on("a b", "b c", "x y"),
			on("b c", "d e"), Arrays.asList(PatternSimilarityType.values()), new Jaccard());

	@Test
	public void showsTheChosenDirections() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			PatternSetComparisonPanel panel = new PatternSetComparisonPanel(comparisons);
			JTabbedPane tabs = find(panel, JTabbedPane.class).get(0);
			assertEquals(4, tabs.getTabCount());
			// the profile of each set on its own, side by side
			assertEquals("Profiles", tabs.getTitleAt(1));
			assertEquals(2, find(tabs.getComponentAt(1), DescriptionPanel.class).size());
			// A to B: the 3 patterns of A; the preference table has one column for the direction
			assertEquals(3, matching(panel).getRowCount());
			assertEquals(5, preference(panel).getColumnCount());
			direction(panel).setSelectedIndex(1);
			assertEquals(2, matching(panel).getRowCount());
			assertEquals(5, preference(panel).getColumnCount());
			direction(panel).setSelectedIndex(2);
			assertEquals(5, matching(panel).getRowCount());
			assertEquals(6, preference(panel).getColumnCount());
		});
	}

	@Test
	public void keepsTheChoicesWhenTheComparisonsChange() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			PatternSetComparisonPanel panel = new PatternSetComparisonPanel(comparisons);
			JComboBox<?> similarity = find(panel, JComboBox.class).get(0);
			similarity.setSelectedItem(PatternSimilarityType.LANGUAGE);
			find(panel, JSpinner.class).get(0).setValue(0.5);
			find(panel, JTabbedPane.class).get(0).setSelectedIndex(3);
			panel.setComparisons(comparisons.reversed());
			assertEquals(PatternSimilarityType.LANGUAGE, similarity.getSelectedItem());
			assertEquals(3, find(panel, JTabbedPane.class).get(0).getSelectedIndex());
			assertEquals(2, matching(panel).getRowCount());
		});
	}

	private static JComboBox<?> direction(Container panel) {
		return find(panel, JComboBox.class).get(1);
	}

	/** The table of the matching tab, which is built even if another tab is shown. */
	private static JTable matching(Container panel) {
		return find(find(panel, JTabbedPane.class).get(0).getComponentAt(2), JTable.class).get(0);
	}

	private static JTable preference(Container panel) {
		return find(find(panel, JTabbedPane.class).get(0).getComponentAt(3), JTable.class).get(0);
	}

	private static <C> List<C> find(Component root, Class<C> type) {
		List<C> found = new ArrayList<>();
		if (type.isInstance(root)) {
			found.add(type.cast(root));
		}
		if (root instanceof Container) {
			for (Component child : ((Container) root).getComponents()) {
				found.addAll(find(child, type));
			}
		}
		return found;
	}
}
