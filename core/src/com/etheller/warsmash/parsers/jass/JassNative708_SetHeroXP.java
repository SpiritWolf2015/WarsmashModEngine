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

public class JassNative708_SetHeroXP implements JassFunction {
	private final CommonEnvironment outer;

	public JassNative708_SetHeroXP(final CommonEnvironment outer) {
		this.outer = outer;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {

						// 待办：增加 showEyeCandy 布尔值，并更新 addXp 及其上游函数
						// 英雄升级特效可抑制
						final CUnit whichUnit = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
						if (whichUnit == null) {
							return null;
						}
						final int xp = arguments.get(1).visit(IntegerJassValueVisitor.getInstance());
						final boolean showEyeCandy = arguments.get(2).visit(BooleanJassValueVisitor.getInstance());
						final CAbilityHero heroData = whichUnit.getHeroData();
						if (heroData != null) {
							heroData.setXp(outer.simulation, whichUnit, xp, showEyeCandy);
						}
						return null;

	}
}
