package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

/** 职责：验证 AI 共用命令门与三档周期门的可复算契约。 */
public class CMeleeAICommandPortContractTest {

	@Test
	public void portRejectsUnitsOutsideTheAIPlayer() {
		final CMeleeAICommandPort port = new CMeleeAICommandPort(null, 3);
		assertNull(port.getGame(), "the test port carries no simulation");
		assertEquals(3, port.getPlayerIndex(), "the port keeps its player index");
		assertFalse(port.issueImmediateOrder(null, 0, 0), "no unit means no order");
		assertFalse(port.issueTargetOrder(null, 0, 0, null), "no unit means no target order");
		assertFalse(port.issuePointOrder(null, 0, 0, 0, 0), "no unit means no point order");
	}

	@Test
	public void tickFollowsTheThreePeriodicGates() {
		final CMeleeAIPlayer aiPlayer = new CMeleeAIPlayer(0, AIDifficulty.INSANE);
		final CMeleeAICommandPort port = new CMeleeAICommandPort(null, 0);
		final List<com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit> units = Collections.emptyList();
		assertTrue(aiPlayer.tick(0, units, port), "tick zero opens every pass");
		assertFalse(aiPlayer.tick(1, units, port), "tick one opens no pass");
		assertTrue(aiPlayer.tick(10, units, port), "tick ten opens the cast pass");
		assertTrue(aiPlayer.tick(20, units, port), "tick twenty opens army and cast passes");
		assertEquals(3, aiPlayer.getDecisions(), "the decision count must be reproducible");
	}

	@Test
	public void emptyWorldYieldsNoNearestEnemyAndZeroCenter() {
		final CMeleeAIPlayer aiPlayer = new CMeleeAIPlayer(0, AIDifficulty.NORMAL);
		final CMeleeAICommandPort port = new CMeleeAICommandPort(null, 0);
		final List<com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit> units = Collections.emptyList();
		aiPlayer.runArmyPass(units, port);
		aiPlayer.runCastPass(units, port);
		assertNull(aiPlayer.nearestEnemy(units, null), "an empty world has no enemy");
		assertEquals(0f, aiPlayer.ownCenterX(units), "an empty world has a zero center");
		assertEquals(0f, aiPlayer.ownCenterY(units), "an empty world has a zero center");
	}

	@Test
	public void castPassMustNotInterruptWorkerHarvest() throws Exception {
		final String sourcePath = "src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/ai/CMeleeAIPlayer.java";
		final String aiSource = Files.readString(Path.of(sourcePath));
		final int castPassStart = aiSource.indexOf("void runCastPass(");
		assertTrue(castPassStart >= 0, "the cast pass must exist");
		final int armyPassStart = aiSource.indexOf("CUnit nearestEnemy(");
		final String castPass = aiSource.substring(castPassStart, armyPassStart);
		assertTrue(castPass.contains("findHarvestAbility(unit) != null"), "workers must not be spammed");
	}
}
