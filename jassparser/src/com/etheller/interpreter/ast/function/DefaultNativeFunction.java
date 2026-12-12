package com.etheller.interpreter.ast.function;

import java.util.List;

import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.JassType;
import com.etheller.interpreter.ast.value.JassValue;

/** 声明了但环境未提供实现的 native 的默认行为：返回声明类型的零值。 */
public final class DefaultNativeFunction implements JassFunction {

	private final JassType returnType;

	public DefaultNativeFunction(final JassType returnType) {
		this.returnType = returnType;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {
		return this.returnType.getNullValue();
	}
}
