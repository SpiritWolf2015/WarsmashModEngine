package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.viewer5.handlers.w3x.camera.CameraRates;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.OrientationInterpolation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackPreDamageListenerDamageModResult;

import org.junit.jupiter.api.Test;

/** 职责：验证伤害修正结果、朝向插值与相机速率小值对象的确定结果。 */
public class SmallValueObjectsContractTest {

	@Test
	public void damageModResultAccumulatesUntilLocked() {
		final CUnitAttackPreDamageListenerDamageModResult result = new CUnitAttackPreDamageListenerDamageModResult(10f);
		assertEquals(10f, result.getBaseDamage(), 0.0001f);
		assertEquals(0f, result.getBonusDamage(), 0.0001f);
		assertEquals(1f, result.getDamageMultiplier(), 0.0001f);
		assertEquals(10f, result.computeFinalDamage(), 0.0001f);
		result.addBonusDamage(5f);
		result.addDamageMultiplier(2f);
		assertEquals(5f, result.getBonusDamage(), 0.0001f);
		assertEquals(2f, result.getDamageMultiplier(), 0.0001f);
		assertEquals(20f, result.computeFinalDamage(), 0.0001f);
		result.lockBonus();
		result.setBonusDamage(100f);
		result.addBonusDamage(100f);
		result.setDamageMultiplier(10f);
		result.addDamageMultiplier(10f);
		assertEquals(5f, result.getBonusDamage(), 0.0001f);
		assertEquals(2f, result.getDamageMultiplier(), 0.0001f);
		assertEquals(20f, result.computeFinalDamage(), 0.0001f);
	}

	@Test
	public void damageModResultTracksMissAndBaseDamage() {
		final CUnitAttackPreDamageListenerDamageModResult result = new CUnitAttackPreDamageListenerDamageModResult(4f);
		assertFalse(result.isMiss());
		result.setMiss(true);
		assertTrue(result.isMiss());
		result.setBaseDamage(6f);
		result.setDamageMultiplier(3f);
		assertEquals(18f, result.computeFinalDamage(), 0.0001f);
		result.lock();
		result.setDamageMultiplier(1f);
		assertEquals(18f, result.computeFinalDamage(), 0.0001f);
	}

	@Test
	public void orientationInterpolationExposesDeclaredCurveValues() {
		assertEquals(OrientationInterpolation.values().length, OrientationInterpolation.VALUES.length);
		assertEquals(0.07f, OrientationInterpolation.OI0.getStartingAcceleration(), 0.0001f);
		assertEquals(0.2f, OrientationInterpolation.OI0.getMaxVelocity(), 0.0001f);
		assertEquals(999f, OrientationInterpolation.OI0.getEndingNegativeAcceleration(), 0.0001f);
		assertTrue(OrientationInterpolation.OI8.getEndingAccelCutoff() >= 0f);
		assertTrue(OrientationInterpolation.OI8.getStartingAccelCutoff() >= 0f);
	}

	@Test
	public void cameraRatesKeepConstructorFieldsAndInfinity() {
		final CameraRates rates = new CameraRates(1f, 2f, 3f, 4f, 5f, 6f);
		assertEquals(1f, rates.aoa, 0.0001f);
		assertEquals(2f, rates.fov, 0.0001f);
		assertEquals(3f, rates.rotation, 0.0001f);
		assertEquals(4f, rates.distance, 0.0001f);
		assertEquals(5f, rates.forward, 0.0001f);
		assertEquals(6f, rates.strafe, 0.0001f);
		assertTrue(Float.isInfinite(CameraRates.INFINITY.aoa));
		assertTrue(Float.isInfinite(CameraRates.INFINITY.strafe));
	}
}
