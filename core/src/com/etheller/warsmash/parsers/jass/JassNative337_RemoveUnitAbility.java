package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CBuff;

public class JassNative337_RemoveUnitAbility implements JassFunction {
	private final CommonEnvironment outer;

	public JassNative337_RemoveUnitAbility(final CommonEnvironment outer) {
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
						if (ability instanceof CBuff) {
							// 注意：这个原生函数由 Retera 编写，我不是
							// the remove(CBuff) function being independent from remove(CAbility).
							// 这个差别大概很没意义。
							unit.remove(outer.simulation, (CBuff) ability);
						} else {
							unit.remove(outer.simulation, ability);
						}
						return null;

	}
}
