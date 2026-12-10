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
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.inventory.CAbilityInventory;

public class JassNative768_UnitAddItemToSlotById implements JassFunction {
	private final CommonEnvironment outer;
	private final HandleJassType itemType;

	public JassNative768_UnitAddItemToSlotById(final HandleJassType itemType, final CommonEnvironment outer) {
		this.outer = outer;
		this.itemType = itemType;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {

						final CUnit unit = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
						if (unit == null) {
							return null;
						}
						final int rawcode = arguments.get(1).visit(IntegerJassValueVisitor.getInstance());
						final int slot = arguments.get(2).visit(IntegerJassValueVisitor.getInstance());

						final CItem newItem = outer.simulation.createItem(new War3ID(rawcode),
								unit.getX(), unit.getY());
						final CAbilityInventory inventoryData = unit.getInventoryData();
						if (inventoryData != null) {
							inventoryData.giveItem(outer.simulation, unit, newItem, slot, false);
						}

						return new HandleJassValue(itemType, newItem);

	}
}
