package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

import com.etheller.warsmash.util.War3ID;

/** 职责：按 openwar3 src/ai/ids.ts 的 War3 原始 fourcc 给出四族开局与中后期梯队。 */
public final class CMeleeAIBuildOrder {

	private final int raceId;
	private final War3ID worker;
	private final War3ID hall;
	private final War3ID tier2Hall;
	private final War3ID tier3Hall;
	private final War3ID barracks;
	private final War3ID altar;
	private final War3ID supply;
	private final War3ID hero;
	private final War3ID secondHero;
	private final War3ID soldier;
	private final War3ID advancedSoldier;
	private final War3ID upgradeBuilding;
	private final int goldWorkers;
	private final int workerTarget;
	private final int soldierTarget;
	private final int maxSupply;

	private CMeleeAIBuildOrder(final int raceId, final String worker, final String hall, final String tier2Hall,
			final String tier3Hall, final String barracks, final String altar, final String supply, final String hero,
			final String secondHero, final String soldier, final String advancedSoldier, final String upgradeBuilding,
			final int goldWorkers, final int workerTarget, final int soldierTarget, final int maxSupply) {
		this.raceId = raceId;
		this.worker = War3ID.fromString(worker);
		this.hall = War3ID.fromString(hall);
		this.tier2Hall = War3ID.fromString(tier2Hall);
		this.tier3Hall = War3ID.fromString(tier3Hall);
		this.barracks = War3ID.fromString(barracks);
		this.altar = War3ID.fromString(altar);
		this.supply = War3ID.fromString(supply);
		this.hero = War3ID.fromString(hero);
		this.secondHero = War3ID.fromString(secondHero);
		this.soldier = War3ID.fromString(soldier);
		this.advancedSoldier = War3ID.fromString(advancedSoldier);
		this.upgradeBuilding = War3ID.fromString(upgradeBuilding);
		this.goldWorkers = goldWorkers;
		this.workerTarget = workerTarget;
		this.soldierTarget = soldierTarget;
		this.maxSupply = maxSupply;
	}

	public static CMeleeAIBuildOrder forRace(final int raceId) {
		final String[] core;
		final String[] extra;
		if (raceId == 2) {
			core = new String[] { "opeo", "ogre", "ostr", "ofrt", "obar", "oalt" };
			extra = new String[] { "otrb", "Obla", "Ofar", "ogru", "orai", "ofor" };
		} else if (raceId == 3) {
			core = new String[] { "uaco", "unec", "unp1", "unp2", "usep", "uaod" };
			extra = new String[] { "uzig", "Udea", "Ulic", "ugho", "ucry", "ugrv" };
		} else if (raceId == 4) {
			core = new String[] { "ewsp", "etol", "etoa", "etoe", "edob", "eate" };
			extra = new String[] { "emow", "Edem", "Ekee", "earc", "esen", "eaoe" };
		} else {
			core = new String[] { "hpea", "htow", "hkee", "hcas", "hbar", "halt" };
			extra = new String[] { "hhou", "Hpal", "Hamg", "hfoo", "hrif", "hbla" };
		}
		return new CMeleeAIBuildOrder(raceId, core[0], core[1], core[2], core[3], core[4], core[5], extra[0],
				extra[1], extra[2], extra[3], extra[4], extra[5], 5, 10, 14, 8);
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

	public War3ID getTier2Hall() {
		return this.tier2Hall;
	}

	public War3ID getTier3Hall() {
		return this.tier3Hall;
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

	public War3ID getSecondHero() {
		return this.secondHero;
	}

	public War3ID getSoldier() {
		return this.soldier;
	}

	public War3ID getAdvancedSoldier() {
		return this.advancedSoldier;
	}

	public War3ID getUpgradeBuilding() {
		return this.upgradeBuilding;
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

	public int getMaxSupply() {
		return this.maxSupply;
	}
}
