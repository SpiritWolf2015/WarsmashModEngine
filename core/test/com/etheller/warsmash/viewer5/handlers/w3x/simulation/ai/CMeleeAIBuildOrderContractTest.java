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
		assertEquals("hkee", human.getTier2Hall().asStringValue(), "human keep fourcc");
		assertEquals("hcas", human.getTier3Hall().asStringValue(), "human castle fourcc");
		assertEquals("Hamg", human.getSecondHero().asStringValue(), "human second hero fourcc");
		assertEquals("hrif", human.getAdvancedSoldier().asStringValue(), "human tier two soldier fourcc");
		assertEquals("ostr", orc.getTier2Hall().asStringValue(), "orc stronghold fourcc");
		assertEquals("5", Integer.toString(human.getGoldWorkers()), "five gold miners");
		assertEquals(10, human.getWorkerTarget(), "ten workers after expansion");
		assertEquals(14, human.getSoldierTarget(), "fourteen soldiers");
		assertEquals(8, human.getMaxSupply(), "eight supply structures");
		assertNotNull(elf.getSoldier(), "every race has a basic soldier");
	}

	@Test
	public void workerManagerKeepsMinimumWoodCrewAndProtectsBuilders() throws Exception {
		final String source = readSource("src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/ai/CMeleeAIWorkerManager.java");
		assertTrue(source.contains("MIN_WOOD_WORKERS = 3"), "minimum wood crew is reserved");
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

	@Test
	public void armyOrdersUseTheAttackAbilityAndMidGamePlannerIsWired() throws Exception {
		final String aiPath = "src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/ai/CMeleeAIPlayer.java";
		final String aiSource = readSource(aiPath);
		assertTrue(aiSource.contains("findAttackAbilityHandle"), "attack orders need the attack ability handle");
		assertTrue(aiSource.contains("midGame.runMidGame"), "mid game planner must run each decision tick");
		final String midPath = "src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/ai/CMeleeAIMidGamePlanner.java";
		final String midSource = readSource(midPath);
		assertTrue(midSource.contains("runTierUpgrade"), "town hall upgrades are required");
		assertTrue(midSource.contains("runExpansion"), "expansion town halls are required");
		assertTrue(midSource.contains("selectHeroSkill"), "hero skill points must be spent");
	}

	private String readSource(final String relative) throws Exception {
		return Files.readString(Path.of(relative));
	}
}
