package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.HandleJassType;
import com.etheller.interpreter.ast.value.HandleJassValue;
import com.etheller.interpreter.ast.value.visitor.IntegerJassValueVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;

public class JassNative_ConvertEffectType implements JassFunction {
	private final HandleJassType effecttypeType;

	public JassNative_ConvertEffectType(final HandleJassType effecttypeType) {
		this.effecttypeType = effecttypeType;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {
		final int i = arguments.get(0).visit(IntegerJassValueVisitor.getInstance());
		return new HandleJassValue(this.effecttypeType, CEffectType.VALUES[i]);
	}
}
