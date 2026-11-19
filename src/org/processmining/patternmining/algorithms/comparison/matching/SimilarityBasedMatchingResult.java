package org.processmining.patternmining.algorithms.comparison.matching;

import java.util.Arrays;

/**
 * What a {@link SimilarityBasedMatching} found: for each row of the similarity matrix, the column it is matched with and
 * how alike the two are. The matrix itself is not kept.
 */
public class SimilarityBasedMatchingResult { // TODO: Should it contain Result in the name

	private final int[] columns; // contains the matching column for each row
	private final double[] similarities; // contains the similarity to the matching column for each row

	/**
	 * @param similarity the matrix that was matched
	 * @param columns    for each row, the column it is matched with, or -1 if it stays unmatched
	 */
	public SimilarityBasedMatchingResult(double[][] similarity, int[] columns) {
		// TODO: Does it need the entire similarity matrix?
		this.columns = columns.clone();
		similarities = new double[columns.length];
		for (int i = 0; i < columns.length; i++) {
			if (columns[i] >= 0) {
				similarities[i] = similarity[i][columns[i]];
			}
		}
	}

	private SimilarityBasedMatchingResult(int[] columns, double[] similarities) {
		this.columns = columns;
		this.similarities = similarities;
	}

	/** The number of rows. */
	public int size() {
		return columns.length;
	}

	/** For each row, the column it is matched with, or -1 if it stays unmatched. */
	public int[] getColumns() {
		return columns.clone();
	}

	/** How alike the row and its column are; 0 if the row stays unmatched. */
	public double getSimilarity(int row) {
		return similarities[row];
	}

	public int getMatchedCount() {
		int matched = 0;
		for (int column : columns) {
			if (column >= 0) {
				matched++;
			}
		}
		return matched;
	}

	/** The fraction of the rows that are matched; 1 if there are no rows. */
	public double getMatchedFraction() {
		return columns.length == 0 ? 1 : (double) getMatchedCount() / columns.length;
	}

	/**
	 * The same pairs from the side of the columns: for each column, the row it is matched with. Only for matchings that
	 * are one to one, such as the mutual and the optimal one.
	 *
	 * @param columnCount the number of columns of the matrix that was matched
	 */
	public SimilarityBasedMatchingResult inverse(int columnCount) {
		int[] rows = new int[columnCount];
		double[] rowSimilarities = new double[columnCount];
		Arrays.fill(rows, -1);
		for (int i = 0; i < columns.length; i++) {
			if (columns[i] >= 0) {
				rows[columns[i]] = i;
				rowSimilarities[columns[i]] = similarities[i];
			}
		}
		return new SimilarityBasedMatchingResult(rows, rowSimilarities);
	}

	/** The same match, without the pairs that are less alike than the threshold. */
	public SimilarityBasedMatchingResult atLeast(double threshold) {
		int[] kept = columns.clone();
		double[] keptSimilarities = similarities.clone();
		for (int i = 0; i < kept.length; i++) {
			if (kept[i] >= 0 && similarities[i] < threshold) {
				kept[i] = -1;
				keptSimilarities[i] = 0;
			}
		}
		return new SimilarityBasedMatchingResult(kept, keptSimilarities);
	}
}
