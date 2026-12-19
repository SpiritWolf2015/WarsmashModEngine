package com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 职责：验证战斗监听器结果值对象与堆叠开关的字段、默认值与修改语义。 */
public class ListenerResultValueObjectsContractTest {

	@Test
	public void damageTakenModificationResultComputesFinalDamage() {
		final CUnitAttackDamageTakenModificationListenerDamageModResult result =
				new CUnitAttackDamageTakenModificationListenerDamageModResult(10f, 2f);
		assertEquals(10f, result.getBaseDamage(), 0.0001f);
		assertEquals(2f, result.getBonusDamage(), 0.0001f);
		assertEquals(1f, result.getDamageMultiplier(), 0.0001f);
		assertEquals(12f, result.computeFinalDamage(), 0.0001f);
		result.setBaseDamage(20f);
		result.setBonusDamage(3f);
		result.addBonusDamage(1f);
		result.setDamageMultiplier(2f);
		result.addDamageMultiplier(1.5f);
		assertEquals((20f * 3f) + 4f, result.computeFinalDamage(), 0.0001f);
	}

	@Test
	public void deathReplacementStackingKeepsThreeConstructorDefaults() {
		final CUnitDeathReplacementStacking defaults = new CUnitDeathReplacementStacking();
		assertTrue(defaults.isAllowStacking());
		assertTrue(defaults.isAllowSamePriorityStacking());
		final CUnitDeathReplacementStacking single = new CUnitDeathReplacementStacking(false);
		assertFalse(single.isAllowStacking());
		assertTrue(single.isAllowSamePriorityStacking());
		final CUnitDeathReplacementStacking both = new CUnitDeathReplacementStacking(false, false);
		assertFalse(both.isAllowStacking());
		assertFalse(both.isAllowSamePriorityStacking());
		both.setAllowStacking(true);
		both.setAllowSamePriorityStacking(true);
		assertTrue(both.isAllowStacking());
		assertTrue(both.isAllowSamePriorityStacking());
	}

	@Test
	public void attackEffectStackingKeepsTheSameContract() {
		final CUnitAttackEffectListenerStacking defaults = new CUnitAttackEffectListenerStacking();
		assertTrue(defaults.isAllowStacking());
		assertTrue(defaults.isAllowSamePriorityStacking());
		final CUnitAttackEffectListenerStacking single = new CUnitAttackEffectListenerStacking(false);
		assertFalse(single.isAllowStacking());
		assertTrue(single.isAllowSamePriorityStacking());
		final CUnitAttackEffectListenerStacking both = new CUnitAttackEffectListenerStacking(false, false);
		assertFalse(both.isAllowStacking());
		assertFalse(both.isAllowSamePriorityStacking());
		both.setAllowStacking(true);
		both.setAllowSamePriorityStacking(true);
		assertTrue(both.isAllowStacking());
		assertTrue(both.isAllowSamePriorityStacking());
	}

	@Test
	public void deathReplacementResultKeepsBothFlags() {
		final CUnitDeathReplacementResult result = new CUnitDeathReplacementResult();
		assertFalse(result.isReviving());
		assertFalse(result.isReincarnating());
		result.setReviving(true);
		result.setReincarnating(true);
		assertTrue(result.isReviving());
		assertTrue(result.isReincarnating());
	}
}
