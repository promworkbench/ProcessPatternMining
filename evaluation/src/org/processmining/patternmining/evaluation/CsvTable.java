package org.processmining.patternmining.evaluation;

import static java.nio.file.StandardOpenOption.APPEND;
import static java.nio.file.StandardOpenOption.CREATE;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.util.StringJoiner;
import java.util.stream.Stream;

/** A CSV table, written row by row. */
final class CsvTable implements AutoCloseable {

	private final PrintWriter writer;

	/** Creates the table with its header, or overwrites it. */
	CsvTable(File file, String header) throws IOException {
		this(file, header, false);
	}

	/**
	 * With {@code append}, adds the rows after those already in the file, which must have this header or none yet.
	 *
	 * @throws IllegalArgumentException
	 *             if the file has another header
	 */
	CsvTable(File file, String header, boolean append) throws IOException {
		String existing = append ? firstLine(file) : null;
		if (existing != null && !existing.equals(header)) {
			throw new IllegalArgumentException(file + " has other columns than " + header);
		}
		writer = new PrintWriter(append ? Files.newBufferedWriter(file.toPath(), CREATE, APPEND)
				: Files.newBufferedWriter(file.toPath()));
		if (existing == null) {
			writer.println(header);
		}
	}

	/** The header of the table, or null if the file does not exist or is empty. */
	private static String firstLine(File file) throws IOException {
		if (!file.exists() || file.length() == 0) {
			return null;
		}
		// a file that is not empty has a first line
		try (Stream<String> lines = Files.lines(file.toPath())) {
			return lines.findFirst().get();
		}
	}

	/** Writes one row; null and a value that is not a number are written as empty fields. */
	void add(Object... values) {
		StringJoiner row = new StringJoiner(",");
		for (Object value : values) {
			boolean empty = value == null || value instanceof Double && ((Double) value).isNaN();
			row.add(empty ? "" : field(String.valueOf(value)));
		}
		writer.println(row);
	}

	/** A value as a field: quoted if it has a comma, quote or line break. */
	private static String field(String value) {
		return value.matches("(?s).*[\",\r\n].*") ? '"' + value.replace("\"", "\"\"") + '"' : value;
	}

	void flush() {
		writer.flush();
	}

	public void close() {
		writer.close();
	}
}
