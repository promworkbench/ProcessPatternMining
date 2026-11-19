package org.processmining.patternmining.algorithms.comparison.matching;

import java.util.Arrays;

import org.processmining.patternmining.algorithms.comparison.SimilarityBasedMatchingResult;
import org.processmining.patternmining.algorithms.comparison.SimilarityBasedMatching;

/**
 * Matches rows and columns one to one such that the summed similarity of the pairs is maximal: the assignment problem,
 * solved with the Hungarian algorithm in cubic time. If there are more rows than columns, some rows stay unmatched.
 */
public class OptimalMatching implements SimilarityBasedMatching {

	@Override
	public SimilarityBasedMatchingResult match(double[][] similarity) {
		int rows = similarity.length;
		int columns = rows == 0 ? 0 : similarity[0].length;
		// the fewer ones are the rows of the assignment, which looks for the lowest cost
		boolean swap = rows > columns;
		double[][] cost = new double[Math.min(rows, columns)][Math.max(rows, columns)];
		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < columns; j++) {
				cost[swap ? j : i][swap ? i : j] = 1 - similarity[i][j];
			}
		}
		int[] cheapest = cheapest(cost);
		int[] match = new int[rows];
		Arrays.fill(match, -1);
		for (int i = 0; i < cheapest.length; i++) {
			if (swap) {
				match[cheapest[i]] = i;
			} else {
				match[i] = cheapest[i];
			}
		}
		return new SimilarityBasedMatchingResult(similarity, match);
	}

	/**
	 * Gives every row its own column such that the summed cost is minimal.
	 *
	 * @param cost the cost of each row and column; there are at least as many columns as rows
	 * @return the column of each row
	 */
	private static int[] cheapest(double[][] cost) {
		int rows = cost.length;
		int columns = rows == 0 ? 0 : cost[0].length;
		// rows and columns are counted from 1; column 0 stands for "not yet assigned"
		double[] rowPotential = new double[rows + 1];
		double[] columnPotential = new double[columns + 1];
		int[] rowOf = new int[columns + 1];
		int[] previous = new int[columns + 1];
		for (int row = 1; row <= rows; row++) {
			rowOf[0] = row;
			double[] slack = new double[columns + 1];
			Arrays.fill(slack, Double.POSITIVE_INFINITY);
			boolean[] visited = new boolean[columns + 1];
			int column = 0;
			do {
				visited[column] = true;
				int current = rowOf[column];
				double delta = Double.POSITIVE_INFINITY;
				int next = 0;
				for (int j = 1; j <= columns; j++) {
					if (!visited[j]) {
						double reduced = cost[current - 1][j - 1] - rowPotential[current] - columnPotential[j];
						if (reduced < slack[j]) {
							slack[j] = reduced;
							previous[j] = column;
						}
						if (slack[j] < delta) {
							delta = slack[j];
							next = j;
						}
					}
				}
				for (int j = 0; j <= columns; j++) {
					if (visited[j]) {
						rowPotential[rowOf[j]] += delta;
						columnPotential[j] -= delta;
					} else {
						slack[j] -= delta;
					}
				}
				column = next;
			} while (rowOf[column] != 0);
			// the free column that was reached: shift the assignments along the path that led to it
			while (column != 0) {
				rowOf[column] = rowOf[previous[column]];
				column = previous[column];
			}
		}
		int[] columnOf = new int[rows];
		for (int j = 1; j <= columns; j++) {
			if (rowOf[j] != 0) {
				columnOf[rowOf[j] - 1] = j - 1;
			}
		}
		return columnOf;
	}
}
