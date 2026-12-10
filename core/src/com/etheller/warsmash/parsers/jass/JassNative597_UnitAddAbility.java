package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.BooleanJassValue;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.IntegerJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.GetAbilityByRawcodeVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CLevelingAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.CAbilityType;

public class JassNative597_UnitAddAbility implements JassFunction {
	private final CommonEnvironment outer;

	public JassNative597_UnitAddAbility(final CommonEnvironment outer) {
		this.outer = outer;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {

						final CUnit whichUnit = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
						if (whichUnit == null) {
							return null;
						}
						final int abilityId = arguments.get(1).visit(IntegerJassValueVisitor.getInstance());
						final War3ID rawcode = new War3ID(abilityId);
						final CAbilityType<?> abilityTypeTmp = outer.simulation.getAbilityData()
								.getAbilityType(rawcode);
						if (abilityTypeTmp == null) {
							Jass2.LOGGER.error("UnitAddAbility: The requested ability has not been programmed yet: "
									+ rawcode);
							return BooleanJassValue.FALSE;
						}
						final CLevelingAbility existingAbility = whichUnit
								.getAbility(GetAbilityByRawcodeVisitor.getInstance().reset(rawcode));
						if (existingAbility != null) {
							return BooleanJassValue.FALSE;
						}
						final CAbility ability = abilityTypeTmp
								.createAbility(outer.simulation.getHandleIdAllocator().createId());
						whichUnit.add(outer.simulation, ability);
						return BooleanJassValue.TRUE;

	}
}
