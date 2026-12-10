package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.AbilityBuilderAbility;

public class JassNative314_StartAbilityDefaultCooldown implements JassFunction {
	private final CommonEnvironment outer;

	public JassNative314_StartAbilityDefaultCooldown(final CommonEnvironment outer) {
		this.outer = outer;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {

						final CUnit unit = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
						if (unit == null) {
							return null;
						}
						final CAbility ability = arguments.get(1).visit(ObjectJassValueVisitor.getInstance());
						if (ability instanceof AbilityBuilderAbility) {
							final AbilityBuilderAbility abilityBuilderAbility = (AbilityBuilderAbility) ability;
							abilityBuilderAbility.startCooldown(outer.simulation, unit);
						}
						return null;

	}
}
