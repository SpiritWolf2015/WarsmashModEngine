package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 职责：验证三档难度档位的分布形态、20 Hz 周期换算与确定性。 */
public class CMeleeAIDifficultyProfileContractTest {

	@Test
	public void newbieKeepsScriptSideLimits() {
		final CMeleeAIDifficultyProfile profile = new CMeleeAIDifficultyProfile(AIDifficulty.NEWBIE);
		assertEquals(AIDifficulty.NEWBIE, profile.getDifficulty());
		assertEquals(1, profile.getMaxUpgradeRank());
		assertEquals(1, profile.getMaxHeroCount());
		assertEquals(1200, profile.getBuildPeriodTicks());
		assertEquals(4800, profile.getDefendDelayTicks());
		assertFalse(profile.isBypassFog());
		assertEquals(1, profile.getHarvestBonus());
		assertEquals(20, profile.getArmyPeriodTicks());
		assertEquals(10, profile.getCastPeriodTicks());
	}

	@Test
	public void insaneKeepsEngineSideFlags() {
		final CMeleeAIDifficultyProfile profile = new CMeleeAIDifficultyProfile(AIDifficulty.INSANE);
		assertEquals(AIDifficulty.INSANE, profile.getDifficulty());
		assertEquals(3, profile.getMaxUpgradeRank());
		assertEquals(3, profile.getMaxHeroCount());
		assertEquals(40, profile.getBuildPeriodTicks());
		assertTrue(profile.isBypassFog());
		assertEquals(2, profile.getHarvestBonus());
		assertEquals(40, profile.getDefendDelayTicks());
	}

	@Test
	public void normalIsTheAbsenceOfBoth() {
		final CMeleeAIDifficultyProfile profile = new CMeleeAIDifficultyProfile(AIDifficulty.NORMAL);
		assertEquals(AIDifficulty.NORMAL, profile.getDifficulty());
		assertEquals(3, profile.getMaxUpgradeRank());
		assertEquals(3, profile.getMaxHeroCount());
		assertEquals(40, profile.getBuildPeriodTicks());
		assertFalse(profile.isBypassFog());
		assertEquals(1, profile.getHarvestBonus());
		assertEquals(40, profile.getDefendDelayTicks());
	}

	@Test
	public void nullDifficultyFallsBackToNormal() {
		final CMeleeAIDifficultyProfile profile = new CMeleeAIDifficultyProfile(null);
		assertEquals(AIDifficulty.NORMAL, profile.getDifficulty());
		assertEquals(40, profile.getBuildPeriodTicks());
		assertEquals(20, profile.getArmyPeriodTicks());
		assertEquals(10, profile.getCastPeriodTicks());
	}

	@Test
	public void sameRungProducesSameProfileValues() {
		final CMeleeAIDifficultyProfile first = new CMeleeAIDifficultyProfile(AIDifficulty.INSANE);
		final CMeleeAIDifficultyProfile second = new CMeleeAIDifficultyProfile(AIDifficulty.INSANE);
		assertEquals(first.getBuildPeriodTicks(), second.getBuildPeriodTicks());
		assertEquals(first.getArmyPeriodTicks(), second.getArmyPeriodTicks());
		assertEquals(first.getCastPeriodTicks(), second.getCastPeriodTicks());
		assertEquals(first.getMaxUpgradeRank(), second.getMaxUpgradeRank());
		assertEquals(first.getMaxHeroCount(), second.getMaxHeroCount());
		assertEquals(first.getDefendDelayTicks(), second.getDefendDelayTicks());
		assertEquals(first.getHarvestBonus(), second.getHarvestBonus());
	}
}
