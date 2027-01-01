package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRace;

/** 职责：按四族给出只读命名策略端口，不持有仿真状态、不下命令。 */
public final class CMeleeAIRacePort {

	private static final int TICKS_PER_SECOND = 20;

	private final CRace race;
	private final String strategyId;
	private final int tier;
	private final int weight;
	private final int expandAtTicks;
	private final int expandAgainTicks;

	private CMeleeAIRacePort(final CRace race, final String strategyId, final int tier, final int weight,
			final int expandAtSeconds, final int expandAgainSeconds) {
		this.race = race;
		this.strategyId = strategyId;
		this.tier = tier;
		this.weight = weight;
		this.expandAtTicks = expandAtSeconds * TICKS_PER_SECOND;
		this.expandAgainTicks = expandAgainSeconds * TICKS_PER_SECOND;
	}

	public static CMeleeAIRacePort forRace(final CRace race) {
		final int ordinal = race.ordinal();
		if (ordinal == 0) {
			return new CMeleeAIRacePort(race, "rifles", 2, 26, 240, 660);
		} else if (ordinal == 1) {
			return new CMeleeAIRacePort(race, "raiders", 2, 24, 600, 900);
		} else if (ordinal == 2) {
			return new CMeleeAIRacePort(race, "fiends", 2, 22, 300, 720);
		} else if (ordinal == 3) {
			return new CMeleeAIRacePort(race, "lore", 2, 20, 150, 600);
		} else {
			return new CMeleeAIRacePort(race, "rifles", 2, 26, 240, 660);
		}
	}

	public CRace getRace() {
		return this.race;
	}

	public String getStrategyId() {
		return this.strategyId;
	}

	public int getTier() {
		return this.tier;
	}

	public int getWeight() {
		return this.weight;
	}

	public int getExpandAtTicks() {
		return this.expandAtTicks;
	}

	public int getExpandAgainTicks() {
		return this.expandAgainTicks;
	}
}
