package com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.replacement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CWeaponType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackPreDamageListener;

import org.junit.jupiter.api.Test;

/** 职责：验证攻击替换效果的数值往返与 CUnitAttackMissile 的投射物委托、清除回落契约。 */
public class CUnitAttackReplacementEffectContractTest {

	@Test
	public void replacementCarriesProjectileValuesAndDelegatesOnAttack() {
		final List<CUnitAttackPreDamageListener> listeners = new ArrayList<>();
		final CUnitAttackReplacementEffect replacement = new CUnitAttackReplacementEffect(listeners,
				0.35f, "SearingArrowMissile.mdl", true, 1500);
		assertSame(listeners, replacement.getPreDamageListeners());
		assertEquals(0.35f, replacement.getProjectileArc());
		assertEquals("SearingArrowMissile.mdl", replacement.getProjectileArt());
		assertEquals(1500, replacement.getProjectileSpeed());
		assertTrue(replacement.isProjectileHomingEnabled());
		assertFalse(replacement.chargeResources(null));
		final CUnitAttackMissile attack = new CUnitAttackMissile(0f, 0f, CAttackType.NORMAL, 1f, 10, 1, 2, 0,
				500, 0f, true, EnumSet.of(CTargetType.GROUND), "sound", CWeaponType.MISSILE, 0.1f, "original.mdl",
				false, 800);
		assertNull(attack.getAttackReplacement());
		assertEquals("original.mdl", attack.getProjectileArt());
		attack.setAttackReplacement(replacement);
		assertSame(replacement, attack.getAttackReplacement());
		assertEquals("SearingArrowMissile.mdl", attack.getProjectileArt());
		assertEquals(1500, attack.getProjectileSpeed());
		assertEquals(0.35f, attack.getProjectileArc());
		assertTrue(attack.isProjectileHomingEnabled());
		attack.setAttackReplacement(null);
		assertEquals("original.mdl", attack.getProjectileArt());
		assertEquals(800, attack.getProjectileSpeed());
	}
}
