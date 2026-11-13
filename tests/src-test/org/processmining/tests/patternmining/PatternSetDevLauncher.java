package org.processmining.tests.patternmining;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

import javax.swing.SwingUtilities;

import org.deckfour.uitopia.api.model.Resource;
import org.deckfour.uitopia.ui.UITopiaController;
import org.processmining.contexts.uitopia.UIContext;
import org.processmining.contexts.uitopia.UIPluginContext;
import org.processmining.framework.boot.Boot;
import org.processmining.framework.plugin.annotations.Bootable;
import org.processmining.framework.plugin.annotations.Plugin;
import org.processmining.framework.util.CommandLineArgumentList;
import org.processmining.patternmining.core.io.PatternSetZipReader;
import org.processmining.patternmining.core.patterns.PatternSet;

/**
 * Development launcher: starts ProM like {@code org.processmining.contexts.uitopia.UI}, adds the pattern set zips given
 * as program arguments to the workspace and opens the visualizer of the last one.
 */
public class PatternSetDevLauncher {

	public static void main(String[] args) throws Exception {
		Boot.boot(PatternSetDevLauncher.class, UIPluginContext.class, args);
	}

	@Plugin(name = "Pattern set dev launcher", parameterLabels = {}, returnLabels = {}, returnTypes = {},
			userAccessible = false)
	@Bootable
	public Object main(CommandLineArgumentList args) throws Exception {
		UIContext context = new UIContext();
		context.initialize();
		UITopiaController controller = new UITopiaController(context);
		context.setController(controller);
		context.setFrame(controller.getFrame());
		controller.getFrame().setVisible(true);
		controller.getMainView().showWorkspaceView();
		context.startup();

		PatternSet last = null;
		for (String arg : args) {
			last = load(new File(arg), context.getMainPluginContext());
		}
		if (last != null) {
			open(last, context, controller);
		}
		return null;
	}

	private static PatternSet load(File zip, UIPluginContext pluginContext) throws Exception {
		PatternSetZipReader reader = new PatternSetZipReader();
		PatternSet set;
		try (InputStream input = new FileInputStream(zip)) {
			set = reader.read(input, zip.getName().replaceFirst("(?i)\\.zip$", ""));
		}
		for (String warning : reader.getWarnings()) {
			System.err.println(warning);
		}
		pluginContext.getProvidedObjectManager().createProvidedObject(set.getName(), set, PatternSet.class,
				pluginContext);
		return set;
	}

	/** The workspace learns about new objects asynchronously, so wait for the resource before showing it. */
	private static void open(PatternSet set, UIContext context, UITopiaController controller) {
		Thread waiter = new Thread(() -> {
			for (int attempt = 0; attempt < 100; attempt++) {
				Resource resource = context.getResourceManager().getResourceForInstance(set);
				if (resource != null) {
					SwingUtilities.invokeLater(() -> controller.getMainView().showViewsView(resource));
					return;
				}
				try {
					Thread.sleep(100);
				} catch (InterruptedException e) {
					return;
				}
			}
			System.err.println("Pattern set did not appear in the workspace: " + set.getName());
		});
		waiter.setDaemon(true);
		waiter.start();
	}
}
