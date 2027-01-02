package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

import java.util.List;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.AbstractCAbilityBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.hero.CAbilityHero;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.mine.CAbilityGoldMine;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.queue.CAbilityQueue;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.upgrade.CAbilityUpgrade;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayer;

/** 职责：按 openwar3 中后期梯队处理主基地升级、开分矿、研发建筑、二英雄与二本兵。 */
public final class CMeleeAIMidGamePlanner {

	private static final int EXPANSION_COOLDOWN = 400;
	private static final int EXPANSION_DISTANCE = 2500;
	private static final int MAX_EXPANSIONS = 2;

	private final CMeleeAIBuildPlanner builder;
	private final CMeleeAIWorkerManager workers;
	private int pendingMineHandle = 0;
	private int pendingUntilTick = 0;
	private int expansions = 0;

	public CMeleeAIMidGamePlanner(final CMeleeAIBuildPlanner builder, final CMeleeAIWorkerManager workers) {
		this.builder = builder;
		this.workers = workers;
	}

	public void runMidGame(final CSimulation simulation, final List<CUnit> units, final int playerIndex,
			final CMeleeAIBuildOrder order, final CMeleeAICommandPort port, final int gameTurnTick) {
		if (simulation == null) {
			return;
		}
		final CUnit hall = this.workers.findTownHall(units, playerIndex, order);
		if (hall == null) {
			return;
		}
		runHeroSkills(simulation, units, playerIndex);
		runTierUpgrade(simulation, units, playerIndex, order, port, hall);
		runUpgradeBuilding(simulation, units, playerIndex, order, port, hall, gameTurnTick);
		runExpansion(simulation, units, playerIndex, order, port, hall, gameTurnTick);
		runSecondHeroAndAdvancedUnits(simulation, units, playerIndex, order, port, hall);
	}

	private void runHeroSkills(final CSimulation simulation, final List<CUnit> units, final int playerIndex) {
		for (final CUnit unit : units) {
			if (unit.isDead() || (unit.getPlayerIndex() != playerIndex)) {
				continue;
			}
			final CAbilityHero hero = findHeroAbility(unit);
			if ((hero != null) && (hero.getSkillPoints() > 0) && !hero.getSkillsAvailable().isEmpty()) {
				final War3ID skill = hero.getSkillsAvailable().iterator().next();
				hero.selectHeroSkill(simulation, unit, skill);
			}
		}
	}

	private CAbilityHero findHeroAbility(final CUnit unit) {
		for (final CAbility ability : unit.getAbilities()) {
			if (ability instanceof CAbilityHero) {
				return (CAbilityHero) ability;
			}
		}
		return null;
	}

	private void runTierUpgrade(final CSimulation simulation, final List<CUnit> units, final int playerIndex,
			final CMeleeAIBuildOrder order, final CMeleeAICommandPort port, final CUnit hall) {
		final War3ID nextTier;
		final int minGold;
		final int minLumber;
		final int minFood;
		if (order.getHall().equals(hall.getTypeId())) {
			nextTier = order.getTier2Hall();
			minGold = 325;
			minLumber = 120;
			minFood = 12;
		} else if (order.getTier2Hall().equals(hall.getTypeId())) {
			nextTier = order.getTier3Hall();
			minGold = 500;
			minLumber = 200;
			minFood = 24;
		} else {
			return;
		}
		final CPlayer player = simulation.getPlayer(playerIndex);
		if ((player.getGold() < minGold) || (player.getLumber() < minLumber)
				|| (player.getFoodUsed() < minFood) || this.builder.isQueueActive(hall)) {
			return;
		}
		final CAbilityUpgrade upgrade = findUpgradeAbility(hall, nextTier);
		if (upgrade != null) {
			port.issueImmediateOrder(hall, upgrade.getHandleId(), nextTier.getValue());
		}
	}

	private CAbilityUpgrade findUpgradeAbility(final CUnit hall, final War3ID nextTier) {
		for (final CAbility ability : hall.getAbilities()) {
			if ((ability instanceof CAbilityUpgrade)
					&& ((CAbilityUpgrade) ability).getUpgradesTo().contains(nextTier)) {
				return (CAbilityUpgrade) ability;
			}
		}
		return null;
	}

	private void runUpgradeBuilding(final CSimulation simulation, final List<CUnit> units, final int playerIndex,
			final CMeleeAIBuildOrder order, final CMeleeAICommandPort port, final CUnit hall, final int gameTurnTick) {
		if (this.builder.countUnits(units, playerIndex, order.getUpgradeBuilding()) > 0) {
			return;
		}
		final CPlayer player = simulation.getPlayer(playerIndex);
		final CUnitType unitType = simulation.getUnitData().getUnitType(order.getUpgradeBuilding());
		if ((unitType == null) || (player.getGold() < unitType.getGoldCost())
				|| (player.getLumber() < unitType.getLumberCost())) {
			return;
		}
		if (!order.getHall().equals(hall.getTypeId()) && !order.getTier2Hall().equals(hall.getTypeId())) {
			return;
		}
		final CUnit worker = this.builder.findBuilder(units, playerIndex, order.getUpgradeBuilding(), this.workers,
				hall);
		if (worker == null) {
			return;
		}
		final AbstractCAbilityBuild buildAbility = this.builder.findBuildAbility(worker, order.getUpgradeBuilding());
		final float[] site = this.builder.findSite(simulation, worker, unitType, hall);
		if ((buildAbility != null) && (site != null)) {
			port.issuePointOrder(worker, buildAbility.getHandleId(), order.getUpgradeBuilding().getValue(),
					site[0], site[1]);
		}
	}

	private void runExpansion(final CSimulation simulation, final List<CUnit> units, final int playerIndex,
			final CMeleeAIBuildOrder order, final CMeleeAICommandPort port, final CUnit hall, final int gameTurnTick) {
		countCompletedHalls(units, playerIndex, order, hall);
		if (this.expansions >= MAX_EXPANSIONS) {
			return;
		}
		if ((this.pendingMineHandle != 0) && (gameTurnTick < this.pendingUntilTick)) {
			return;
		}
		final CUnit mine = findExpansionMine(units, hall);
		if (mine == null) {
			return;
		}
		final CPlayer player = simulation.getPlayer(playerIndex);
		if ((player.getGold() < 385) || (player.getLumber() < 120)) {
			return;
		}
		final CUnitType hallType = simulation.getUnitData().getUnitType(order.getHall());
		if (hallType == null) {
			return;
		}
		final CUnit worker = this.builder.findBuilder(units, playerIndex, order.getHall(), this.workers, hall);
		if (worker == null) {
			return;
		}
		final AbstractCAbilityBuild buildAbility = this.builder.findBuildAbility(worker, order.getHall());
		final float[] site = this.builder.findSite(simulation, worker, hallType, mine.getX(), mine.getY());
		if ((buildAbility == null) || (site == null)) {
			return;
		}
		if (port.issuePointOrder(worker, buildAbility.getHandleId(), order.getHall().getValue(), site[0], site[1])) {
			this.pendingMineHandle = mine.getHandleId();
			this.pendingUntilTick = gameTurnTick + EXPANSION_COOLDOWN;
		}
	}

	private void countCompletedHalls(final List<CUnit> units, final int playerIndex, final CMeleeAIBuildOrder order,
			final CUnit mainHall) {
		int count = 0;
		for (final CUnit unit : units) {
			if (!unit.isDead() && (unit.getPlayerIndex() == playerIndex)
					&& this.workers.isTownHall(unit, order) && !unit.isConstructingOrUpgrading()
					&& (unit.distanceSquaredNoCollision(mainHall.getX(), mainHall.getY()) > EXPANSION_DISTANCE
							* EXPANSION_DISTANCE)) {
				count++;
			}
		}
		this.expansions = count;
	}

	private CUnit findExpansionMine(final List<CUnit> units, final CUnit hall) {
		CUnit nearest = null;
		double best = Double.MAX_VALUE;
		for (final CUnit candidate : units) {
			if (candidate.isDead() || !this.workers.hasGoldMine(candidate)) {
				continue;
			}
			double gold = 0;
			for (final CAbility ability : candidate.getAbilities()) {
				if (ability instanceof CAbilityGoldMine) {
					gold = ((CAbilityGoldMine) ability).getGold();
					break;
				}
			}
			final double distance = hall.distanceSquaredNoCollision(candidate.getX(), candidate.getY());
			if ((gold > 0) && (distance > EXPANSION_DISTANCE * EXPANSION_DISTANCE) && (distance < best)) {
				best = distance;
				nearest = candidate;
			}
		}
		return nearest;
	}

	private void runSecondHeroAndAdvancedUnits(final CSimulation simulation, final List<CUnit> units,
			final int playerIndex, final CMeleeAIBuildOrder order, final CMeleeAICommandPort port, final CUnit hall) {
		final CPlayer player = simulation.getPlayer(playerIndex);
		final int heroes = countHeroes(units, playerIndex);
		final CUnit altar = this.workers.findBuilding(units, playerIndex, order.getAltar());
		if ((altar != null) && (heroes < 2) && (player.getGold() >= 1000) && (player.getLumber() >= 150)
				&& !this.builder.isQueueActive(altar)) {
			final CAbilityQueue queue = this.builder.findQueueAbility(altar, order.getSecondHero());
			if (queue != null) {
				port.issueImmediateOrder(altar, queue.getHandleId(), order.getSecondHero().getValue());
			}
		}
		final CUnit barracks = this.workers.findBuilding(units, playerIndex, order.getBarracks());
		if ((barracks != null) && !order.getHall().equals(hall.getTypeId()) && (player.getGold() >= 800)
				&& (player.getFoodUsed() + 3 <= player.getFoodCap()) && !this.builder.isQueueActive(barracks)) {
			final CAbilityQueue queue = this.builder.findQueueAbility(barracks, order.getAdvancedSoldier());
			if (queue != null) {
				port.issueImmediateOrder(barracks, queue.getHandleId(), order.getAdvancedSoldier().getValue());
			}
		}
	}

	private int countHeroes(final List<CUnit> units, final int playerIndex) {
		int count = 0;
		for (final CUnit unit : units) {
			if (!unit.isDead() && (unit.getPlayerIndex() == playerIndex) && unit.getUnitType().isHero()) {
				count++;
			}
		}
		return count;
	}
}
