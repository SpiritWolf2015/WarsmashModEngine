package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.inventory.CAbilityInventory;

public class JassNative600_UnitRemoveItem implements JassFunction {
	private final CommonEnvironment outer;

	public JassNative600_UnitRemoveItem(final CommonEnvironment outer) {
		this.outer = outer;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {

						final CUnit whichUnit = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
						if (whichUnit == null) {
							return null;
						}
						final CItem whichItem = arguments.get(1).visit(ObjectJassValueVisitor.getInstance());
						final CAbilityInventory inventoryData = whichUnit.getInventoryData();
						if (inventoryData != null) {
							inventoryData.dropItem(outer.simulation, whichUnit, whichItem, whichUnit.getX(),
									whichUnit.getY(), true);
						}
						return null;

	}
}
