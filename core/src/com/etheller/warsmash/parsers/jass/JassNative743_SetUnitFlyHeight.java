package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.RealJassValueVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

public class JassNative743_SetUnitFlyHeight implements JassFunction {

	public JassNative743_SetUnitFlyHeight() {
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {

						final CUnit whichUnit = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
						final float newHeight = arguments.get(1).visit(RealJassValueVisitor.getInstance()).floatValue();
						// 待办：速率
						final double rate = arguments.get(2).visit(RealJassValueVisitor.getInstance());

						if (whichUnit == null) {
							return null;
						}

						whichUnit.setFlyHeight(newHeight);
						return null;

	}
}
