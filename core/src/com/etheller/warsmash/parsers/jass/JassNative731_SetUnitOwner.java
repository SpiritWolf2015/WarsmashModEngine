package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.BooleanJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayer;

public class JassNative731_SetUnitOwner implements JassFunction {
	private final CommonEnvironment outer;

	public JassNative731_SetUnitOwner(final CommonEnvironment outer) {
		this.outer = outer;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {

						final CUnit whichUnit = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
						final CPlayer whichPlayer = arguments.get(1).visit(ObjectJassValueVisitor.getInstance());
						final boolean changeColor = arguments.get(2).visit(BooleanJassValueVisitor.getInstance());

						if (whichUnit == null) {
							return null;
						}

						whichUnit.setPlayerIndex(outer.simulation, whichPlayer.getId(), changeColor);
						return null;

	}
}
