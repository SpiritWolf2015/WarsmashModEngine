package net.warsmash.parsers.jass.util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.FileReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.etheller.interpreter.ast.execution.JassThread;
import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.function.JassNativeManager;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.util.JassProgram;
import com.etheller.interpreter.ast.value.CodeJassValue;
import com.etheller.interpreter.ast.value.HandleJassType;
import com.etheller.interpreter.ast.value.HandleJassValue;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.StringJassValue;
import com.etheller.interpreter.ast.value.visitor.CodeJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.IntegerJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.RealJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.StringJassValueVisitor;

import net.warsmash.parsers.jass.SmashJassParser;

public class SmashJassRunner {
	static final Logger LOGGER = LogManager.getLogger(SmashJassRunner.class);

	public static final boolean REPORT_SYNTAX_ERRORS = true;

	static class SleepingData {
		JassThread thread;
		long wakeTime;

		public SleepingData(final JassThread thread, final long wakeTime) {
			this.thread = thread;
			this.wakeTime = wakeTime;
		}
	}

	public static void main(final String[] args) {
		if (args.length < 1) {
			LOGGER.error("Usage: <JassFiles> [<AdditionaFile>...]");
			return;
		}
		final long start = System.currentTimeMillis();
		final JassProgram jassProgram = new JassProgram();
		final GlobalScope globals = jassProgram.globalScope;
		final JassNativeManager jassNativeManager = jassProgram.jassNativeManager;
		final HandleJassType unit = globals.registerHandleType("unit");
		jassNativeManager.createNative("GetTriggerUnit", new SmashJassRunnerAnon208(unit));
		jassNativeManager.createNative("GetUnitName", new SmashJassRunnerAnon207());
		jassNativeManager.createNative("BJDebugMsg", new SmashJassRunnerAnon206());
		jassNativeManager.createNative("PrintString", new SmashJassRunnerAnon205());
		jassNativeManager.createNative("I2S", new SmashJassRunnerAnon204());
		jassNativeManager.createNative("R2S", new SmashJassRunnerAnon203());
		jassNativeManager.createNative("StartThread", new SmashJassRunnerAnon202());
		final List<SleepingData> sleepingThreadData = new ArrayList<>();
		jassNativeManager.createNative("Sleep", new SmashJassRunnerAnon201(sleepingThreadData));
		for (final String arg : args) {
			try {
				try (FileReader reader = new FileReader(arg)) {
					final SmashJassParser smashJassParser = new SmashJassParser(reader);
					smashJassParser.scanAndParse(arg, jassProgram);
				}
			}
			catch (final Exception e) {
				LOGGER.catching(e);
			}
		}
		jassProgram.initialize();
		final Integer userFunctionInstructionPtr = globals.getUserFunctionInstructionPtr("main");
		final JassThread myJassThread = globals.createThread(userFunctionInstructionPtr);
		globals.queueThread(myJassThread);
		boolean done = false;
		do {
			final long currentTimeMillis = System.currentTimeMillis();
			final Iterator<SleepingData> iterator = sleepingThreadData.iterator();
			while (iterator.hasNext()) {
				final SleepingData next = iterator.next();
				if (currentTimeMillis >= next.wakeTime) {
					next.thread.setSleeping(false);
					iterator.remove();
				}
			}
			done = globals.runThreads();
		}
		while (!done);

		final long end = System.currentTimeMillis();
		LOGGER.info("Jass executed in: " + (end - start));
	}

}
