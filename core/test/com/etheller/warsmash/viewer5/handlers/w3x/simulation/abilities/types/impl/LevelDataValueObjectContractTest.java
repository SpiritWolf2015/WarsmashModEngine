package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.EnumSet;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;

import org.junit.jupiter.api.Test;

/** 职责：验证技能等级数据值对象的构造字段、目标集合与访问器。 */
public class LevelDataValueObjectContractTest {

	private static EnumSet<CTargetType> targets() {
		return EnumSet.of(CTargetType.AIR, CTargetType.GROUND);
	}

	@Test
	public void simpleLevelDataKeepConstructorFields() {
		assertEquals(2.5f, new CAbilityTypeChannelTestLevelData(targets(), 2.5f).getArtDuration(), 0.0001f);
		assertEquals(300f, new CAbilityTypeDropLevelData(targets(), 300f).getCastRange(), 0.0001f);
		assertEquals(450f, new CAbilityTypeCarrionSwarmDummyLevelData(targets(), 450f).getCastRange(), 0.0001f);
		assertEquals(12, new CAbilityTypeItemAttackBonusLevelData(targets(), 12).getDamageBonus());
		assertEquals(7, new CAbilityTypeItemDefenseBonusLevelData(targets(), 7).getDefenseBonus());
		assertEquals(150, new CAbilityTypeItemLifeBonusLevelData(targets(), 150).getLifeBonus());
	}

	@Test
	public void targetSetAndSpellBaseFieldsRoundTrip() {
		final EnumSet<CTargetType> targets = targets();
		final CAbilityTypeColdArrowsLevelData coldArrows = new CAbilityTypeColdArrowsLevelData(targets, 25f, 10);
		assertSame(targets, coldArrows.getTargetsAllowed());
		assertEquals(25f, coldArrows.getDamage());
		assertEquals(10, coldArrows.getManaCost());
		final CAbilitySpellBaseTypeLevelData spell = new CAbilitySpellBaseTypeLevelData(targets, 50, 600f, 8f, 0.5f);
		assertEquals(50, spell.getManaCost());
		assertEquals(600f, spell.getCastRange(), 0.0001f);
		assertEquals(8f, spell.getCooldown(), 0.0001f);
		assertEquals(0.5f, spell.getCastingTime(), 0.0001f);
		assertSame(targets, spell.getTargetsAllowed());
	}

	@Test
	public void blizzardLevelDataKeepSetterValues() {
		final CAbilityTypeBlizzardLevelData data = new CAbilityTypeBlizzardLevelData(targets(), 100, 700f, 10f, 1f,
				com.etheller.warsmash.util.War3ID.fromString("hfoo"), 3,
				com.etheller.warsmash.util.War3ID.fromString("B000"), 5f, 200f);
		assertEquals(3, data.getSummonUnitCount());
		assertEquals(5f, data.getDuration(), 0.0001f);
		assertEquals(200f, data.getAreaOfEffect(), 0.0001f);
		data.setSummonUnitCount(4);
		data.setDuration(6f);
		data.setAreaOfEffect(250f);
		assertEquals(4, data.getSummonUnitCount());
		assertEquals(6f, data.getDuration(), 0.0001f);
		assertEquals(250f, data.getAreaOfEffect(), 0.0001f);
		assertEquals(com.etheller.warsmash.util.War3ID.fromString("hfoo"), data.getSummonUnitId());
		data.setSummonUnitId(com.etheller.warsmash.util.War3ID.fromString("hpea"));
		assertEquals(com.etheller.warsmash.util.War3ID.fromString("hpea"), data.getSummonUnitId());
	}
}
