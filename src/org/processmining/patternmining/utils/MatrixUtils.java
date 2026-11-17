package org.processmining.patternmining.utils;

/** Operations on matrices, given as arrays of rows. */
public final class MatrixUtils {

	private MatrixUtils() {
	}

	/** The matrix with its rows and columns swapped. */
	public static double[][] transpose(double[][] matrix) {
		double[][] transposed = new double[matrix.length == 0 ? 0 : matrix[0].length][matrix.length];
		for (int i = 0; i < matrix.length; i++) {
			for (int j = 0; j < transposed.length; j++) {
				transposed[j][i] = matrix[i][j];
			}
		}
		return transposed;
	}
}
