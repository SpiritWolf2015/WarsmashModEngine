package com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.replacement;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

/** 职责：验证攻击替换优先级状态的唯一生效效果裁决、覆盖与回落契约。 */
public class CUnitAttackReplacementStateContractTest {

	@Test
	public void highestDeclaredPriorityWinsAndFallsBackOnRemoval() {
		final CUnitAttackReplacementState state = new CUnitAttackReplacementState();
		assertNull(state.getEffective());
		final CUnitAttackReplacementEffect autocast = new CUnitAttackReplacementEffect(
				null, 0.1f, "autocast.mdl", true, 1000);
		final CUnitAttackReplacementEffect inventory = new CUnitAttackReplacementEffect(
				null, 0.2f, "inventory.mdl", false, 1200);
		final CUnitAttackReplacementEffect low = new CUnitAttackReplacementEffect(
				null, 0.3f, "low.mdl", false, 1400);
		state.set(CUnitAttackReplacementPriority.INVENTORY, inventory);
		state.set(CUnitAttackReplacementPriority.LOWPRIORITY, low);
		assertSame(inventory, state.getEffective());
		state.set(CUnitAttackReplacementPriority.AUTOCAST, autocast);
		assertSame(autocast, state.getEffective());
		state.remove(CUnitAttackReplacementPriority.AUTOCAST);
		assertSame(inventory, state.getEffective());
		state.remove(CUnitAttackReplacementPriority.INVENTORY);
		assertSame(low, state.getEffective());
		state.remove(CUnitAttackReplacementPriority.LOWPRIORITY);
		assertNull(state.getEffective());
	}

	@Test
	public void nullEffectClearsPriorityAndOverrideReplacesEffect() {
		final CUnitAttackReplacementState state = new CUnitAttackReplacementState();
		final CUnitAttackReplacementEffect first = new CUnitAttackReplacementEffect(
				null, 0.1f, "first.mdl", true, 1000);
		final CUnitAttackReplacementEffect second = new CUnitAttackReplacementEffect(
				null, 0.2f, "second.mdl", false, 1200);
		state.set(CUnitAttackReplacementPriority.HIGHPRI, first);
		state.set(CUnitAttackReplacementPriority.HIGHPRI, second);
		assertSame(second, state.getEffective());
		state.set(CUnitAttackReplacementPriority.HIGHPRI, null);
		assertNull(state.getEffective());
	}
}
