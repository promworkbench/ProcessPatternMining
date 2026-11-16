package org.processmining.patternmining.visualization.descriptors;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.PatternSetDescription;
import org.processmining.patternmining.visualization.BarChart;

/**
 * Shows a {@link PatternSetDescription}: single numbers as tiles in a row at the top, distributions as bar charts
 * below. What goes where is decided by the {@link DescriptorPresenters}.
 */
public class DescriptionPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	private final JPanel tiles = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
	private final JPanel charts = new JPanel();

	public DescriptionPanel(PatternSetDescription description) {
		super(new BorderLayout());
		charts.setLayout(new BoxLayout(charts, BoxLayout.Y_AXIS));
		for (DescriptorKey<?> key : description.getKeys()) {
			DescriptorPresenters.present(key, description, this);
		}

		JPanel content = new JPanel();
		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
		content.add(left(tiles));
		content.add(left(charts));
		content.add(Box.createVerticalGlue());
		add(new JScrollPane(content), BorderLayout.CENTER);
	}

	public void addTile(String name, Number value) {
		JPanel tile = new JPanel(new BorderLayout());
		tile.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 32));
		JLabel number = new JLabel(format(value));
		number.setFont(number.getFont().deriveFont(Font.BOLD, 26f));
		tile.add(number, BorderLayout.CENTER);
		tile.add(new JLabel(name), BorderLayout.SOUTH);
		tiles.add(tile);
	}

	/**
	 * @param counts
	 *            count per category, in the order the bars should appear
	 */
	public void addChart(String title, Map<String, Integer> counts) {
		addSection(title, left(new BarChart(counts)));
	}

	/** Adds any component below the charts, under a title. */
	public void addSection(String title, JComponent component) {
		charts.add(Box.createVerticalStrut(16));
		JLabel label = new JLabel(title);
		label.setFont(label.getFont().deriveFont(Font.BOLD));
		charts.add(left(label));
		charts.add(Box.createVerticalStrut(4));
		component.setAlignmentX(LEFT_ALIGNMENT);
		charts.add(component);
	}

	private static JComponent left(JComponent component) {
		component.setAlignmentX(LEFT_ALIGNMENT);
		component.setMaximumSize(component.getPreferredSize());
		return component;
	}

	private static String format(Number value) {
		double d = value.doubleValue();
		return d == Math.rint(d) ? String.valueOf((long) d) : String.format("%.2f", d);
	}
}
