package org.processmining.patternmining.algorithms.description.descriptors.setwithoccurrence;

import org.processmining.patternmining.algorithms.description.descriptors.OccurrenceDescriptor;
import org.processmining.patternmining.core.descriptors.DescriptorKey;
import org.processmining.patternmining.core.descriptors.Scalar;
import org.processmining.patternmining.core.log.ActivityLog;
import org.processmining.patternmining.core.occurrences.PatternSetOccurrenceSummary;

/**
 * The fraction of the distinct activities of the log that have at least one event covered by the set; 0 for a log
 * without activities. Based on the covered events, not on the alphabets: an activity that a pattern contains but never
 * covers does not count.
 */
public class ActivityCoverageDescriptor implements OccurrenceDescriptor<Scalar> {

	public static final DescriptorKey<Scalar> KEY = new DescriptorKey<>("activity-coverage");

	@Override
	public DescriptorKey<Scalar> getKey() {
		return KEY;
	}

	@Override
	public Scalar describe(PatternSetOccurrenceSummary occurrences) {
		ActivityLog log = occurrences.getLog();
		if (log.getActivityCount() == 0) {
			return new Scalar(0);
		}
		int covered = 0;
		for (long events : log.getEventCountPerActivity(occurrences.getCoveredEvents())) {
			if (events > 0) {
				covered++;
			}
		}
		return new Scalar((double) covered / log.getActivityCount());
	}
}
