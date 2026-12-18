package org.processmining.patternmining.core.log;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.deckfour.xes.classification.XEventClassifier;
import org.deckfour.xes.classification.XEventNameClassifier;
import org.deckfour.xes.model.XEvent;
import org.deckfour.xes.model.XLog;
import org.deckfour.xes.model.XTrace;

/**
 * A log reduced to what pattern analysis needs: activities as numbers, and each distinct trace (variant) stored once
 * with the number of traces that have it. All events of all variants are numbered consecutively, so a set of events
 * can be kept as one bit set.
 */
public final class ActivityLog {

	private final List<String> activities = new ArrayList<>();
	private final Map<String, Integer> activityIds = new HashMap<>();
	private final int[][] variants;
	private final int[] tracesPerVariant;
	private final int[] offsets;
	private final List<BitSet> variantsWithActivity = new ArrayList<>();
	private final int traceCount;
	private final long eventCount;
	/** For each activity, the number of its events, counting every trace of every variant. */
	private final long[] eventsPerActivity;

	/**
	 * @param traces
	 *            the log as activity sequences, one per trace
	 */
	public ActivityLog(Iterable<? extends List<String>> traces) {
		Map<List<Integer>, Integer> counts = new LinkedHashMap<>();
		for (List<String> trace : traces) {
			List<Integer> encoded = new ArrayList<>(trace.size());
			for (String activity : trace) {
				Integer id = activityIds.get(activity);
				if (id == null) {
					id = activities.size();
					activities.add(activity);
					activityIds.put(activity, id);
					variantsWithActivity.add(new BitSet());
				}
				encoded.add(id);
			}
			counts.merge(encoded, 1, Integer::sum);
		}
		variants = new int[counts.size()][];
		tracesPerVariant = new int[counts.size()];
		offsets = new int[counts.size() + 1];
		eventsPerActivity = new long[activities.size()];
		int allTraces = 0;
		long allEvents = 0;
		int v = 0;
		for (Map.Entry<List<Integer>, Integer> entry : counts.entrySet()) {
			int[] variant = new int[entry.getKey().size()];
			for (int i = 0; i < variant.length; i++) {
				variant[i] = entry.getKey().get(i);
				variantsWithActivity.get(variant[i]).set(v);
				eventsPerActivity[variant[i]] += entry.getValue();
			}
			variants[v] = variant;
			tracesPerVariant[v] = entry.getValue();
			offsets[v + 1] = offsets[v] + variant.length;
			allTraces += entry.getValue();
			allEvents += (long) entry.getValue() * variant.length;
			v++;
		}
		traceCount = allTraces;
		eventCount = allEvents;
	}

	/** The log with each event named by its event name ({@code concept:name}). */
	public static ActivityLog of(XLog log) {
		return of(log, new XEventNameClassifier());
	}

	/** The log with each event named by the classifier. */
	public static ActivityLog of(XLog log, XEventClassifier classifier) {
		List<List<String>> traces = new ArrayList<>(log.size());
		for (XTrace trace : log) {
			List<String> activities = new ArrayList<>(trace.size());
			for (XEvent event : trace) {
				activities.add(classifier.getClassIdentity(event));
			}
			traces.add(activities);
		}
		return new ActivityLog(traces);
	}

	public String getActivity(int id) {
		return activities.get(id);
	}

	/** The number of the activity, or -1 if it does not occur in the log. */
	public int getActivityId(String activity) {
		Integer id = activityIds.get(activity);
		return id == null ? -1 : id;
	}

	/** The number of distinct activities in the log; 0 if it has no events. */
	public int getActivityCount() {
		return activities.size();
	}

	public int getVariantCount() {
		return variants.length;
	}

	/** The activities of the variant. The array is shared and must not be changed. */
	public int[] getVariant(int variant) {
		return variants[variant];
	}

	/** The number of the variant's first event; its event at position {@code p} has number {@code offset + p}. */
	public int getOffset(int variant) {
		return offsets[variant];
	}

	/** The variants that contain the activity. The set is shared and must not be changed. */
	public BitSet getVariantsWith(int activity) {
		return variantsWithActivity.get(activity);
	}

	/** The number of traces, counting every trace of every variant. */
	public int getTraceCount() {
		return traceCount;
	}

	/** The number of traces with this variant. */
	public int getTraceCount(int variant) {
		return tracesPerVariant[variant];
	}

	/** The number of events, counting every trace of every variant. */
	public long getEventCount() {
		return eventCount;
	}

	/**
	 * The number of events that the set stands for, counting every trace of every variant.
	 *
	 * @param events
	 *            events by their number in the log
	 */
	public long getEventCount(BitSet events) {
		long count = 0;
		for (int variant = 0; variant < variants.length; variant++) {
			int inVariant = 0;
			for (int event = events.nextSetBit(offsets[variant]); event >= 0
					&& event < offsets[variant + 1]; event = events.nextSetBit(event + 1)) {
				inVariant++;
			}
			count += (long) inVariant * tracesPerVariant[variant];
		}
		return count;
	}

	/**
	 * The number of events of the activity, counting every trace of every variant.
	 *
	 * @param activity
	 *            the activity by its number in the log
	 */
	public long getEventCount(int activity) {
		return eventsPerActivity[activity];
	}

	/**
	 * For each activity, by its number in the log, the number of events in the set with that activity, counting every
	 * trace of every variant. An array of length {@link #getActivityCount()}; all zeros for an empty set.
	 *
	 * @param events
	 *            events by their number in the log
	 */
	public long[] getEventCountPerActivity(BitSet events) {
		long[] counts = new long[activities.size()];
		for (int variant = 0; variant < variants.length; variant++) {
			for (int event = events.nextSetBit(offsets[variant]); event >= 0
					&& event < offsets[variant + 1]; event = events.nextSetBit(event + 1)) {
				counts[variants[variant][event - offsets[variant]]] += tracesPerVariant[variant];
			}
		}
		return counts;
	}

	/**
	 * The fraction of all events of the log that the set stands for, counting every trace of every variant; 0 if the log
	 * has no events.
	 *
	 * @param events
	 *            events by their number in the log
	 */
	public double getEventFraction(BitSet events) {
		return eventCount == 0 ? 0 : (double) getEventCount(events) / eventCount;
	}

	/**
	 * The number of traces that have one of the variants.
	 *
	 * @param variants
	 *            variants by their number in the log
	 */
	public int getTraceCount(BitSet variants) {
		int traces = 0;
		for (int variant = variants.nextSetBit(0); variant >= 0; variant = variants.nextSetBit(variant + 1)) {
			traces += tracesPerVariant[variant];
		}
		return traces;
	}
}
