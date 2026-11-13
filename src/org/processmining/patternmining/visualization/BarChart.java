package org.processmining.patternmining.visualization;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JComponent;
import javax.swing.UIManager;

/** A horizontal bar chart of counts per category, one row per category in the given order. */
public class BarChart extends JComponent {

	private static final long serialVersionUID = 1L;
	private static final int ROW_HEIGHT = 20;
	private static final int MAX_LABEL_WIDTH = 220;
	private static final Color BAR_COLOR = new Color(70, 120, 180);

	private final List<Map.Entry<String, Integer>> bars;
	private final int max;

	public BarChart(Map<String, Integer> counts) {
		bars = new ArrayList<>(counts.entrySet());
		int largest = 1;
		for (Map.Entry<String, Integer> bar : bars) {
			largest = Math.max(largest, bar.getValue());
		}
		max = largest;
		setToolTipText("");
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(360, bars.size() * ROW_HEIGHT + 4);
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		FontMetrics metrics = g2.getFontMetrics();
		int labelWidth = 0;
		for (Map.Entry<String, Integer> bar : bars) {
			labelWidth = Math.max(labelWidth, metrics.stringWidth(bar.getKey()));
		}
		labelWidth = Math.min(labelWidth, MAX_LABEL_WIDTH);
		int valueWidth = metrics.stringWidth(String.valueOf(max)) + 8;
		int barSpace = Math.max(10, getWidth() - labelWidth - valueWidth - 16);
		Color text = UIManager.getColor("Label.foreground");
		for (int i = 0; i < bars.size(); i++) {
			int y = i * ROW_HEIGHT + 2;
			int baseline = y + (ROW_HEIGHT + metrics.getAscent() - metrics.getDescent()) / 2;
			String label = fit(bars.get(i).getKey(), metrics, labelWidth);
			g2.setColor(text);
			g2.drawString(label, labelWidth - metrics.stringWidth(label), baseline);
			int value = bars.get(i).getValue();
			int width = Math.max(1, barSpace * value / max);
			g2.setColor(BAR_COLOR);
			g2.fillRect(labelWidth + 8, y + 3, width, ROW_HEIGHT - 6);
			g2.setColor(text);
			g2.drawString(String.valueOf(value), labelWidth + 12 + width, baseline);
		}
	}

	/** Shows the full category name for labels that were cut off. */
	@Override
	public String getToolTipText(java.awt.event.MouseEvent event) {
		int row = (event.getY() - 2) / ROW_HEIGHT;
		if (row < 0 || row >= bars.size()) {
			return null;
		}
		return bars.get(row).getKey() + ": " + bars.get(row).getValue();
	}

	private static String fit(String label, FontMetrics metrics, int width) {
		if (metrics.stringWidth(label) <= width) {
			return label;
		}
		String cut = label;
		while (cut.length() > 1 && metrics.stringWidth(cut + "…") > width) {
			cut = cut.substring(0, cut.length() - 1);
		}
		return cut + "…";
	}
}
