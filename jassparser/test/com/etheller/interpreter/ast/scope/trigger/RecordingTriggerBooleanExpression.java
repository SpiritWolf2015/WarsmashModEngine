package com.etheller.interpreter.ast.scope.trigger;

import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;

/** 职责：为触发器测试提供具名条件记录器，记录求值次数并返回固定布尔值。 */
public class RecordingTriggerBooleanExpression implements TriggerBooleanExpression {

	private int calls;

	private final boolean result;

	public RecordingTriggerBooleanExpression(final boolean result) {
		this.result = result;
	}

	@Override
	public boolean evaluate(final GlobalScope globalScope, final TriggerExecutionScope triggerScope) {
		this.calls++;
		return this.result;
	}

	public int getCalls() {
		return this.calls;
	}
}
