package org.processmining.tests.patternmining;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import javax.swing.SwingUtilities;

import org.deckfour.uitopia.api.event.TaskListener;
import org.deckfour.uitopia.api.model.Action;
import org.deckfour.uitopia.api.model.Resource;
import org.deckfour.uitopia.api.model.Task;
import org.deckfour.uitopia.ui.UITopiaController;
import org.deckfour.uitopia.ui.actions.ActionsView;
import org.deckfour.xes.in.XUniversalParser;
import org.deckfour.xes.model.XLog;
import org.processmining.contexts.uitopia.UIContext;
import org.processmining.contexts.uitopia.UIPluginContext;
import org.processmining.framework.boot.Boot;
import org.processmining.framework.plugin.annotations.Bootable;
import org.processmining.framework.plugin.annotations.Plugin;
import org.processmining.framework.util.CommandLineArgumentList;
import org.processmining.patternmining.core.io.PatternSetZipReader;
import org.processmining.patternmining.core.patterns.PatternSet;

/**
 * Development launcher: starts ProM like {@code org.processmining.contexts.uitopia.UI} and adds the files given as
 * program arguments to the workspace: zips as pattern sets, anything else as an event log. With a log, it runs the
 * analysis of the last pattern set on the last log and opens the result; without one, it opens the last pattern set.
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

		UIPluginContext pluginContext = context.getMainPluginContext();
		PatternSet set = null;
		XLog log = null;
		for (String arg : args) {
			if (arg.toLowerCase().endsWith(".zip")) {
				set = load(new File(arg), pluginContext);
			} else {
				log = loadLog(new File(arg), pluginContext);
			}
		}
		if (set != null && log != null) {
			analyze(set, log, context, controller);
		} else if (set != null) {
			Resource resource = resource(set, context);
			SwingUtilities.invokeLater(() -> controller.getMainView().showViewsView(resource));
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

	private static XLog loadLog(File file, UIPluginContext pluginContext) throws Exception {
		XLog log = new XUniversalParser().parse(file).iterator().next();
		pluginContext.getProvidedObjectManager().createProvidedObject(file.getName(), log, XLog.class, pluginContext);
		return log;
	}

	/** Starts the analysis as the action view does, so that its result is opened. */
	private static void analyze(PatternSet set, XLog log, UIContext context, UITopiaController controller)
			throws Exception {
		Action analysis = null;
		for (Action action : context.getActionManager().getActions()) {
			if (action.getName().equals("Analyze Pattern Set on Event Log")) {
				analysis = action;
			}
		}
		List<Collection<? extends Resource>> parameters = new ArrayList<>();
		parameters.add(Collections.singleton(resource(set, context)));
		parameters.add(Collections.singleton(resource(log, context)));
		// the listener of the action view is not public
		Class<?> type = Class.forName("org.deckfour.uitopia.ui.actions.DefaultTaskListener");
		Constructor<?> constructor = type.getConstructor(ActionsView.class);
		constructor.setAccessible(true);
		TaskListener listener = (TaskListener) constructor.newInstance(controller.getMainView().getActionsView());
		Method setTask = type.getMethod("setTask", Task.class);
		setTask.setAccessible(true);
		setTask.invoke(listener, context.getTaskManager().execute(analysis, parameters, listener));
	}

	/** The workspace learns about new objects asynchronously, so wait for the resource of the object. */
	private static Resource resource(Object object, UIContext context) throws InterruptedException {
		for (int attempt = 0; attempt < 100; attempt++) {
			Resource resource = context.getResourceManager().getResourceForInstance(object);
			if (resource != null) {
				return resource;
			}
			Thread.sleep(100);
		}
		throw new IllegalStateException("Object did not appear in the workspace: " + object);
	}
}
