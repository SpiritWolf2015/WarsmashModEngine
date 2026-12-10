package com.etheller.warsmash.parsers.jass;

import static com.etheller.warsmash.parsers.jass.Jass2.nullable;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.BooleanJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityDisableType;

public class JassNative319_SetAbilityDisabled implements JassFunction {
	private final CommonEnvironment outer;

	public JassNative319_SetAbilityDisabled(final CommonEnvironment outer) {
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
						final boolean flag = arguments.get(2).visit(BooleanJassValueVisitor.getInstance());
						CAbilityDisableType disableType = nullable(arguments, 3, ObjectJassValueVisitor.getInstance());
						if (disableType == null) {
							disableType = CAbilityDisableType.TRIGGER;
						}
						ability.setDisabled(flag, disableType);
						unit.checkDisabledAbilities(outer.simulation, flag);
						return null;

	}
}
