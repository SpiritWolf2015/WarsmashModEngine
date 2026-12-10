package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.HandleJassType;
import com.etheller.interpreter.ast.value.HandleJassValue;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.IntegerJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;

public class JassNative340_CreateJassBuff implements JassFunction {
	private final HandleJassType abilityType;

	public JassNative340_CreateJassBuff(final HandleJassType abilityType) {
		this.abilityType = abilityType;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {

				final CUnit whichUnit = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
				if (whichUnit == null) {
					return null;
				}
				final int whichAbilityIndex = arguments.get(1).visit(IntegerJassValueVisitor.getInstance());

				final List<CAbility> abilities = whichUnit.getAbilities();
				return new HandleJassValue(abilityType,
						(whichAbilityIndex < abilities.size()) ? abilities.get(whichAbilityIndex) : null);

	}
}
