package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 职责：验证三 pass 周期门、瞄准层级与 AoE 门槛的确定性。 */
public class CMeleeAIDecisionContractTest {

	@Test
	public void normalDecisionUsesThreePeriodGates() {
		final CMeleeAIDifficultyProfile profile = new CMeleeAIDifficultyProfile(AIDifficulty.NORMAL);
		final CMeleeAIDecision decision = new CMeleeAIDecision(profile);
		assertSame(profile, decision.getProfile());
		assertEquals(1, decision.getTargetingTier());
		assertEquals(2, decision.getAreaSpellMinTargets());
		assertTrue(decision.shouldRunCastPass(10));
		assertFalse(decision.shouldRunCastPass(11));
		assertTrue(decision.shouldRunArmyPass(20));
		assertFalse(decision.shouldRunArmyPass(21));
		assertTrue(decision.shouldRunBuildPass(40));
		assertFalse(decision.shouldRunBuildPass(41));
		assertTrue(decision.shouldRunCastPass(40));
		assertTrue(decision.shouldRunArmyPass(40));
	}

	@Test
	public void newbieDecisionUsesSlowBuildGate() {
		final CMeleeAIDifficultyProfile profile = new CMeleeAIDifficultyProfile(AIDifficulty.NEWBIE);
		final CMeleeAIDecision decision = new CMeleeAIDecision(profile);
		assertEquals(0, decision.getTargetingTier());
		assertEquals(1200, decision.getProfile().getBuildPeriodTicks());
		assertTrue(decision.shouldRunBuildPass(1200));
		assertFalse(decision.shouldRunBuildPass(40));
		assertTrue(decision.shouldRunCastPass(10));
	}

	@Test
	public void insaneDecisionUsesExpertTier() {
		final CMeleeAIDifficultyProfile profile = new CMeleeAIDifficultyProfile(AIDifficulty.INSANE);
		final CMeleeAIDecision decision = new CMeleeAIDecision(profile);
		assertEquals(2, decision.getTargetingTier());
		assertEquals(40, decision.getProfile().getBuildPeriodTicks());
		assertTrue(decision.shouldRunCastPass(30));
		assertFalse(decision.shouldRunCastPass(31));
	}

	@Test
	public void gatesAreDeterministicAcrossInstances() {
		final CMeleeAIDifficultyProfile profile = new CMeleeAIDifficultyProfile(AIDifficulty.NORMAL);
		final CMeleeAIDecision first = new CMeleeAIDecision(profile);
		final CMeleeAIDecision second = new CMeleeAIDecision(profile);
		for (int tick = 0; tick < 120; tick++) {
			assertEquals(first.shouldRunBuildPass(tick), second.shouldRunBuildPass(tick));
			assertEquals(first.shouldRunArmyPass(tick), second.shouldRunArmyPass(tick));
			assertEquals(first.shouldRunCastPass(tick), second.shouldRunCastPass(tick));
		}
	}
}
