package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.types.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitTypeRequirement;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;

import org.junit.jupiter.api.Test;

/** 职责：验证能力模板等级数据的字段往返与需求列表可变性。 */
public class AbilityBuilderLevelDataContractTest {

	@Test
	public void constructorExposesEveryFieldAndInheritedTargets() {
		final EnumSet<CTargetType> targets = EnumSet.of(CTargetType.GROUND, CTargetType.AIR);
		final List<War3ID> buffs = new ArrayList<>();
		buffs.add(War3ID.fromString("B000"));
		final List<War3ID> effects = new ArrayList<>();
		final List<String> data = new ArrayList<>();
		data.add("token");
		final List<CUnitTypeRequirement> requirements = new ArrayList<>();
		final CAbilityTypeAbilityBuilderLevelData levelData = new CAbilityTypeAbilityBuilderLevelData(targets, 1f, 2f,
				3f, 4f, 5f, 6f, buffs, effects, 7, data, War3ID.fromString("hfoo"), requirements);
		assertEquals(1f, levelData.getArea(), 0.0001f);
		assertEquals(2f, levelData.getCastRange(), 0.0001f);
		assertEquals(3f, levelData.getCastTime(), 0.0001f);
		assertEquals(4f, levelData.getCooldown(), 0.0001f);
		assertEquals(5f, levelData.getDurationHero(), 0.0001f);
		assertEquals(6f, levelData.getDurationNormal(), 0.0001f);
		assertSame(buffs, levelData.getBuffs());
		assertSame(effects, levelData.getEffects());
		assertEquals(7, levelData.getManaCost());
		assertSame(data, levelData.getData());
		assertEquals(War3ID.fromString("hfoo"), levelData.getUnitId());
		assertSame(requirements, levelData.getRequirements());
		assertSame(targets, levelData.getTargetsAllowed());
	}

	@Test
	public void requirementsCanBeReplaced() {
		final CAbilityTypeAbilityBuilderLevelData levelData = new CAbilityTypeAbilityBuilderLevelData(
				EnumSet.noneOf(CTargetType.class), 0f, 0f, 0f, 0f, 0f, 0f, new ArrayList<>(), new ArrayList<>(), 0,
				new ArrayList<>(), War3ID.NONE, new ArrayList<>());
		assertTrue(levelData.getRequirements().isEmpty());
		final List<CUnitTypeRequirement> replacement = new ArrayList<>();
		levelData.setRequirements(replacement);
		assertSame(replacement, levelData.getRequirements());
	}
}
