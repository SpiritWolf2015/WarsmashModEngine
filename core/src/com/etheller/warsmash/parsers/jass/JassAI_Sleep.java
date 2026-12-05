package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.RealJassValueVisitor;

public class JassAI_Sleep implements JassFunction {

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {
		final float lowBound = arguments.get(0).visit(RealJassValueVisitor.getInstance()).floatValue();
		final float highBound = arguments.get(1).visit(RealJassValueVisitor.getInstance()).floatValue();
		return null;
	}
}
