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

public class SmashJassRunnerAnon201 implements JassFunction {
	private final List<SmashJassRunner.SleepingData> sleepingThreadData;

	public SmashJassRunnerAnon201(final List<SmashJassRunner.SleepingData> sleepingThreadData) {
		this.sleepingThreadData = sleepingThreadData;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope, final TriggerExecutionScope triggerScope) {
				final Double sleepTime = arguments.get(0).visit(RealJassValueVisitor.getInstance());
				final JassThread currentThread = globalScope.getCurrentThread();
				currentThread.setSleeping(true);
				this.sleepingThreadData
						.add(new SmashJassRunner.SleepingData(currentThread, System.currentTimeMillis() + (long) (sleepTime * 1000.0)));
				return null;
				}
}
