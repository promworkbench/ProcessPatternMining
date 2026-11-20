package org.processmining.patternmining.plugins;

import java.util.ArrayList;
import java.util.List;

import org.deckfour.xes.classification.XEventClassifier;
import org.deckfour.xes.classification.XEventNameClassifier;
import org.deckfour.xes.model.XLog;

final class ClassifiersUtil {

	private ClassifiersUtil() {
	}

	/**
	 * The event name first, as used by the plugins through {@code ActivityLog.of(XLog)}, then the other classifiers of
	 * the log.
	 */
	static List<XEventClassifier> of(XLog log) {
		List<XEventClassifier> classifiers = new ArrayList<>();
		classifiers.add(new XEventNameClassifier());
		for (XEventClassifier classifier : log.getClassifiers()) {
			if (!classifiers.contains(classifier)) {
				classifiers.add(classifier);
			}
		}
		return classifiers;
	}
}
