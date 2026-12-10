package com.etheller.warsmash.parsers.jass;

import static com.etheller.warsmash.parsers.jass.Jass2.nullable;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.StringJassValueVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CBuff;

public class JassNative289_RemoveUnitNonStackingDisplayBuff implements JassFunction {
	private final CommonEnvironment outer;

	public JassNative289_RemoveUnitNonStackingDisplayBuff(final CommonEnvironment outer) {
		this.outer = outer;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {

						final CUnit unit = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
						if (unit == null) {
							return null;
						}
						final String stackingKey = nullable(arguments, 1, StringJassValueVisitor.getInstance());
						final CBuff buff = arguments.get(2).visit(ObjectJassValueVisitor.getInstance());
						unit.removeNonStackingDisplayBuff(outer.simulation, stackingKey, buff);
						return null;

	}
}
