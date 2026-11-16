package org.processmining.patternmining.visualization;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

import org.processmining.patternmining.core.occurrences.PatternOccurrenceSummary;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;
import org.processmining.patternmining.visualization.renderers.PatternRenderers;
import org.processmining.plugins.graphviz.dot.Dot;
import org.processmining.plugins.graphviz.visualisation.DotPanel;

/**
 * A sortable, filterable table of the patterns of a set, next to a drawing and the language of the selected pattern.
 * If the occurrences of the patterns in a log are known, the table also shows the support, the coverage, the
 * duplicate coverage and the share of the language seen in the log of each pattern, and the language the support of each word.
 */
public class PatternBrowserPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	public PatternBrowserPanel(PatternSet set) {
		this(set, null);
	}

	public PatternBrowserPanel(PatternSetOccurrenceSummary occurrences) {
		this(occurrences.getPatternSet(), occurrences);
	}

	/**
	 * @param setOccurrences
	 *            the occurrences of the patterns, or {@code null} if they are not known
	 */
	private PatternBrowserPanel(final PatternSet set, PatternSetOccurrenceSummary setOccurrences) {
		super(new BorderLayout());
		final List<PatternOccurrenceSummary> occurrences = setOccurrences == null ? null : setOccurrences.getPatterns();
		final PatternTableModel model = new PatternTableModel(set, setOccurrences);
		final JTable table = new JTable(model);
		final TableRowSorter<TableModel> sorter = new TableRowSorter<TableModel>(model);
		table.setRowSorter(sorter);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		final JTextField filter = new JTextField();
		filter.setToolTipText("Show only patterns whose name, type or activities contain this text");
		filter.getDocument().addDocumentListener(new DocumentListener() {
			public void insertUpdate(DocumentEvent e) {
				update();
			}

			public void removeUpdate(DocumentEvent e) {
				update();
			}

			public void changedUpdate(DocumentEvent e) {
				update();
			}

			private void update() {
				String text = filter.getText().trim();
				sorter.setRowFilter(text.isEmpty() ? null
						: RowFilter.<TableModel, Integer>regexFilter("(?i)" + java.util.regex.Pattern.quote(text)));
			}
		});

		final DotPanel drawing = new DotPanel(set.size() == 0 ? new Dot() : PatternRenderers.render(set.getPatterns().get(0)));
		final LanguageView language = occurrences == null ? new LanguageView() : new LanguageView("Support");
		table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
			public void valueChanged(ListSelectionEvent event) {
				int row = table.getSelectedRow();
				if (!event.getValueIsAdjusting() && row >= 0) {
					int index = table.convertRowIndexToModel(row);
					Pattern pattern = set.getPatterns().get(index);
					drawing.changeDot(PatternRenderers.render(pattern), true);
					if (occurrences == null) {
						language.setWords(new ArrayList<>(pattern.getLanguage()));
					} else {
						Map<List<String>, Integer> support = occurrences.get(index).getWordSupport();
						language.setWords(new ArrayList<>(support.keySet()), new ArrayList<>(support.values()));
					}
				}
			}
		});

		JPanel filterBar = new JPanel(new BorderLayout(6, 0));
		filterBar.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
		filterBar.add(new JLabel("Filter:"), BorderLayout.WEST);
		filterBar.add(filter, BorderLayout.CENTER);
		JPanel list = new JPanel(new BorderLayout());
		list.add(filterBar, BorderLayout.NORTH);
		list.add(new JScrollPane(table), BorderLayout.CENTER);

		JSplitPane details = new JSplitPane(JSplitPane.VERTICAL_SPLIT, drawing, new JScrollPane(language));
		details.setResizeWeight(0.7);
		JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, list, details);
		split.setResizeWeight(0.35);
		add(split, BorderLayout.CENTER);
		if (set.size() > 0) {
			table.setRowSelectionInterval(0, 0);
		}
	}

	private static class PatternTableModel extends AbstractTableModel {

		private static final long serialVersionUID = 1L;
		private static final String[] COLUMNS = { "Name", "Type", "#Activities", "Activities", "Support", "Coverage",
				"Duplicate coverage", "Language seen in the log" };

		private final PatternSet set;
		private final List<List<String>> alphabets = new ArrayList<>();
		private final List<PatternOccurrenceSummary> occurrences;
		private final double[] coverage;
		private final double[] duplicateCoverage;

		PatternTableModel(PatternSet set, PatternSetOccurrenceSummary setOccurrences) {
			this.set = set;
			occurrences = setOccurrences == null ? null : setOccurrences.getPatterns();
			coverage = new double[occurrences == null ? 0 : occurrences.size()];
			duplicateCoverage = new double[coverage.length];
			for (int i = 0; i < coverage.length; i++) {
				coverage[i] = occurrences.get(i).getCoverage();
				duplicateCoverage[i] = setOccurrences.getDuplicateCoverage(i);
			}
			for (Pattern pattern : set.getPatterns()) {
				alphabets.add(new ArrayList<String>(pattern.getAlphabet()));
			}
		}

		public int getRowCount() {
			return set.size();
		}

		public int getColumnCount() {
			return occurrences == null ? 4 : COLUMNS.length;
		}

		@Override
		public String getColumnName(int column) {
			return COLUMNS[column];
		}

		@Override
		public Class<?> getColumnClass(int column) {
			return column >= 5 ? Double.class : column == 2 || column == 4 ? Integer.class : String.class;
		}

		public Object getValueAt(int row, int column) {
			switch (column) {
				case 0 :
					return set.getPatterns().get(row).getName();
				case 1 :
					return set.getPatterns().get(row).getType();
				case 2 :
					return alphabets.get(row).size();
				case 4 :
					return occurrences.get(row).getSupport();
				case 5 :
					return coverage[row];
				case 6 :
					return duplicateCoverage[row];
				case 7 :
					return occurrences.get(row).getPrecision();
				default :
					return String.join(", ", alphabets.get(row));
			}
		}
	}
}
