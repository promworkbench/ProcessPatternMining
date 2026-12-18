package org.processmining.patternmining.evaluation;

import static org.processmining.patternmining.evaluation.Evaluation.id;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.deckfour.xes.in.XUniversalParser;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparator;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparison;
import org.processmining.patternmining.algorithms.comparison.PatternSetComparisons;
import org.processmining.patternmining.algorithms.comparison.matching.SimilarityBasedMatchingResult;
import org.processmining.patternmining.algorithms.comparison.overlap.Overlap;
import org.processmining.patternmining.algorithms.comparison.preference.Preference;
import org.processmining.patternmining.algorithms.comparison.redundancy.WithinSetSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.PatternSimilarityType;
import org.processmining.patternmining.algorithms.comparison.similarity.patternset.MatchedSimilarity;
import org.processmining.patternmining.algorithms.comparison.similarity.set.Jaccard;
import org.processmining.patternmining.algorithms.description.PatternOrdering;
import org.processmining.patternmining.algorithms.description.descriptors.set.AveragePatternSizeDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.set.LanguageDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.ActivityCoverageDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.CoverageCurveDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.CoverageDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.PrecisionDescriptor;
import org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence.SupportDescriptor;
import org.processmining.patternmining.algorithms.occurrences.OccurrenceFinder;
import org.processmining.patternmining.core.descriptors.CumulativeCurve;
import org.processmining.patternmining.core.io.PatternSetZipReader;
import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.occurrences.PatternOccurrenceMeasure;
import org.processmining.patternmining.core.occurrences.PatternOccurrenceSummary;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;
import org.processmining.patternmining.utils.SetRelationUtils;

/**
 * Compares pattern sets on event logs: every set of a log with every other set of that log. Writes the results as
 * tables, one row per value, that are easy to filter and pivot later:
 * <ul>
 * <li>{@code profile.csv}: each set on its log: size, coverage by at least k patterns, language fit, support,
 * activity coverage, average pattern size</li>
 * <li>{@code coverage_curve.csv}: the coverage of the first i patterns of each set, in greedy order by added coverage</li>
 * <li>{@code patterns.csv}: each pattern of each set</li>
 * <li>{@code redundancy.csv}: each set by each pattern similarity: how alike its patterns are to each other</li>
 * <li>{@code overlap.csv}: each ordered pair of sets of a log, on the level of models, language and log</li>
 * <li>{@code preference.csv}: each ordered pair of sets of a log: which one each criterion prefers</li>
 * </ul>
 * A log or set that fails is reported and left out, so that a long run still compares the others. The arguments are in
 * {@link EvaluationArgumentParsing#USAGE}.
 */
public final class ComparePatternSets implements AutoCloseable {

	private static final int MAX_K = 3;
	private static final CoverageCurveDescriptor GREEDY_CURVE = new CoverageCurveDescriptor(
			PatternOrdering.byAddedCoverageGreedy());
	private static final LanguageDescriptor LANGUAGE = new LanguageDescriptor();
	private static final PrecisionDescriptor PRECISION = new PrecisionDescriptor();
	private static final SupportDescriptor SUPPORT = new SupportDescriptor();
	private static final ActivityCoverageDescriptor ACTIVITY_COVERAGE = new ActivityCoverageDescriptor();
	private static final AveragePatternSizeDescriptor AVERAGE_PATTERN_SIZE = new AveragePatternSizeDescriptor();
	private static final Jaccard JACCARD = new Jaccard();

	private final OccurrenceFinder finder;
	private final double[] thresholds;
	private final List<PatternSimilarityType> similarities;
	/** The logs and sets that could not be compared, with why. */
	private final List<String> failures = new ArrayList<>();
	private final List<CsvTable> tables = new ArrayList<>();
	private final CsvTable profileCsv;
	private final CsvTable curveCsv;
	private final CsvTable patternsCsv;
	private final CsvTable redundancyCsv;
	private final CsvTable overlapCsv;
	private final CsvTable preferenceCsv;

	public static void main(String[] args) throws Exception {
		EvaluationArgumentParsing arguments = new EvaluationArgumentParsing(args);
		List<String> failures;
		// closed also when a comparison fails, so that the tables keep the rows written before
		try (ComparePatternSets comparison = new ComparePatternSets(arguments)) {
			for (Map.Entry<File, String> log : arguments.logs.entrySet()) {
				comparison.compare(log.getKey(), log.getValue(), arguments.sets.get(log.getKey()));
			}
			failures = comparison.failures;
		}
		System.out.println("Reports written to " + arguments.out.getAbsolutePath());
		if (!failures.isEmpty()) {
			System.err.println("Not compared, see the errors above:");
			for (String failure : failures) {
				System.err.println("  " + failure);
			}
			System.exit(1);
		}
	}

	private ComparePatternSets(EvaluationArgumentParsing arguments) throws IOException {
		finder = OccurrenceFinder.gapped(arguments.span);
		thresholds = arguments.thresholds;
		similarities = arguments.similarities;
		arguments.out.mkdirs();
		profileCsv = table(arguments.out, "profile.csv", PROFILE_COLUMNS);
		curveCsv = table(arguments.out, "coverage_curve.csv", CURVE_COLUMNS);
		patternsCsv = table(arguments.out, "patterns.csv", PATTERNS_COLUMNS);
		redundancyCsv = table(arguments.out, "redundancy.csv", REDUNDANCY_COLUMNS);
		overlapCsv = table(arguments.out, "overlap.csv", OVERLAP_COLUMNS);
		preferenceCsv = table(arguments.out, "preference.csv", PREFERENCE_COLUMNS);
	}

	private CsvTable table(File directory, String name, String header) throws IOException {
		CsvTable table = new CsvTable(new File(directory, name), header);
		tables.add(table);
		return table;
	}

	public void close() {
		tables.forEach(CsvTable::close);
	}

	// ---- The run: a log, its sets, their pairs

	/** Compares the sets of one log; a failure leaves out the rest of the log. */
	private void compare(File logFile, String logName, List<File> setFiles) {
		System.out.println("Log " + logName);
		try {
			// converted once and shared by all sets, which also lets the comparison see the same events
			ActivityLog log = ActivityLog.of(new XUniversalParser().parse(logFile).iterator().next());
			List<MeasuredSet> sets = new ArrayList<>();
			for (File file : setFiles) {
				MeasuredSet set = read(file, log);
				if (set != null) {
					sets.add(set);
					profile(logName, set);
					coverageCurve(logName, set);
					patterns(logName, set);
					redundancy(logName, set);
				}
			}
			for (int a = 0; a < sets.size(); a++) {
				for (int b = a + 1; b < sets.size(); b++) {
					compare(logName, sets.get(a), sets.get(b));
				}
			}
		} catch (Throwable e) {
			e.printStackTrace();
			failures.add("log " + logName + ": " + e);
		}
		tables.forEach(CsvTable::flush);
	}

	/** A set on the log, or null if it has no patterns or cannot be read. */
	private MeasuredSet read(File file, ActivityLog log) {
		long start = System.currentTimeMillis();
		try {
			PatternSetZipReader reader = new PatternSetZipReader();
			PatternSet set;
			try (InputStream input = new FileInputStream(file)) {
				set = reader.read(input, EvaluationArgumentParsing.setName(file));
			} catch (IllegalArgumentException empty) {
				// the framework is defined for sets with patterns only
				System.out.println("  skipped " + file + ": " + empty.getMessage());
				return null;
			}
			for (String warning : reader.getWarnings()) {
				System.out.println("  " + warning);
			}
			// their language fit is 0 here, but the framework leaves it undefined
			long withoutWords = set.getPatterns().stream().filter(pattern -> pattern.getLanguage().isEmpty()).count();
			if (withoutWords > 0) {
				System.out.println("  warning: " + withoutWords + " patterns of " + set.getName()
						+ " have an empty bounded language; their language fit is 0");
			}
			MeasuredSet measured = new MeasuredSet(finder.find(set, log));
			System.out.println("  " + set + ", " + (System.currentTimeMillis() - start) + " ms");
			return measured;
		} catch (Throwable e) {
			e.printStackTrace();
			failures.add("set " + file + ": " + e);
			return null;
		}
	}

	/** A pair of sets of a log, in both directions. */
	private void compare(String log, MeasuredSet a, MeasuredSet b) {
		long start = System.currentTimeMillis();
		PatternSetComparisons comparisons = PatternSetComparator.compare(a.occurrences, b.occurrences, similarities,
				JACCARD);
		for (Pair pair : Arrays.asList(new Pair(log, a, b, comparisons), new Pair(log, b, a, comparisons.reversed()))) {
			overlap(pair);
			preference(pair);
		}
		System.out.println("  " + a.name + " and " + b.name + ", " + (System.currentTimeMillis() - start) + " ms");
	}

	// ---- One set: profile.csv, coverage_curve.csv, patterns.csv, redundancy.csv

	private static final String PROFILE_COLUMNS = "log,set,measure,k,value";

	private void profile(String log, MeasuredSet set) {
		profileCsv.add(log, set.name, "size", null, set.size());
		for (int k = 1; k <= MAX_K; k++) {
			profileCsv.add(log, set.name, "coverage", k, set.coverage[k]);
		}
		profileCsv.add(log, set.name, "language_fit", null, set.languageFit);
		profileCsv.add(log, set.name, "language_size", null, set.language.size());
		profileCsv.add(log, set.name, "support", null, SUPPORT.describe(set.occurrences).getValue());
		profileCsv.add(log, set.name, "activity_coverage", null,
				ACTIVITY_COVERAGE.describe(set.occurrences).getValue());
		profileCsv.add(log, set.name, "average_pattern_size", null,
				AVERAGE_PATTERN_SIZE.describe(set.occurrences.getPatternSet()).getValue());
	}

	private static final String CURVE_COLUMNS = "log,set,i,pattern,coverage";

	private void coverageCurve(String log, MeasuredSet set) {
		List<Pattern> patterns = set.occurrences.getPatternSet().getPatterns();
		for (int i = 1; i <= set.curve.size(); i++) {
			curveCsv.add(log, set.name, i, patterns.get(set.curve.getPattern(i)).getName(), set.curve.getValue(i));
		}
	}

	private static final String PATTERNS_COLUMNS = "log,set,pattern,type,activities,words,coverage,duplicate_coverage,"
			+ "support,language_fit,confidence";

	private void patterns(String log, MeasuredSet set) {
		for (int p = 0; p < set.occurrences.getPatterns().size(); p++) {
			PatternOccurrenceSummary occurrences = set.occurrences.getPatterns().get(p);
			Pattern pattern = occurrences.getPattern();
			patternsCsv.add(log, set.name, pattern.getName(), pattern.getType(), pattern.getAlphabet().size(),
					pattern.getLanguage().size(), occurrences.getCoverage(), set.occurrences.getDuplicateCoverage(p),
					occurrences.getSupportFraction(), occurrences.getPrecision(), occurrences.getConfidence());
		}
	}

	private static final String REDUNDANCY_COLUMNS = "log,set,similarity,measure,threshold,value";

	/** How alike the patterns of the set are to each other, by each pattern similarity. */
	private void redundancy(String log, MeasuredSet set) {
		List<Pattern> patterns = set.occurrences.getPatternSet().getPatterns();
		for (PatternSimilarityType type : similarities) {
			long start = System.currentTimeMillis();
			double[][] pairwise = type.create(JACCARD).pairwise(patterns);
			redundancyCsv.add(log, set.name, id(type), "best_match_within", null, WithinSetSimilarity.mean(pairwise));
			for (double threshold : thresholds) {
				redundancyCsv.add(log, set.name, id(type), "redundancy", threshold,
						WithinSetSimilarity.redundancy(pairwise, threshold));
			}
			System.out.println("  redundancy of " + set.name + " by " + id(type) + ", "
					+ (System.currentTimeMillis() - start) + " ms");
		}
	}

	// ---- A pair, from a to b: overlap.csv

	private static final String OVERLAP_COLUMNS = "log,a,b,level,similarity,measure,threshold,value";

	/** How much a overlaps with b: as models, as languages, and in the events of the log they cover. */
	private void overlap(Pair pair) {
		for (PatternSimilarityType type : similarities) {
			SimilarityBasedMatchingResult forward = pair.comparisons.get(type).getBest();
			SimilarityBasedMatchingResult backward = pair.comparisons.get(type).getBestBack();
			modelOverlap(pair, type, "best_match", null, MatchedSimilarity.mean(forward));
			modelOverlap(pair, type, "set_similarity", null, MatchedSimilarity.average(forward, backward));
			for (double threshold : thresholds) {
				modelOverlap(pair, type, "inclusion", threshold, forward.atLeast(threshold).getMatchedFraction());
			}
		}
		languageOverlap(pair, "language", pair.a.language, pair.b.language);
		languageOverlap(pair, "observed_language", pair.a.occurrences.getObservedLanguage(),
				pair.b.occurrences.getObservedLanguage());
		levelOverlap(pair, "log", "inclusion", Overlap.inclusion(pair.onTheLog()));
		levelOverlap(pair, "log", "jaccard", Overlap.jaccard(pair.onTheLog()));
		levelOverlap(pair, "log", "lift", Overlap.lift(pair.onTheLog()));
	}

	/** On the level of models: by a pattern similarity, at a threshold of it or (null) at none. */
	private void modelOverlap(Pair pair, PatternSimilarityType type, String measure, Double threshold, Number value) {
		overlapCsv.add(pair.log, pair.a.name, pair.b.name, "model", id(type), measure, threshold, value);
	}

	/** Two sets of words: how much of a is in b, and their Jaccard similarity. */
	private void languageOverlap(Pair pair, String level, Set<List<String>> a, Set<List<String>> b) {
		levelOverlap(pair, level, "inclusion", SetRelationUtils.inclusion(a, b));
		levelOverlap(pair, level, "jaccard", JACCARD.similarity(a, b));
	}

	/** On a level without a pattern similarity: the languages or the log. */
	private void levelOverlap(Pair pair, String level, String measure, Number value) {
		overlapCsv.add(pair.log, pair.a.name, pair.b.name, level, null, measure, null, value);
	}

	// ---- A pair, from a to b: preference.csv

	private static final String PREFERENCE_COLUMNS = "log,a,b,measure,criterion,similarity,threshold,value_a,value_b,"
			+ "value";

	/** Which of a and b each criterion prefers: the criteria on the sets, then those on their patterns. */
	private void preference(Pair pair) {
		MeasuredSet a = pair.a;
		MeasuredSet b = pair.b;
		for (int k = 1; k <= MAX_K; k++) {
			setPreference(pair, "coverage_" + k, a.coverage[k], b.coverage[k]);
		}
		setPreference(pair, "language_fit", a.languageFit, b.languageFit);
		int size = Math.min(a.size(), b.size());
		setPreference(pair, "coverage_at_size_" + size, a.curve.getValue(size), b.curve.getValue(size));
		preference(pair, "gain", "coverage", a.coverage[1], b.coverage[1], Overlap.gain(pair.onTheLog()));

		// superiority on all patterns, dominance on the mutual matches only
		for (PatternOccurrenceMeasure measure : PatternOccurrenceMeasure.values()) {
			double[] valuesA = a.occurrences.values(measure.getValue());
			double[] valuesB = b.occurrences.values(measure.getValue());
			preference(pair, "superiority", id(measure), mean(valuesA), mean(valuesB),
					Preference.superiority(valuesA, valuesB));
			for (PatternSimilarityType type : similarities) {
				for (double threshold : thresholds) {
					int[] matches = pair.mutual(type, threshold).getColumns();
					matchPreference(pair, "dominance", id(measure), type, threshold,
							Preference.dominance(valuesA, valuesB, matches));
				}
			}
		}
		// how many mutual matches the dominance above is on
		for (PatternSimilarityType type : similarities) {
			for (double threshold : thresholds) {
				matchPreference(pair, "mutual_matches", null, type, threshold,
						pair.mutual(type, threshold).getMatchedCount());
			}
		}
	}

	/** A criterion on the sets: 1 if a is better, 0 if b is better, 0.5 if neither. */
	private void setPreference(Pair pair, String criterion, double valueA, double valueB) {
		preference(pair, "set", criterion, valueA, valueB, valueA > valueB ? 1 : valueA == valueB ? 0.5 : 0);
	}

	/** A measure that has a value for a and one for b. */
	private void preference(Pair pair, String measure, String criterion, double valueA, double valueB, Number value) {
		preferenceCsv.add(pair.log, pair.a.name, pair.b.name, measure, criterion, null, null, valueA, valueB, value);
	}

	/** A measure on the mutual matches by a pattern similarity, at a threshold. */
	private void matchPreference(Pair pair, String measure, String criterion, PatternSimilarityType type,
			double threshold, Number value) {
		preferenceCsv.add(pair.log, pair.a.name, pair.b.name, measure, criterion, id(type), threshold, null, null,
				value);
	}

	private static double mean(double[] values) {
		return Arrays.stream(values).average().orElse(Double.NaN);
	}

	// ---- The data of the tables

	/** A set on its log, with the values that both its profile and its comparisons use, computed once. */
	private static final class MeasuredSet {
		final PatternSetOccurrenceSummary occurrences;
		final String name;
		/** At k: the fraction of the events of the log covered by at least k patterns of the set. */
		final double[] coverage = new double[MAX_K + 1];
		final double languageFit;
		/** The words that at least one pattern of the set allows. */
		final Set<List<String>> language;
		/** The coverage of the first i patterns, in greedy order by added coverage. */
		final CumulativeCurve curve;

		MeasuredSet(PatternSetOccurrenceSummary occurrences) {
			this.occurrences = occurrences;
			name = occurrences.getPatternSet().getName();
			for (int k = 1; k <= MAX_K; k++) {
				coverage[k] = new CoverageDescriptor(k).describe(occurrences).getValue();
			}
			languageFit = PRECISION.describe(occurrences).getValue();
			language = LANGUAGE.describe(occurrences.getPatternSet()).getCounts().keySet();
			curve = GREEDY_CURVE.describe(occurrences);
		}

		int size() {
			return occurrences.getPatternSet().size();
		}
	}

	/** Set a against set b of a log, with their comparisons by each pattern similarity, in the direction a to b. */
	private final class Pair {
		final String log;
		final MeasuredSet a;
		final MeasuredSet b;
		final PatternSetComparisons comparisons;

		Pair(String log, MeasuredSet a, MeasuredSet b, PatternSetComparisons comparisons) {
			this.log = log;
			this.a = a;
			this.b = b;
			this.comparisons = comparisons;
		}

		/** The pairs of patterns that are each other's best match by a pattern similarity, at least at a threshold. */
		SimilarityBasedMatchingResult mutual(PatternSimilarityType type, double threshold) {
			return comparisons.get(type).getMutual().atLeast(threshold);
		}

		/**
		 * The comparison of the events that a and b cover, which does not depend on the pattern similarity: any of the
		 * comparisons has it.
		 */
		PatternSetComparison onTheLog() {
			return comparisons.get(similarities.get(0));
		}
	}
}
