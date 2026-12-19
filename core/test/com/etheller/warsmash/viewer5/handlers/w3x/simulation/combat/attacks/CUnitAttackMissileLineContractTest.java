package com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CWeaponType;

import org.junit.jupiter.api.Test;

/** 职责：验证线性溅射导弹攻击的溅射字段往返与拷贝等价性。 */
public class CUnitAttackMissileLineContractTest {

	private static CUnitAttackMissileLine attack() {
		return new CUnitAttackMissileLine(0.1f, 0.2f, CAttackType.NORMAL, 1.5f, 10, 2, 3, 4, 500, 0.5f, true,
				EnumSet.of(CTargetType.GROUND), "sound", CWeaponType.MISSILE, 0.3f, "art", true, 900, 2.5f, 3.5f);
	}

	@Test
	public void spillFieldsRoundTrip() {
		final CUnitAttackMissileLine attack = attack();
		assertEquals(2.5f, attack.getDamageSpillDistance(), 0.0001f);
		assertEquals(3.5f, attack.getDamageSpillRadius(), 0.0001f);
		attack.setDamageSpillDistance(4.5f);
		attack.setDamageSpillRadius(5.5f);
		assertEquals(4.5f, attack.getDamageSpillDistance(), 0.0001f);
		assertEquals(5.5f, attack.getDamageSpillRadius(), 0.0001f);
		assertEquals(10, attack.getDamageBase());
		assertEquals(500, attack.getRange());
		assertTrue(attack.isProjectileHomingEnabled());
	}

	@Test
	public void copyKeepsSpillFieldsAndIndependentState() {
		final CUnitAttackMissileLine original = attack();
		final CUnitAttackMissileLine copy = (CUnitAttackMissileLine) original.copy();
		assertNotNull(copy);
		assertFalse(copy == original);
		assertEquals(2.5f, copy.getDamageSpillDistance(), 0.0001f);
		assertEquals(3.5f, copy.getDamageSpillRadius(), 0.0001f);
		assertEquals(900, copy.getProjectileSpeed());
		copy.setDamageSpillDistance(9f);
		assertEquals(2.5f, original.getDamageSpillDistance(), 0.0001f);
	}
}
