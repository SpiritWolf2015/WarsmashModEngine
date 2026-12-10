package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.BooleanJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

public class JassNative640_PauseUnit implements JassFunction {

	public JassNative640_PauseUnit() {
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {

						final CUnit unit = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
						if (unit == null) {
							return null;
						}
						final boolean flag = arguments.get(1).visit(BooleanJassValueVisitor.getInstance());
						unit.setPaused(flag);
						return null;

	}
}
