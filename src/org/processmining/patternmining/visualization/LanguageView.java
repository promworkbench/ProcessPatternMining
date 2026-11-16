package org.processmining.patternmining.visualization;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/**
 * A list of words of a language, of which the user chooses how many to see. Words are shown in the given order;
 * further columns can show counts per word.
 */
public class LanguageView extends JPanel {

	private static final long serialVersionUID = 1L;

	private final SpinnerNumberModel shown = new SpinnerNumberModel(10, 1, Integer.MAX_VALUE, 1);
	private final JLabel total = new JLabel();
	private final DefaultTableModel rows;
	private final JTable table;
	private List<List<String>> words = Collections.emptyList();
	private List<List<Integer>> counts = Collections.emptyList();

	/**
	 * @param countHeaders
	 *            the header of each count column
	 */
	public LanguageView(String... countHeaders) {
		super(new BorderLayout());
		List<Object> header = new ArrayList<>();
		header.add("Word");
		header.addAll(Arrays.asList(countHeaders));
		rows = new DefaultTableModel(header.toArray(), 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		table = new JTable(rows);
		for (int column = 1; column <= countHeaders.length; column++) {
			table.getColumnModel().getColumn(column).setMaxWidth(90);
		}
		JSpinner spinner = new JSpinner(shown);
		((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setColumns(4);
		spinner.addChangeListener(e -> refresh());

		JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
		bar.add(new JLabel("Show"));
		bar.add(spinner);
		bar.add(total);
		JPanel list = new JPanel(new BorderLayout());
		list.add(table.getTableHeader(), BorderLayout.NORTH);
		list.add(table, BorderLayout.CENTER);
		add(bar, BorderLayout.NORTH);
		add(list, BorderLayout.CENTER);
	}

	/**
	 * @param counts
	 *            for each count column, the count of each word, in the order of the words
	 */
	@SafeVarargs
	public final void setWords(List<List<String>> words, List<Integer>... counts) {
		this.words = words;
		this.counts = Arrays.asList(counts);
		refresh();
	}

	private void refresh() {
		rows.setRowCount(0);
		int n = Math.min(shown.getNumber().intValue(), words.size());
		for (int i = 0; i < n; i++) {
			List<Object> row = new ArrayList<>();
			row.add("\u27E8" + String.join(", ", words.get(i)) + "\u27E9");
			for (List<Integer> column : counts) {
				row.add(column.get(i));
			}
			rows.addRow(row.toArray());
		}
		sizeWordColumn();
		total.setText("of " + words.size() + (words.size() == 1 ? " word" : " words"));
		revalidate();
		repaint();
	}

	/** Makes the word column wide enough for the longest shown word. */
	private void sizeWordColumn() {
		FontMetrics metrics = table.getFontMetrics(table.getFont());
		int width = 200;
		for (int row = 0; row < rows.getRowCount(); row++) {
			width = Math.max(width, metrics.stringWidth((String) rows.getValueAt(row, 0)) + 16);
		}
		table.getColumnModel().getColumn(0).setPreferredWidth(width);
	}

	/** Lets layouts that respect the maximum size (as in the overview) grow and shrink with the shown rows. */
	@Override
	public Dimension getMaximumSize() {
		return getPreferredSize();
	}
}
