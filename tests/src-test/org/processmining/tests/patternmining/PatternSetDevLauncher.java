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
 * program arguments to the workspace: zips as pattern sets, anything else as an event log. With a log and two or more
 * sets, it compares the first two sets on the last log; with a log and one set, it analyzes that set on the last log.
 * Either way it opens the result. Without a log, it opens the last pattern set.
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
		List<PatternSet> sets = new ArrayList<>();
		XLog log = null;
		for (String arg : args) {
			if (arg.toLowerCase().endsWith(".zip")) {
				sets.add(load(new File(arg), pluginContext));
			} else {
				log = loadLog(new File(arg), pluginContext);
			}
		}
		if (sets.size() > 1 && log != null) {
			run("Compare Pattern Sets on Event Log", context, controller, sets.get(0), sets.get(1), log);
		} else if (!sets.isEmpty() && log != null) {
			run("Analyze Pattern Set on Event Log", context, controller, sets.get(0), log);
		} else if (!sets.isEmpty()) {
			Resource resource = resource(sets.get(sets.size() - 1), context);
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

	/** Starts the plugin on the objects as the action view does, so that its result is opened. */
	private static void run(String plugin, UIContext context, UITopiaController controller, Object... objects)
			throws Exception {
		Action analysis = null;
		for (Action action : context.getActionManager().getActions()) {
			if (action.getName().equals(plugin)) {
				analysis = action;
			}
		}
		List<Collection<? extends Resource>> parameters = new ArrayList<>();
		for (Object object : objects) {
			parameters.add(Collections.singleton(resource(object, context)));
		}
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
