package org.processmining.patternmining.plugins;

import java.io.InputStream;

import org.processmining.contexts.uitopia.annotations.UIImportPlugin;
import org.processmining.framework.abstractplugins.AbstractImportPlugin;
import org.processmining.framework.plugin.PluginContext;
import org.processmining.framework.plugin.annotations.Plugin;
import org.processmining.patternmining.core.patterns.PatternSet;
import org.processmining.patternmining.core.io.PatternSetZipReader;

@Plugin(name = "Import Pattern Set from zip file", parameterLabels = { "Filename" }, returnLabels = {
		"Pattern Set" }, returnTypes = { PatternSet.class })
@UIImportPlugin(description = "Pattern set: zip with one file per pattern (.pnml, .apnml, .seq, .episode)", extensions = {
		"zip" })
public class ImportPatternSetPlugin extends AbstractImportPlugin {

	@Override
	protected PatternSet importFromStream(PluginContext context, InputStream input, String filename,
			long fileSizeInBytes) throws Exception {
		String setName = filename.replaceFirst("(?i)\\.zip$", "");
		PatternSetZipReader reader = new PatternSetZipReader();
		PatternSet set = reader.read(input, setName);
		for (String warning : reader.getWarnings()) {
			context.log(warning);
		}
		context.getFutureResult(0).setLabel(setName);
		return set;
	}
}
