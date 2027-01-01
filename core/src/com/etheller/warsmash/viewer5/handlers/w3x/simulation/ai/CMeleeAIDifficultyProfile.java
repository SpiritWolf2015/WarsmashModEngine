package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

/** 职责：按三档难度给出只读决策档位，不持有仿真状态。 */
public final class CMeleeAIDifficultyProfile {

	private static final int TICKS_PER_SECOND = 20;
	private static final int CAST_PERIOD_TICKS = 10;
	private static final int ARMY_PERIOD_TICKS = 20;
	private static final int BUILD_PERIOD_TICKS = 40;
	private static final int NEWBIE_BUILD_PERIOD_TICKS = 60 * TICKS_PER_SECOND;
	private static final int NEWBIE_DEFEND_DELAY_TICKS = 240 * TICKS_PER_SECOND;
	private static final int NORMAL_DEFEND_DELAY_TICKS = 2 * TICKS_PER_SECOND;

	private final AIDifficulty difficulty;
	private final int buildPeriodTicks;
	private final int armyPeriodTicks;
	private final int castPeriodTicks;
	private final int maxUpgradeRank;
	private final int maxHeroCount;
	private final int defendDelayTicks;
	private final boolean bypassFog;
	private final int harvestBonus;

	public CMeleeAIDifficultyProfile(final AIDifficulty difficulty) {
		this.difficulty = (difficulty == null) ? AIDifficulty.NORMAL : difficulty;
		this.castPeriodTicks = CAST_PERIOD_TICKS;
		this.armyPeriodTicks = ARMY_PERIOD_TICKS;
		if (this.difficulty == AIDifficulty.NEWBIE) {
			this.buildPeriodTicks = NEWBIE_BUILD_PERIOD_TICKS;
			this.maxUpgradeRank = 1;
			this.maxHeroCount = 1;
			this.defendDelayTicks = NEWBIE_DEFEND_DELAY_TICKS;
			this.bypassFog = false;
			this.harvestBonus = 1;
		} else if (this.difficulty == AIDifficulty.INSANE) {
			this.buildPeriodTicks = BUILD_PERIOD_TICKS;
			this.maxUpgradeRank = 3;
			this.maxHeroCount = 3;
			this.defendDelayTicks = NORMAL_DEFEND_DELAY_TICKS;
			this.bypassFog = true;
			this.harvestBonus = 2;
		} else {
			this.buildPeriodTicks = BUILD_PERIOD_TICKS;
			this.maxUpgradeRank = 3;
			this.maxHeroCount = 3;
			this.defendDelayTicks = NORMAL_DEFEND_DELAY_TICKS;
			this.bypassFog = false;
			this.harvestBonus = 1;
		}
	}

	public AIDifficulty getDifficulty() {
		return this.difficulty;
	}

	public int getBuildPeriodTicks() {
		return this.buildPeriodTicks;
	}

	public int getArmyPeriodTicks() {
		return this.armyPeriodTicks;
	}

	public int getCastPeriodTicks() {
		return this.castPeriodTicks;
	}

	public int getMaxUpgradeRank() {
		return this.maxUpgradeRank;
	}

	public int getMaxHeroCount() {
		return this.maxHeroCount;
	}

	public int getDefendDelayTicks() {
		return this.defendDelayTicks;
	}

	public boolean isBypassFog() {
		return this.bypassFog;
	}

	public int getHarvestBonus() {
		return this.harvestBonus;
	}
}
