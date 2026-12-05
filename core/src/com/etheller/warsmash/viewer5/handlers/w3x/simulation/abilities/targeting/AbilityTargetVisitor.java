package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

public interface AbilityTargetVisitor<T> {
	T accept(AbilityPointTarget target);

	T accept(CUnit target);

	T accept(CDestructable target);

	T accept(CItem target);

	// simple cast
	AbilityTargetVisitor<CUnit> UNIT = new AbilityTargetVisitorAnon704();

	AbilityTargetVisitor<CDestructable> DESTRUCTABLE = new AbilityTargetVisitorAnon703();

	AbilityTargetVisitor<AbilityPointTarget> POINT = new AbilityTargetVisitorAnon702();

	AbilityTargetVisitor<CItem> ITEM = new AbilityTargetVisitorAnon701();
}
