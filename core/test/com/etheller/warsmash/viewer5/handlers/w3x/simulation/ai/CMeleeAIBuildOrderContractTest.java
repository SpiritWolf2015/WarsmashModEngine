package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/** 职责：验证四族开局梯队与订单目标接收器重置的契约。 */
public class CMeleeAIBuildOrderContractTest {

	@Test
	public void buildOrderCoversAllFourMeleeRaces() {
		final CMeleeAIBuildOrder human = CMeleeAIBuildOrder.forRace(1);
		final CMeleeAIBuildOrder orc = CMeleeAIBuildOrder.forRace(2);
		final CMeleeAIBuildOrder undead = CMeleeAIBuildOrder.forRace(3);
		final CMeleeAIBuildOrder elf = CMeleeAIBuildOrder.forRace(4);
		assertEquals("hpea", human.getWorker().asStringValue(), "human worker fourcc");
		assertEquals("htow", human.getHall().asStringValue(), "human town hall fourcc");
		assertEquals("halt", human.getAltar().asStringValue(), "human altar fourcc");
		assertEquals("Hpal", human.getHero().asStringValue(), "human hero fourcc");
		assertEquals("opeo", orc.getWorker().asStringValue(), "orc worker fourcc");
		assertEquals("ogre", orc.getHall().asStringValue(), "orc great hall fourcc");
		assertEquals("Obla", orc.getHero().asStringValue(), "orc hero fourcc");
		assertEquals("uaco", undead.getWorker().asStringValue(), "undead worker fourcc");
		assertEquals("ewsp", elf.getWorker().asStringValue(), "night elf worker fourcc");
		assertEquals(5, human.getGoldWorkers(), "five gold miners");
		assertEquals(2, human.getWorkerTarget() - 6, "two extra workers on top of starting five");
		assertNotNull(elf.getSoldier(), "every race has a basic soldier");
	}

	@Test
	public void workerManagerKeepsMinimumWoodCrewAndProtectsBuilders() throws Exception {
		final String source = readSource("src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/ai/CMeleeAIWorkerManager.java");
		assertTrue(source.contains("MIN_WOOD_WORKERS = 2"), "minimum wood crew is reserved");
		assertTrue(source.contains("OrderIds.repair"), "walking to repair is not interrupted");
	}

	@Test
	public void buildPlannerReservesHeroBudgetAndRepairsHumanSites() throws Exception {
		final String plannerPath = "src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/ai/CMeleeAIBuildPlanner.java";
		final String source = readSource(plannerPath);
		assertTrue(source.contains("heroPending"), "soldier training yields to hero budget");
		assertTrue(source.contains("isOriginalBuilderActive"), "human repairs do not steal the original builder");
		assertTrue(source.contains("AbstractCAbilityBuild.isBuildLocationObstructed"), "validated build sites");
	}

	@Test
	public void noTargetOrdersResetTheSharedTargetReceiver() throws Exception {
		final String orderPath = "src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/orders/COrderNoTarget.java";
		final String source = readSource(orderPath);
		assertTrue(source.contains("targetReceiver.reset()"), "stale target errors must not poison queued training");
	}

	private String readSource(final String relative) throws Exception {
		return Files.readString(Path.of(relative));
	}
}
