package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.HandleJassType;
import com.etheller.interpreter.ast.value.HandleJassValue;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

public class JassNative498_UnitPollNextOrderBehavior implements JassFunction {
	private final CommonEnvironment outer;
	private final HandleJassType abilitybehaviorType;

	public JassNative498_UnitPollNextOrderBehavior(final HandleJassType abilitybehaviorType,
		final CommonEnvironment outer) {
		this.outer = outer;
		this.abilitybehaviorType = abilitybehaviorType;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {

						final CUnit whichUnit = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
						if (whichUnit == null) {
							return null;
						}
						return new HandleJassValue(abilitybehaviorType,
								whichUnit.pollNextOrderBehavior(outer.simulation));

	}
}
