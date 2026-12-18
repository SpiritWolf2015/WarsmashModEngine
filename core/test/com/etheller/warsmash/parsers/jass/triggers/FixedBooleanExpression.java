package com.etheller.warsmash.parsers.jass.triggers;

import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.scope.trigger.TriggerBooleanExpression;

/** 职责：为布尔表达式组合测试提供固定返回值的具名内存桩。 */
public class FixedBooleanExpression implements TriggerBooleanExpression {

	private final boolean result;

	public FixedBooleanExpression(final boolean result) {
		this.result = result;
	}

	@Override
	public boolean evaluate(final GlobalScope globalScope, final TriggerExecutionScope triggerScope) {
		return this.result;
	}
}
