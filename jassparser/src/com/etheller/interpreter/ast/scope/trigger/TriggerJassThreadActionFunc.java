package com.etheller.interpreter.ast.scope.trigger;
import static com.etheller.interpreter.ast.scope.trigger.Trigger.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.etheller.interpreter.ast.debug.JassException;
import com.etheller.interpreter.ast.execution.JassThread;
import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.util.CHandle;
import com.etheller.interpreter.ast.value.CodeJassValue;
import com.etheller.interpreter.ast.value.JassValue;

	public final class TriggerJassThreadActionFunc implements JassFunction {
public final Trigger outer;

		private final CodeJassValue codeJassValue;

		public TriggerJassThreadActionFunc(final Trigger outer, final CodeJassValue codeJassValue) {
		this.outer = outer;
			this.codeJassValue = codeJassValue;
		}

		@Override
		public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
				final TriggerExecutionScope triggerScope) {
			final JassThread triggerThread = globalScope.createThread(this.codeJassValue, triggerScope);
			globalScope.queueThread(triggerThread);
			return null;
		}

	}
