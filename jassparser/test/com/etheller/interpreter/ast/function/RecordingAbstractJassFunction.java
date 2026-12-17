package com.etheller.interpreter.ast.function;

import java.util.List;

import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.LocalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.type.JassTypeToken;
import com.etheller.interpreter.ast.value.JassValue;

/** 职责：为抽象 JASS 函数测试提供具名记录器，记录内部调用次数与局部变量值。 */
public class RecordingAbstractJassFunction extends AbstractJassFunction {

	private int calls;

	private JassValue localValue;

	private final String localIdentifier;

	private final JassValue returnValue;

	public RecordingAbstractJassFunction(final List<JassParameter> parameters, final JassTypeToken returnType,
			final String localIdentifier, final JassValue returnValue) {
		super(parameters, returnType);
		this.localIdentifier = localIdentifier;
		this.returnValue = returnValue;
	}

	@Override
	protected JassValue innerCall(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope, final LocalScope localScope) {
		this.calls++;
		this.localValue = localScope.getLocal(this.localIdentifier);
		return this.returnValue;
	}

	public int getCalls() {
		return this.calls;
	}

	public JassValue getLocalValue() {
		return this.localValue;
	}
}
