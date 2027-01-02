package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

import java.util.List;

import com.badlogic.gdx.math.Vector2;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.AbstractCAbilityBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityHumanRepair;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.harvest.CAbilityHarvest;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.queue.CAbilityQueue;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehavior;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorMove;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.build.CBehaviorHumanRepair;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.BuildOnBuildingIntersector;

/** 职责：按 openwar3 runBuildLoop 的梯队形态下单建造、训练农民/英雄/战斗单位并遵守共用命令门。 */
public final class CMeleeAIBuildPlanner {

	private static final int PENDING_TICKS = 120;
	private static final int GRID = 64;
	private static final int MAX_REPAIR_WORKERS = 2;

	private final CMeleeAIWorkerManager workers;
	private War3ID pendingStructure = War3ID.NONE;
	private int pendingUntilTick = 0;

	public CMeleeAIBuildPlanner(final CMeleeAIWorkerManager workers) {
		this.workers = workers;
	}

	public void runDevelopment(final CSimulation simulation, final List<CUnit> units, final int playerIndex,
			final CMeleeAIBuildOrder order, final CMeleeAICommandPort port, final int gameTurnTick) {
		if (simulation == null) {
			return;
		}
		final CUnit hall = this.workers.findBuilding(units, playerIndex, order.getHall());
		if (hall == null) {
			return;
		}
		runBuildLadder(simulation, units, playerIndex, order, port, hall, gameTurnTick);
		runRepairPass(simulation, units, playerIndex, port);
		runTraining(simulation, units, playerIndex, order, port, hall);
	}

	private void runRepairPass(final CSimulation simulation, final List<CUnit> units, final int playerIndex,
			final CMeleeAICommandPort port) {
		int repairing = 0;
		for (final CUnit unit : units) {
			if ((unit.getPlayerIndex() == playerIndex) && !unit.isDead()
					&& ((unit.getCurrentBehavior() instanceof CBehaviorHumanRepair)
							|| ((unit.getCurrentBehavior() instanceof CBehaviorMove)
									&& (unit.getCurrentBehavior().getHighlightOrderId() == OrderIds.repair)))) {
				repairing++;
			}
		}
		for (final CUnit building : units) {
			if (repairing >= MAX_REPAIR_WORKERS) {
				return;
			}
			if ((building.getPlayerIndex() != playerIndex) || building.isDead() || !building.isBuilding()
					|| !building.isConstructingOrUpgrading() || !building.isConstructingPaused()) {
				continue;
			}
			if (isOriginalBuilderActive(building.getWorker(), OrderIds.humanbuild)) {
				continue;
			}
			final CUnit worker = findRepairWorker(units, playerIndex, this.workers);
			if (worker == null) {
				return;
			}
			final CAbilityHumanRepair repair = findRepairAbility(worker);
			if (repair == null) {
				return;
			}
			port.issueTargetOrder(worker, repair.getHandleId(), OrderIds.repair, building);
			repairing++;
		}
	}

	private boolean isOriginalBuilderActive(final CUnit builder, final int buildOrderId) {
		if ((builder == null) || builder.isDead()) {
			return false;
		}
		final CBehavior behavior = builder.getCurrentBehavior();
		if ((behavior instanceof CBehaviorHumanRepair)
				|| behavior.getClass().getSimpleName().contains("Build")) {
			return true;
		}
		if (behavior instanceof CBehaviorMove) {
			final int highlight = behavior.getHighlightOrderId();
			return (highlight == buildOrderId) || (highlight == OrderIds.repair);
		}
		return false;
	}

	private CAbilityHumanRepair findRepairAbility(final CUnit unit) {
		for (final CAbility ability : unit.getAbilities()) {
			if (ability instanceof CAbilityHumanRepair) {
				return (CAbilityHumanRepair) ability;
			}
		}
		return null;
	}

	private CUnit findRepairWorker(final List<CUnit> units, final int playerIndex,
			final CMeleeAIWorkerManager workerManager) {
		CUnit idle = null;
		CUnit wood = null;
		CUnit gold = null;
		for (final CUnit unit : units) {
			if ((unit.getPlayerIndex() != playerIndex) || unit.isDead() || !workerManager.isFreeWorker(unit)) {
				continue;
			}
			final CAbilityHarvest harvest = workerManager.findHarvestAbility(unit);
			if ((harvest == null) || (findRepairAbility(unit) == null)) {
				continue;
			}
			if (workerManager.isIdleWorker(harvest)) {
				idle = unit;
				break;
			}
			if (workerManager.isWoodWorker(harvest)) {
				wood = unit;
			} else if (gold == null) {
				gold = unit;
			}
		}
		if (idle != null) {
			return idle;
		}
		return wood == null ? gold : wood;
	}

	private void runBuildLadder(final CSimulation simulation, final List<CUnit> units, final int playerIndex,
			final CMeleeAIBuildOrder order, final CMeleeAICommandPort port, final CUnit hall, final int gameTurnTick) {
		final CPlayer player = simulation.getPlayer(playerIndex);
		if (countUnits(units, playerIndex, order.getSupply()) == 0) {
			tryPlaceStructure(simulation, units, playerIndex, order, port, hall, order.getSupply(), gameTurnTick);
			return;
		}
		if (countUnits(units, playerIndex, order.getBarracks()) == 0) {
			tryPlaceStructure(simulation, units, playerIndex, order, port, hall, order.getBarracks(), gameTurnTick);
			return;
		}
		if (countUnits(units, playerIndex, order.getAltar()) == 0) {
			tryPlaceStructure(simulation, units, playerIndex, order, port, hall, order.getAltar(), gameTurnTick);
			return;
		}
		if ((countUnits(units, playerIndex, order.getSupply()) < order.getMaxSupply())
				&& ((player.getFoodUsed() + 5 >= player.getFoodCap())
						|| ((countUnits(units, playerIndex, order.getSupply()) < 2) && (player.getFoodUsed() >= 8)))) {
			tryPlaceStructure(simulation, units, playerIndex, order, port, hall, order.getSupply(), gameTurnTick);
		}
	}

	private void runTraining(final CSimulation simulation, final List<CUnit> units, final int playerIndex,
			final CMeleeAIBuildOrder order, final CMeleeAICommandPort port, final CUnit hall) {
		final CUnit altar = this.workers.findBuilding(units, playerIndex, order.getAltar());
		if ((altar != null) && !hasHero(units, playerIndex) && !isQueueActive(altar)
				&& canAfford(simulation, altar, order.getHero())) {
			trainUnit(port, altar, order.getHero());
		}
		final int workerCount = countUnits(units, playerIndex, order.getWorker());
		if ((workerCount < 7) && !isQueueActive(hall) && canAfford(simulation, hall, order.getWorker())) {
			trainUnit(port, hall, order.getWorker());
		}
		final boolean heroPending = (altar != null) && !hasHero(units, playerIndex) && !isQueueActive(altar);
		final CUnit barracks = this.workers.findBuilding(units, playerIndex, order.getBarracks());
		if (!heroPending && (barracks != null)
				&& (countUnits(units, playerIndex, order.getSoldier()) < order.getSoldierTarget())
				&& !isQueueActive(barracks) && canAfford(simulation, barracks, order.getSoldier())) {
			trainUnit(port, barracks, order.getSoldier());
		}
		if ((workerCount < order.getWorkerTarget()) && !isQueueActive(hall)
				&& canAfford(simulation, hall, order.getWorker())) {
			trainUnit(port, hall, order.getWorker());
		}
	}

	private boolean tryPlaceStructure(final CSimulation simulation, final List<CUnit> units, final int playerIndex,
			final CMeleeAIBuildOrder order, final CMeleeAICommandPort port, final CUnit hall, final War3ID type,
			final int gameTurnTick) {
		if (type.equals(this.pendingStructure) && (gameTurnTick < this.pendingUntilTick)) {
			return false;
		}
		final CUnitType unitType = simulation.getUnitData().getUnitType(type);
		if (unitType == null) {
			return false;
		}
		final CPlayer player = simulation.getPlayer(playerIndex);
		if ((player.getGold() < unitType.getGoldCost()) || (player.getLumber() < unitType.getLumberCost())) {
			return false;
		}
		if ((unitType.getFoodUsed() > 0) && (player.getFoodUsed() + unitType.getFoodUsed() > player.getFoodCap())) {
			return false;
		}
		final CUnit worker = findBuilder(units, playerIndex, type, this.workers, hall);
		if (worker == null) {
			return false;
		}
		final AbstractCAbilityBuild buildAbility = findBuildAbility(worker, type);
		if (buildAbility == null) {
			return false;
		}
		final float[] site = findSite(simulation, worker, unitType, hall);
		if (site == null) {
			return false;
		}
		final boolean issued = port.issuePointOrder(worker, buildAbility.getHandleId(), type.getValue(),
				site[0], site[1]);
		if (issued) {
			this.pendingStructure = type;
			this.pendingUntilTick = gameTurnTick + PENDING_TICKS;
		}
		return issued;
	}

	CUnit findBuilder(final List<CUnit> units, final int playerIndex, final War3ID type,
			final CMeleeAIWorkerManager workerManager, final CUnit hall) {
		CUnit idle = null;
		CUnit wood = null;
		CUnit gold = null;
		double idleBest = Double.MAX_VALUE;
		double woodBest = Double.MAX_VALUE;
		double goldBest = Double.MAX_VALUE;
		for (final CUnit unit : units) {
			if ((unit.getPlayerIndex() != playerIndex) || unit.isDead() || !workerManager.isFreeWorker(unit)) {
				continue;
			}
			final CAbilityHarvest harvest = workerManager.findHarvestAbility(unit);
			if ((harvest == null) || (findBuildAbility(unit, type) == null)) {
				continue;
			}
			final double dx = unit.getX() - hall.getX();
			final double dy = unit.getY() - hall.getY();
			final double distance = (dx * dx) + (dy * dy);
			if (workerManager.isIdleWorker(harvest)) {
				if (distance < idleBest) {
					idleBest = distance;
					idle = unit;
				}
			} else if (workerManager.isWoodWorker(harvest)) {
				if (distance < woodBest) {
					woodBest = distance;
					wood = unit;
				}
			} else if (distance < goldBest) {
				goldBest = distance;
				gold = unit;
			}
		}
		if (idle != null) {
			return idle;
		}
		return wood == null ? gold : wood;
	}

	AbstractCAbilityBuild findBuildAbility(final CUnit unit, final War3ID type) {
		for (final CAbility ability : unit.getAbilities()) {
			if ((ability instanceof AbstractCAbilityBuild)
					&& ((AbstractCAbilityBuild) ability).getStructuresBuilt().contains(type)) {
				return (AbstractCAbilityBuild) ability;
			}
		}
		return null;
	}

	public float[] findSite(final CSimulation simulation, final CUnit worker, final CUnitType unitType,
			final CUnit hall) {
		return findSite(simulation, worker, unitType, hall.getX(), hall.getY());
	}

	public float[] findSite(final CSimulation simulation, final CUnit worker, final CUnitType unitType,
			final float centerX, final float centerY) {
		final BuildOnBuildingIntersector intersector = new BuildOnBuildingIntersector();
		final Vector2 point = new Vector2();
		for (int radius = 192; radius <= 1280; radius += GRID) {
			for (int step = 0; step < 12; step++) {
				final double angle = (Math.PI * 2 * step) / 12;
				point.set(centerX + (float) (Math.cos(angle) * radius),
						centerY + (float) (Math.sin(angle) * radius));
				AbstractCAbilityBuild.roundTargetPoint(point, unitType);
				final boolean blocked = AbstractCAbilityBuild.isBuildLocationObstructed(simulation, unitType,
						unitType.getBuildingPathingPixelMap(), unitType.isCanBeBuiltOnThem(), point.x, point.y,
						worker, intersector);
				if (!blocked) {
					return new float[] { point.x, point.y };
				}
			}
		}
		return null;
	}

	boolean canAfford(final CSimulation simulation, final CUnit building, final War3ID type) {
		final CUnitType unitType = simulation.getUnitData().getUnitType(type);
		if (unitType == null) {
			return false;
		}
		final CPlayer player = simulation.getPlayer(building.getPlayerIndex());
		if ((player.getGold() < unitType.getGoldCost()) || (player.getLumber() < unitType.getLumberCost())) {
			return false;
		}
		return (unitType.getFoodUsed() == 0) || (player.getFoodUsed() + unitType.getFoodUsed() <= player.getFoodCap());
	}

	private void trainUnit(final CMeleeAICommandPort port, final CUnit building, final War3ID type) {
		final CAbilityQueue queue = findQueueAbility(building, type);
		if (queue != null) {
			port.issueImmediateOrder(building, queue.getHandleId(), type.getValue());
		}
	}

	CAbilityQueue findQueueAbility(final CUnit building, final War3ID type) {
		for (final CAbility ability : building.getAbilities()) {
			if ((ability instanceof CAbilityQueue) && ((CAbilityQueue) ability).getUnitsTrained().contains(type)) {
				return (CAbilityQueue) ability;
			}
		}
		return null;
	}

	boolean isQueueActive(final CUnit building) {
		return (building.getBuildQueueTypes() != null) && (building.getBuildQueueTypes().length > 0)
				&& (building.getBuildQueueTypes()[0] != null);
	}

	public int countUnits(final List<CUnit> units, final int playerIndex, final War3ID type) {
		int count = 0;
		for (final CUnit unit : units) {
			if (!unit.isDead() && (unit.getPlayerIndex() == playerIndex) && type.equals(unit.getTypeId())) {
				count++;
			}
		}
		return count;
	}

	public boolean hasHero(final List<CUnit> units, final int playerIndex) {
		for (final CUnit unit : units) {
			if (!unit.isDead() && (unit.getPlayerIndex() == playerIndex) && unit.getUnitType().isHero()) {
				return true;
			}
		}
		return false;
	}
}
