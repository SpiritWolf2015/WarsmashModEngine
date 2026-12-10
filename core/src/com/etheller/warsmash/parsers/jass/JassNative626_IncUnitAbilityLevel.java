package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.IntegerJassValue;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.IntegerJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.GetAbilityByRawcodeVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CLevelingAbility;

public class JassNative626_IncUnitAbilityLevel implements JassFunction {
	private final CommonEnvironment outer;

	public JassNative626_IncUnitAbilityLevel(final CommonEnvironment outer) {
		this.outer = outer;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {

						final CUnit whichWidget = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
						if (whichWidget == null) {
							return null;
						}
						final int rawcode = arguments.get(1).visit(IntegerJassValueVisitor.getInstance());
						final War3ID war3id = new War3ID(rawcode);
						final CLevelingAbility ability = whichWidget
								.getAbility(GetAbilityByRawcodeVisitor.getInstance().reset(war3id));
						if (ability == null) {
							whichWidget.add(outer.simulation,
									outer.simulation.getAbilityData().createAbility(war3id,
											outer.simulation.getHandleIdAllocator().createId()));
							// 待办：以下代码写法很差！！
							return IntegerJassValue.of(1);
						} else {
							final int newLevel = ability.getLevel() + 1;
							ability.setLevel(outer.simulation, whichWidget, newLevel);
							return IntegerJassValue.of(newLevel);
						}

	}
}
