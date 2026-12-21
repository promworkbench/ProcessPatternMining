package org.processmining.tests.patternmining.description;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

import org.junit.Test;
import org.processmining.patternmining.visualization.descriptors.DescriptionPanel;

/** Builds the panel in memory, never on the screen. */
public class DescriptionPanelTest {

	@Test
	public void largeContentScrollsWithinItsCard() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			JPanel small = new JPanel();
			small.add(new JLabel("small"));
			JPanel large = new JPanel();
			large.setPreferredSize(new java.awt.Dimension(2000, 3000));
			DescriptionPanel panel = new DescriptionPanel("test.scroll", cards -> {
				cards.addSection("test.scroll.small", "Small", null, small);
				cards.addSection("test.scroll.large", "Large", null, large);
			});
			List<JScrollPane> panes = scrollPanes(panel);
			// the scroll pane of the board, then one per card
			assertEquals(3, panes.size());
			JScrollPane smallPane = pane(panes, small);
			JScrollPane largePane = pane(panes, large);
			assertEquals(small.getPreferredSize(), smallPane.getPreferredSize());
			assertTrue(largePane.getPreferredSize().width < 1000);
			assertTrue(largePane.getPreferredSize().height < 1000);
		});
	}

	private static JScrollPane pane(List<JScrollPane> panes, Component content) {
		for (JScrollPane pane : panes) {
			if (pane.getViewport().getView() == content) {
				return pane;
			}
		}
		throw new AssertionError("no scroll pane holds the content");
	}

	private static List<JScrollPane> scrollPanes(Component root) {
		List<JScrollPane> found = new ArrayList<>();
		if (root instanceof JScrollPane) {
			found.add((JScrollPane) root);
		}
		if (root instanceof Container) {
			for (Component child : ((Container) root).getComponents()) {
				found.addAll(scrollPanes(child));
			}
		}
		return found;
	}
}
