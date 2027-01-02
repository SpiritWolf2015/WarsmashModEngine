package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

import com.etheller.warsmash.util.War3ID;

/** 职责：按 openwar3 src/ai/ids.ts 的 War3 原始 fourcc 给出四族开局发展梯队。 */
public final class CMeleeAIBuildOrder {

	private final int raceId;
	private final War3ID worker;
	private final War3ID hall;
	private final War3ID barracks;
	private final War3ID altar;
	private final War3ID supply;
	private final War3ID hero;
	private final War3ID soldier;
	private final int goldWorkers;
	private final int workerTarget;
	private final int soldierTarget;

	private CMeleeAIBuildOrder(final int raceId, final String worker, final String hall, final String barracks,
			final String altar, final String supply, final String hero, final String soldier, final int goldWorkers,
			final int workerTarget, final int soldierTarget) {
		this.raceId = raceId;
		this.worker = War3ID.fromString(worker);
		this.hall = War3ID.fromString(hall);
		this.barracks = War3ID.fromString(barracks);
		this.altar = War3ID.fromString(altar);
		this.supply = War3ID.fromString(supply);
		this.hero = War3ID.fromString(hero);
		this.soldier = War3ID.fromString(soldier);
		this.goldWorkers = goldWorkers;
		this.workerTarget = workerTarget;
		this.soldierTarget = soldierTarget;
	}

	public static CMeleeAIBuildOrder forRace(final int raceId) {
		if (raceId == 2) {
			return new CMeleeAIBuildOrder(raceId, "opeo", "ogre", "obar", "oalt", "otrb", "Obla", "ogru", 5, 8, 8);
		} else if (raceId == 3) {
			return new CMeleeAIBuildOrder(raceId, "uaco", "unec", "usep", "uaod", "uzig", "Udea", "ugho", 5, 8, 8);
		} else if (raceId == 4) {
			return new CMeleeAIBuildOrder(raceId, "ewsp", "etol", "edob", "eate", "emow", "Edem", "earc", 5, 8, 8);
		}
		return new CMeleeAIBuildOrder(1, "hpea", "htow", "hbar", "halt", "hhou", "Hpal", "hfoo", 5, 8, 8);
	}

	public int getRaceId() {
		return this.raceId;
	}

	public War3ID getWorker() {
		return this.worker;
	}

	public War3ID getHall() {
		return this.hall;
	}

	public War3ID getBarracks() {
		return this.barracks;
	}

	public War3ID getAltar() {
		return this.altar;
	}

	public War3ID getSupply() {
		return this.supply;
	}

	public War3ID getHero() {
		return this.hero;
	}

	public War3ID getSoldier() {
		return this.soldier;
	}

	public int getGoldWorkers() {
		return this.goldWorkers;
	}

	public int getWorkerTarget() {
		return this.workerTarget;
	}

	public int getSoldierTarget() {
		return this.soldierTarget;
	}
}
