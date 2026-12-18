package org.processmining.tests.patternmining.occurrences;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Test;
import org.processmining.acceptingpetrinet.models.impl.AcceptingPetriNetFactory;
import org.processmining.models.graphbased.directed.petrinet.Petrinet;
import org.processmining.models.graphbased.directed.petrinet.elements.Place;
import org.processmining.models.graphbased.directed.petrinet.elements.Transition;
import org.processmining.models.graphbased.directed.petrinet.impl.PetrinetFactory;
import org.processmining.models.semantics.petrinet.Marking;
import org.processmining.patternmining.algorithms.occurrences.GappedOccurrenceFinder;
import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.occurrences.PatternOccurrence;
import org.processmining.patternmining.core.occurrences.PatternOccurrenceSummary;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;
import org.processmining.patternmining.core.patterns.EpisodePattern;
import org.processmining.patternmining.core.patterns.Pattern;
import org.processmining.patternmining.core.patterns.PatternSet;
import org.processmining.patternmining.core.patterns.PetriNetPattern;
import org.processmining.patternmining.core.patterns.SequencePattern;

public class GappedOccurrenceFinderTest {

	private static List<String> word(String activities) {
		return activities.isEmpty() ? Arrays.<String>asList() : Arrays.asList(activities.split(" "));
	}

	private static ActivityLog log(String... traces) {
		List<List<String>> log = new ArrayList<>();
		for (String trace : traces) {
			log.add(word(trace));
		}
		return new ActivityLog(log);
	}

	private static Pattern sequence(String activities) {
		return new SequencePattern("s", word(activities));
	}

	/** The covered positions of the variant, written like {@code "0 2 4"}. */
	private static String covered(PatternOccurrenceSummary occurrences, int variant) {
		StringBuilder positions = new StringBuilder();
		for (int p = 0; p < occurrences.getLog().getVariant(variant).length; p++) {
			if (occurrences.isCovered(variant, p)) {
				positions.append(positions.length() == 0 ? "" : " ").append(p);
			}
		}
		return positions.toString();
	}

	@Test
	public void occurrenceMayHaveGaps() {
		PatternOccurrenceSummary occurrences = new GappedOccurrenceFinder(5).find(sequence("a b c"), log("a x b y c"));
		assertEquals("0 2 4", covered(occurrences, 0));
		assertEquals(1, occurrences.getSupport());
		assertEquals(0.6, occurrences.getCoverage(), 1e-9);
	}

	@Test
	public void setOccursInATraceIfAnyOfItsPatternsDoes() {
		PatternSet set = new PatternSet("set", Arrays.asList(sequence("a b"), sequence("b c")));
		ActivityLog log = log("a b", "a b c", "b c", "b c", "c b");
		PatternSetOccurrenceSummary occurrences = new GappedOccurrenceFinder(10).find(set, log);
		assertEquals(2, occurrences.getPatterns().get(0).getSupport());
		assertEquals(3, occurrences.getPatterns().get(1).getSupport());
		assertEquals(4, log.getTraceCount(occurrences.getVariants()));
	}

	@Test
	public void occurrenceLongerThanMaxSpanIsNotFound() {
		PatternOccurrenceSummary occurrences = new GappedOccurrenceFinder(4).find(sequence("a b c"), log("a x b y c"));
		assertEquals("", covered(occurrences, 0));
		assertEquals(0, occurrences.getSupport());
	}

	@Test
	public void maxSpanDecidesWhichEventsAreCovered() {
		ActivityLog log = log("a a b");
		assertEquals("1 2", covered(new GappedOccurrenceFinder(2).find(sequence("a b"), log), 0));
		assertEquals("0 1 2", covered(new GappedOccurrenceFinder(3).find(sequence("a b"), log), 0));
	}

	@Test
	public void orderMatters() {
		assertEquals(0, new GappedOccurrenceFinder(10).find(sequence("a b"), log("b a")).getSupport());
	}

	@Test
	public void activityMissingFromTheLogGivesNoOccurrence() {
		PatternOccurrenceSummary occurrences = new GappedOccurrenceFinder(10).find(sequence("a z"), log("a b"));
		assertEquals(0, occurrences.getSupport());
		assertEquals(0.0, occurrences.getCoverage(), 0);
	}

	@Test
	public void equalTracesAreCountedByTheirFrequency() {
		// variants: "a b" three times, "b a" once, "a c b" once
		ActivityLog log = log("a b", "b a", "a b", "a c b", "a b");
		assertEquals(3, log.getVariantCount());
		PatternOccurrenceSummary occurrences = new GappedOccurrenceFinder(10).find(sequence("a b"), log);
		assertEquals(4, occurrences.getSupport());
		// covered events: 3 * 2 + 0 + 2 of 3 * 2 + 2 + 3
		assertEquals(8.0 / 11, occurrences.getCoverage(), 1e-9);
	}

	@Test
	public void observedLanguageHasOnlyTheWordsInTheLog() {
		// a before b and c, in any order
		Pattern episode = new EpisodePattern("e", word("a b c"),
				Arrays.asList(new int[] { 0, 1 }, new int[] { 0, 2 }));
		PatternOccurrenceSummary occurrences = new GappedOccurrenceFinder(10).find(episode, log("a b c", "a b c", "a b"));
		assertEquals(Collections.singleton(word("a b c")), occurrences.getObservedLanguage());
		assertEquals(Integer.valueOf(2), occurrences.getWordSupport().get(word("a b c")));
		assertEquals(Integer.valueOf(0), occurrences.getWordSupport().get(word("a c b")));
		assertEquals(0.5, occurrences.getPrecision(), 1e-9);
		assertEquals(2, occurrences.getSupport());
	}

	@Test
	public void petriNetOccursThroughAnyWordOfItsLanguage() {
		// a, then b or c
		Petrinet net = PetrinetFactory.newPetrinet("choice");
		Place start = net.addPlace("start");
		Place middle = net.addPlace("middle");
		Place end = net.addPlace("end");
		Transition a = net.addTransition("a");
		Transition b = net.addTransition("b");
		Transition c = net.addTransition("c");
		net.addArc(start, a);
		net.addArc(a, middle);
		net.addArc(middle, b);
		net.addArc(b, end);
		net.addArc(middle, c);
		net.addArc(c, end);
		Marking initial = new Marking();
		initial.add(start);
		Marking last = new Marking();
		last.add(end);
		Pattern pattern = new PetriNetPattern("net",
				AcceptingPetriNetFactory.createAcceptingPetriNet(net, initial, Collections.singleton(last)));

		PatternOccurrenceSummary occurrences = new GappedOccurrenceFinder(10).find(pattern, log("a x c", "a b", "b c"));
		assertEquals(2, occurrences.getSupport());
		assertEquals("0 2", covered(occurrences, 0));
		assertEquals("0 1", covered(occurrences, 1));
		assertEquals("", covered(occurrences, 2));
		assertEquals(1.0, occurrences.getPrecision(), 1e-9);
	}

	@Test
	public void confidenceIsTheHarmonicMeanOverTheActivities() {
		GappedOccurrenceFinder finder = new GappedOccurrenceFinder(10);
		ActivityLog log = log("a b", "a c", "a b");
		// a: 2 of 3 events covered, b: 2 of 2: 2 / (3/2 + 1)
		assertEquals(0.8, finder.find(sequence("a b"), log).getConfidence(), 1e-9);
		// z is not in the log
		assertEquals(0, finder.find(sequence("a z"), log).getConfidence(), 1e-9);
		// b c never occurs, so no event of b or c is covered
		assertEquals(0, finder.find(sequence("b c"), log).getConfidence(), 1e-9);
		assertEquals(0, finder.find(sequence(""), log).getConfidence(), 1e-9);
	}

	@Test
	public void theEmptyWordDoesNotLowerLanguageFit() {
		// a, or nothing through an invisible transition: the full language is the empty word and a
		Petrinet net = PetrinetFactory.newPetrinet("optional");
		Place start = net.addPlace("start");
		Place end = net.addPlace("end");
		Transition a = net.addTransition("a");
		Transition skip = net.addTransition("tau");
		skip.setInvisible(true);
		net.addArc(start, a);
		net.addArc(a, end);
		net.addArc(start, skip);
		net.addArc(skip, end);
		Marking initial = new Marking();
		initial.add(start);
		Marking last = new Marking();
		last.add(end);
		Pattern pattern = new PetriNetPattern("net",
				AcceptingPetriNetFactory.createAcceptingPetriNet(net, initial, Collections.singleton(last)));

		PatternOccurrenceSummary occurrences = new GappedOccurrenceFinder(10).find(pattern, log("a"));
		assertEquals(Collections.singleton(word("a")), pattern.getLanguage());
		assertEquals(1.0, occurrences.getPrecision(), 1e-9);
	}

	@Test
	public void occurrencesOfOneVariantCanBeListed() {
		ActivityLog log = log("x y", "a a b");
		Set<PatternOccurrence> expected = new HashSet<>(
				Arrays.asList(new PatternOccurrence(1, new int[] { 0, 2 }), new PatternOccurrence(1, new int[] { 1, 2 })));
		GappedOccurrenceFinder finder = new GappedOccurrenceFinder(3);
		assertEquals(expected, new HashSet<>(finder.findIn(sequence("a b"), log, 1)));
		assertTrue(finder.findIn(sequence("a b"), log, 0).isEmpty());
	}

	@Test
	public void wholeSetIsAnsweredInItsOrder() {
		PatternSet set = new PatternSet("set", Arrays.asList(sequence("a b"), sequence("b a"), sequence("c")));
		List<PatternOccurrenceSummary> all = new GappedOccurrenceFinder(10).find(set, log("a b", "c")).getPatterns();
		assertEquals(3, all.size());
		for (int i = 0; i < 3; i++) {
			assertEquals(set.getPatterns().get(i), all.get(i).getPattern());
		}
		assertEquals(1, all.get(0).getSupport());
		assertEquals(0, all.get(1).getSupport());
		assertEquals(1, all.get(2).getSupport());
		assertFalse(all.get(1).isCovered(0, 0));
	}

	@Test
	public void setCoversAnEventIfAnyOfItsPatternsDoes() {
		PatternSet set = new PatternSet("set", Arrays.asList(sequence("a b"), sequence("b c")));
		ActivityLog log = log("a b c x", "a b c x", "x x");
		PatternSetOccurrenceSummary occurrences = new GappedOccurrenceFinder(10).find(set, log);
		assertEquals(0.4, occurrences.getPatterns().get(0).getCoverage(), 1e-9);
		assertEquals(0.6, log.getEventFraction(occurrences.getCoveredEvents()), 1e-9);
	}

	@Test
	public void duplicateCoverageCountsEventsCoveredByAtLeastTwoPatterns() {
		PatternSet set = new PatternSet("set", Arrays.asList(sequence("a b"), sequence("b c"), sequence("x y")));
		ActivityLog log = log("a b c", "a b c", "b c d");
		PatternSetOccurrenceSummary occurrences = new GappedOccurrenceFinder(10).find(set, log);
		// only the b of the two traces a b c is covered twice
		assertEquals(2.0 / 9, occurrences.getDuplicateCoverage(0), 1e-9);
		assertEquals(2.0 / 9, occurrences.getDuplicateCoverage(1), 1e-9);
		assertEquals(0, occurrences.getDuplicateCoverage(2), 1e-9);
	}

	@Test
	public void precisionAndDuplicateCoverageOfEachPattern() {
		PatternSet set = new PatternSet("set",
				Arrays.asList(sequence("a b"), sequence("a b"), sequence("b c"), sequence("x y")));
		ActivityLog log = log("a b c", "a b c", "b c d");
		PatternSetOccurrenceSummary occurrences = new GappedOccurrenceFinder(10).find(set, log);
		assertEquals(1, occurrences.getPatterns().get(0).getPrecision(), 1e-9);
		assertEquals(0, occurrences.getPatterns().get(3).getPrecision(), 1e-9);
		// the two equal patterns cover the same events: a and b of the two traces a b c
		assertEquals(4.0 / 9, occurrences.getDuplicateCoverage(0), 1e-9);
	}
}
