package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.RealJassValue;
import com.etheller.interpreter.ast.value.visitor.IntegerJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

public class JassNative312_GetUnitAbilityCooldownLengthDisplay implements JassFunction {
	private final CommonEnvironment outer;

	public JassNative312_GetUnitAbilityCooldownLengthDisplay(final CommonEnvironment outer) {
		this.outer = outer;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {

						final CUnit theUnit = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
						if (theUnit == null) {
							return null;
						}
						final int aliasIdRawcode = arguments.get(1).visit(IntegerJassValueVisitor.getInstance());
						final War3ID aliasId = new War3ID(aliasIdRawcode);
						return RealJassValue.of(theUnit.getCooldownLengthDisplayTicks(outer.simulation, aliasId)
								* WarsmashConstants.SIMULATION_STEP_TIME);

	}
}
