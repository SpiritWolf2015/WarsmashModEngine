package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.BooleanJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.IntegerJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.hero.CAbilityHero;

public class JassNative707_SetHeroLevel implements JassFunction {
	private final CommonEnvironment outer;

	public JassNative707_SetHeroLevel(final CommonEnvironment outer) {
		this.outer = outer;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {

						final CUnit whichUnit = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
						final int level = arguments.get(1).visit(IntegerJassValueVisitor.getInstance());
						final boolean fx = arguments.get(2).visit(BooleanJassValueVisitor.getInstance());
						if (whichUnit == null) {
							return null;
						}
						final CAbilityHero heroData = whichUnit.getHeroData();
						if (heroData != null) {
							heroData.setHeroLevel(outer.simulation, whichUnit, level, fx);
						}
						return null;

	}
}
