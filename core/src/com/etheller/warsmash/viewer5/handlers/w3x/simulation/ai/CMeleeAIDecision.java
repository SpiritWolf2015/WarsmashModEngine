package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

/** 职责：给出三 pass 周期门与瞄准层级的只读决策分层，不持有仿真状态。 */
public final class CMeleeAIDecision {

	private static final int AREA_SPELL_MIN_TARGETS = 2;

	private final CMeleeAIDifficultyProfile profile;
	private final int targetingTier;

	public CMeleeAIDecision(final CMeleeAIDifficultyProfile profile) {
		this.profile = profile;
		final AIDifficulty difficulty = profile.getDifficulty();
		if (difficulty == AIDifficulty.NEWBIE) {
			this.targetingTier = 0;
		} else if (difficulty == AIDifficulty.INSANE) {
			this.targetingTier = 2;
		} else {
			this.targetingTier = 1;
		}
	}

	public CMeleeAIDifficultyProfile getProfile() {
		return this.profile;
	}

	public int getTargetingTier() {
		return this.targetingTier;
	}

	public int getAreaSpellMinTargets() {
		return AREA_SPELL_MIN_TARGETS;
	}

	public boolean shouldRunBuildPass(final int gameTurnTick) {
		return gameTurnTick % this.profile.getBuildPeriodTicks() == 0;
	}

	public boolean shouldRunArmyPass(final int gameTurnTick) {
		return gameTurnTick % this.profile.getArmyPeriodTicks() == 0;
	}

	public boolean shouldRunCastPass(final int gameTurnTick) {
		return gameTurnTick % this.profile.getCastPeriodTicks() == 0;
	}
}
