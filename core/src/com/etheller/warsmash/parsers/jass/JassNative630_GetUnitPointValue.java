package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

public class JassNative630_GetUnitPointValue implements JassFunction {

	public JassNative630_GetUnitPointValue() {
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {

						final CUnit whichWidget = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
						if (whichWidget == null) {
							return null;
						}
						return IntegerJassValue.of(whichWidget.getUnitType().getPointValue());

	}
}
