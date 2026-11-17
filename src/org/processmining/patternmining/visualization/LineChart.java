package org.processmining.patternmining.visualization;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.UIManager;

/**
 * A line through the values at the positions 1 to n, with values from 0 to 1, such as the coverage of the first n
 * patterns. Hovering over a position shows its value.
 */
public class LineChart extends JComponent {

	private static final long serialVersionUID = 1L;
	private static final Color LINE_COLOR = new Color(70, 120, 180);
	private static final Color GRID_COLOR = new Color(225, 228, 232);
	/** Above this many positions, the points are not drawn, only the line. */
	private static final int MAX_POINTS = 60;
	private static final int LEFT = 34;
	private static final int RIGHT = 10;
	private static final int TOP = 8;
	private static final int BOTTOM = 22;

	private final double[] values;
	private final String unit;

	/**
	 * @param values
	 *            the value at each position, from 0 to 1
	 * @param unit
	 *            what a position counts, such as "patterns", shown on hover
	 */
	public LineChart(double[] values, String unit) {
		this.values = values.clone();
		this.unit = unit;
		setToolTipText("");
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(360, 200);
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		FontMetrics metrics = g2.getFontMetrics();
		Color text = UIManager.getColor("Label.foreground");
		for (double value : new double[] { 0, 0.25, 0.5, 0.75, 1 }) {
			int y = y(value);
			g2.setColor(GRID_COLOR);
			g2.drawLine(LEFT, y, getWidth() - RIGHT, y);
			g2.setColor(text);
			String label = value == 0 || value == 1 ? String.valueOf((int) value) : String.valueOf(value);
			g2.drawString(label, LEFT - 6 - metrics.stringWidth(label), y + metrics.getAscent() / 2 - 1);
		}
		if (values.length == 0) {
			g2.dispose();
			return;
		}
		int baseline = getHeight() - BOTTOM + metrics.getAscent() + 4;
		for (int position : ticks()) {
			String label = String.valueOf(position);
			g2.drawString(label, x(position) - metrics.stringWidth(label) / 2, baseline);
		}
		g2.setColor(LINE_COLOR);
		g2.setStroke(new BasicStroke(2f));
		Path2D line = new Path2D.Double();
		for (int i = 1; i <= values.length; i++) {
			if (i == 1) {
				line.moveTo(x(i), y(values[0]));
			} else {
				line.lineTo(x(i), y(values[i - 1]));
			}
		}
		g2.draw(line);
		if (values.length <= MAX_POINTS) {
			for (int i = 1; i <= values.length; i++) {
				g2.fillOval(x(i) - 3, y(values[i - 1]) - 3, 7, 7);
			}
		}
		g2.dispose();
	}

	/** The positions with a label on the horizontal axis: the first, the last and about four between. */
	private List<Integer> ticks() {
		List<Integer> ticks = new ArrayList<>();
		int step = Math.max(1, (int) Math.ceil(values.length / 5.0));
		for (int position = 1; position < values.length; position += step) {
			if (values.length - position >= step / 2.0 || position == 1) {
				ticks.add(position);
			}
		}
		ticks.add(values.length);
		return ticks;
	}

	private int x(int position) {
		int width = getWidth() - LEFT - RIGHT;
		return values.length == 1 ? LEFT + width / 2 : LEFT + (position - 1) * width / (values.length - 1);
	}

	private int y(double value) {
		return TOP + (int) Math.round((1 - value) * (getHeight() - TOP - BOTTOM));
	}

	/** The position nearest to the pointer. */
	@Override
	public String getToolTipText(MouseEvent event) {
		if (values.length == 0) {
			return null;
		}
		int nearest = 1;
		for (int i = 2; i <= values.length; i++) {
			if (Math.abs(x(i) - event.getX()) < Math.abs(x(nearest) - event.getX())) {
				nearest = i;
			}
		}
		return String.format("%d %s: %.3f", nearest, unit, values[nearest - 1]);
	}
}
