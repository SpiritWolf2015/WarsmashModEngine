package com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;

import org.junit.jupiter.api.Test;

/** 职责：验证战斗包小枚举的解析别名、字段映射、名称转换与句柄序号。 */
public class CombatEnumsContractTest {

	@Test
	public void weaponTypeParsesCaseInsensitivelyAndDetectsGroundAttacks() {
		assertSame(CWeaponType.NORMAL, CWeaponType.parseWeaponType("normal"));
		assertSame(CWeaponType.MISSILE, CWeaponType.parseWeaponType("MISSILE"));
		assertSame(CDamageType.UNKNOWN, CWeaponType.NONE.getDamageType());
		assertSame(CDamageType.NORMAL, CWeaponType.ARTILLERY.getDamageType());
		assertTrue(CWeaponType.ARTILLERY.isAttackGroundSupported());
		assertTrue(CWeaponType.ALINE.isAttackGroundSupported());
		assertFalse(CWeaponType.NORMAL.isAttackGroundSupported());
		assertFalse(CWeaponType.MISSILE.isAttackGroundSupported());
		assertEquals(CWeaponType.MSPLASH.ordinal(), CWeaponType.MSPLASH.getHandleId());
	}

	@Test
	public void weaponTypeRangedFlagIsMutable() {
		final CWeaponType type = CWeaponType.MSPLASH;
		assertFalse(type.isRanged());
		type.setRanged(true);
		assertTrue(type.isRanged());
		type.setRanged(false);
		assertFalse(type.isRanged());
	}

	@Test
	public void attackTypeParsesSiegeAliasAndExposesCodeKeys() {
		assertSame(CAttackType.SIEGE, CAttackType.parseAttackType("SEIGE"));
		assertSame(CAttackType.PIERCE, CAttackType.parseAttackType("pierce"));
		assertEquals("Normal", CAttackType.NORMAL.getCodeKey());
		assertEquals("Hero", CAttackType.HERO.getDamageKey());
		assertEquals("MELEE", CAttackType.NORMAL.nameForJass());
		assertEquals("NORMAL", CAttackType.SPELLS.nameForJass());
		assertEquals("CHAOS", CAttackType.CHAOS.nameForJass());
		assertEquals(8, CAttackType.VALUES.length);
		assertEquals(CAttackType.HERO.ordinal(), CAttackType.HERO.getHandleId());
	}

	@Test
	public void regenAndDefenseTypesParseOrFallBack() {
		assertSame(CRegenType.BLIGHT, CRegenType.parseRegenType("blight"));
		assertSame(CRegenType.NONE, CRegenType.parseRegenType("notARegenType"));
		assertSame(CDefenseType.LARGE, CDefenseType.parseDefenseType("large"));
		assertEquals(CDefenseType.values().length, CDefenseType.VALUES.length);
		assertEquals("Normal", CDefenseType.NORMAL.getCodeKey());
		assertEquals(CDefenseType.HERO.ordinal(), CDefenseType.HERO.getHandleId());
	}

	@Test
	public void upgradeClassParsesKnownTokens() {
		assertSame(CUpgradeClass.ARMOR, CUpgradeClass.parseUpgradeClass("armor"));
		assertSame(CUpgradeClass.CASTER, CUpgradeClass.parseUpgradeClass("CASTER"));
		assertNull(CUpgradeClass.parseUpgradeClass("notAClass"));
	}
}
