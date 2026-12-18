package com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;

import org.junit.jupiter.api.Test;

/** 职责：验证 JASS 触发枚举的 VALUES 数组、句柄序号与按 ID/掩码分派的固定结果。 */
public class TriggerEnumValuesContractTest {

	@Test
	public void valuesArraysMatchDeclaredOrdinals() {
		assertEquals(CBlendMode.values().length, CBlendMode.VALUES.length);
		assertEquals(CCameraField.values().length, CCameraField.VALUES.length);
		assertEquals(CDamageType.values().length, CDamageType.VALUES.length);
		assertEquals(CEffectType.values().length, CEffectType.VALUES.length);
		assertEquals(CFogState.values().length, CFogState.VALUES.length);
		assertEquals(CGameSpeed.values().length, CGameSpeed.VALUES.length);
		assertEquals(CGameType.values().length, CGameType.VALUES.length);
		assertEquals(CMapDensity.values().length, CMapDensity.VALUES.length);
		assertEquals(CMapDifficulty.values().length, CMapDifficulty.VALUES.length);
		assertEquals(CPathingTypeJass.values().length, CPathingTypeJass.VALUES.length);
		assertEquals(CPlayerSlotState.values().length, CPlayerSlotState.VALUES.length);
		assertEquals(CRarityControl.values().length, CRarityControl.VALUES.length);
		assertEquals(CSoundType.values().length, CSoundType.VALUES.length);
		assertEquals(CSoundVolumeGroup.values().length, CSoundVolumeGroup.VALUES.length);
		assertEquals(CTexMapFlags.values().length, CTexMapFlags.VALUES.length);
		assertEquals(CVersion.values().length, CVersion.VALUES.length);
		assertEquals(CWeaponSoundTypeJass.values().length, CWeaponSoundTypeJass.VALUES.length);
		assertEquals(7, CAttackTypeJass.VALUES.length);
		assertSame(CAttackType.SPELLS, CAttackTypeJass.VALUES[0]);
	}

	@Test
	public void handleIdsFollowOrdinalOrBitId() {
		assertEquals(CDamageType.UNIVERSAL.ordinal(), CDamageType.UNIVERSAL.getHandleId());
		assertEquals(CCameraField.NEARZ.ordinal(), CCameraField.NEARZ.getHandleId());
		assertEquals(CSoundVolumeGroup.MUSIC.ordinal(), CSoundVolumeGroup.MUSIC.getHandleId());
		assertEquals(CWeaponSoundTypeJass.ROCK_HEAVY_BASH.ordinal(),
				CWeaponSoundTypeJass.ROCK_HEAVY_BASH.getHandleId());
		assertEquals(CGameSpeed.FASTEST.ordinal(), CGameSpeed.FASTEST.getHandleId());
		assertEquals(CPlayerSlotState.LEFT.ordinal(), CPlayerSlotState.LEFT.getHandleId());
		assertEquals(1 << CGameType.FOUR_TEAM_PLAY.ordinal(), CGameType.FOUR_TEAM_PLAY.getId());
		assertEquals(1 << CFogState.VISIBLE.ordinal(), CFogState.VISIBLE.getHandleId());
	}

	@Test
	public void fogStateDispatchUsesMaskAndBitId() {
		assertSame(CFogState.VISIBLE, CFogState.getByMask((byte) 0));
		assertSame(CFogState.FOGGED, CFogState.getByMask((byte) 1));
		assertSame(CFogState.MASKED, CFogState.getByMask((byte) -1));
		assertEquals(127, CFogState.FOGGED.getMask());
		assertEquals(-1, CFogState.MASKED.getMask());
		assertSame(CFogState.VISIBLE, CFogState.getById(4));
		assertSame(CFogState.FOGGED, CFogState.getById(2));
		assertNull(CFogState.getById(99));
	}

	@Test
	public void gameTypeDispatchAndSoundKeysAreStable() {
		assertSame(CGameType.MELEE, CGameType.getById(1));
		assertSame(CGameType.USE_MAP_SETTINGS, CGameType.getById(4));
		assertNull(CGameType.getById(999));
		assertEquals("MetalLightChop", CWeaponSoundTypeJass.METAL_LIGHT_CHOP.getSoundKey());
		assertEquals("RockHeavyBash", CWeaponSoundTypeJass.ROCK_HEAVY_BASH.getSoundKey());
		assertNull(CWeaponSoundTypeJass.WHOKNOWS.getSoundKey());
	}
}
