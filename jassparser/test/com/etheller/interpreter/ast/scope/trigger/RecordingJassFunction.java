package com.etheller.interpreter.ast.scope.trigger;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.JassValue;

/** 职责：为触发器测试提供具名记录器，记录动作调用次数并返回固定值。 */
public class RecordingJassFunction implements JassFunction {

	private int calls;

	private final JassValue returnValue;

	public RecordingJassFunction(final JassValue returnValue) {
		this.returnValue = returnValue;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {
		this.calls++;
		return this.returnValue;
	}

	public int getCalls() {
		return this.calls;
	}
}
