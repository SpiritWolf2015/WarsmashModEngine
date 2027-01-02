package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

import java.util.List;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.harvest.CAbilityHarvest;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.mine.CAbilityGoldMine;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorMove;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.ResourceType;

/** 职责：按 openwar3 harvestGold / harvestWood 的规划形态分配农民采金与伐木，不打断既有采集循环。 */
public final class CMeleeAIWorkerManager {

	private static final int MIN_WOOD_WORKERS = 2;
	private static final int MIN_GOLD_BEFORE_WOOD = 3;

	public CAbilityHarvest findHarvestAbility(final CUnit unit) {
		for (final CAbility ability : unit.getAbilities()) {
			if (ability instanceof CAbilityHarvest) {
				return (CAbilityHarvest) ability;
			}
		}
		return null;
	}

	public boolean isGoldWorker(final CAbilityHarvest harvest) {
		if (harvest.getCarriedResourceType() == ResourceType.GOLD) {
			return true;
		}
		final CWidget target = harvest.getLastHarvestTarget();
		return (target instanceof CUnit) && hasGoldMine((CUnit) target);
	}

	public boolean isWoodWorker(final CAbilityHarvest harvest) {
		if (harvest.getCarriedResourceType() == ResourceType.LUMBER) {
			return true;
		}
		return harvest.getLastHarvestTarget() instanceof CDestructable;
	}

	public boolean isIdleWorker(final CAbilityHarvest harvest) {
		return (harvest.getLastHarvestTarget() == null) && (harvest.getCarriedResourceAmount() == 0);
	}

	public boolean isFreeWorker(final CUnit unit) {
		if (unit.isHidden() || unit.isPaused()) {
			return false;
		}
		if ((unit.getCurrentBehavior() != null)
				&& (unit.getCurrentBehavior().getClass().getSimpleName().contains("Build")
						|| unit.getCurrentBehavior().getClass().getSimpleName().contains("Repair"))) {
			return false;
		}
		if (unit.getCurrentBehavior() instanceof CBehaviorMove) {
			final int highlight = unit.getCurrentBehavior().getHighlightOrderId();
			if ((highlight == OrderIds.orcbuild) || (highlight == OrderIds.humanbuild)
					|| (highlight == OrderIds.nightelfbuild) || (highlight == OrderIds.undeadbuild)
					|| (highlight == OrderIds.repair)) {
				return false;
			}
		}
		return true;
	}

	public void assignWorkers(final CSimulation simulation, final List<CUnit> units, final int playerIndex,
			final CMeleeAIBuildOrder order, final CMeleeAICommandPort port) {
		final CUnit hall = findBuilding(units, playerIndex, order.getHall());
		final CUnit mine = nearestGoldMine(units, hall == null ? 0f : hall.getX(),
				hall == null ? 0f : hall.getY());
		if (mine == null) {
			return;
		}
		int goldCount = 0;
		int woodCount = 0;
		for (final CUnit unit : units) {
			if ((unit.getPlayerIndex() != playerIndex) || unit.isDead() || unit.isHidden() || unit.isPaused()) {
				continue;
			}
			final CAbilityHarvest harvest = findHarvestAbility(unit);
			if (harvest != null) {
				if (isGoldWorker(harvest) || !isFreeWorker(unit)) {
					goldCount++;
				} else if (isWoodWorker(harvest)) {
					woodCount++;
				}
			}
		}
		for (final CUnit unit : units) {
			if ((unit.getPlayerIndex() != playerIndex) || unit.isDead() || !isFreeWorker(unit)) {
				continue;
			}
			final CAbilityHarvest harvest = findHarvestAbility(unit);
			if ((harvest == null) || !isIdleWorker(harvest)) {
				continue;
			}
			if ((woodCount < MIN_WOOD_WORKERS) && (goldCount >= MIN_GOLD_BEFORE_WOOD)) {
				final CDestructable tree = nearestTree(simulation, unit, harvest);
				if (tree != null) {
					port.issueTargetOrder(unit, harvest.getHandleId(), harvest.getBaseOrderId(), tree);
					woodCount++;
					continue;
				}
			}
			if (goldCount < order.getGoldWorkers()) {
				port.issueTargetOrder(unit, harvest.getHandleId(), harvest.getBaseOrderId(), mine);
				goldCount++;
			} else {
				final CDestructable tree = nearestTree(simulation, unit, harvest);
				if (tree != null) {
					port.issueTargetOrder(unit, harvest.getHandleId(), harvest.getBaseOrderId(), tree);
					woodCount++;
				}
			}
		}
	}

	public boolean hasGoldMine(final CUnit unit) {
		for (final CAbility ability : unit.getAbilities()) {
			if (ability instanceof CAbilityGoldMine) {
				return true;
			}
		}
		return false;
	}

	public CUnit findBuilding(final List<CUnit> units, final int playerIndex, final War3ID type) {
		for (final CUnit candidate : units) {
			if (!candidate.isDead() && (candidate.getPlayerIndex() == playerIndex)
					&& type.equals(candidate.getTypeId()) && !candidate.isConstructingOrUpgrading()) {
				return candidate;
			}
		}
		return null;
	}

	public CUnit nearestGoldMine(final List<CUnit> units, final float originX, final float originY) {
		CUnit nearest = null;
		double best = Double.MAX_VALUE;
		for (final CUnit candidate : units) {
			if (candidate.isDead() || !hasGoldMine(candidate)) {
				continue;
			}
			double gold = 0;
			for (final CAbility ability : candidate.getAbilities()) {
				if (ability instanceof CAbilityGoldMine) {
					gold = ((CAbilityGoldMine) ability).getGold();
					break;
				}
			}
			if (gold <= 0) {
				continue;
			}
			final double dx = candidate.getX() - originX;
			final double dy = candidate.getY() - originY;
			final double distance = (dx * dx) + (dy * dy);
			if (distance < best) {
				best = distance;
				nearest = candidate;
			}
		}
		return nearest;
	}

	public CDestructable nearestTree(final CSimulation simulation, final CUnit worker,
			final CAbilityHarvest harvest) {
		CDestructable nearest = null;
		double best = Double.MAX_VALUE;
		for (final CDestructable candidate : simulation.getDestructables()) {
			if (candidate.isDead() || !candidate.canBeTargetedBy(simulation, worker,
					harvest.getTreeAttack().getTargetsAllowed())) {
				continue;
			}
			final double distance = worker.distanceSquaredNoCollision(candidate.getX(), candidate.getY());
			if (distance < best) {
				best = distance;
				nearest = candidate;
			}
		}
		return nearest;
	}
}
