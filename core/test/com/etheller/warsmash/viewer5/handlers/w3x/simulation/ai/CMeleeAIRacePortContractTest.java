package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRace;

import org.junit.jupiter.api.Test;

/** 职责：验证四族命名策略端口、扩张时钟换算与确定性。 */
public class CMeleeAIRacePortContractTest {

	@Test
	public void humanPortMatchesVerifiableExample() {
		final CRace race = new CRace(1);
		final CMeleeAIRacePort port = CMeleeAIRacePort.forRace(race);
		assertSame(race, port.getRace());
		assertEquals("rifles", port.getStrategyId());
		assertEquals(2, port.getTier());
		assertEquals(26, port.getWeight());
		assertEquals(4800, port.getExpandAtTicks());
		assertEquals(13200, port.getExpandAgainTicks());
	}

	@Test
	public void orcPortUsesTenMinuteExpansion() {
		final CMeleeAIRacePort port = CMeleeAIRacePort.forRace(new CRace(2));
		assertEquals("raiders", port.getStrategyId());
		assertEquals(2, port.getTier());
		assertEquals(24, port.getWeight());
		assertEquals(12000, port.getExpandAtTicks());
		assertEquals(18000, port.getExpandAgainTicks());
	}

	@Test
	public void undeadPortUsesFiends() {
		final CMeleeAIRacePort port = CMeleeAIRacePort.forRace(new CRace(3));
		assertEquals("fiends", port.getStrategyId());
		assertEquals(22, port.getWeight());
		assertEquals(6000, port.getExpandAtTicks());
		assertEquals(14400, port.getExpandAgainTicks());
	}

	@Test
	public void nightElfPortUsesFastExpansion() {
		final CMeleeAIRacePort port = CMeleeAIRacePort.forRace(new CRace(4));
		assertEquals("lore", port.getStrategyId());
		assertEquals(20, port.getWeight());
		assertEquals(3000, port.getExpandAtTicks());
		assertEquals(12000, port.getExpandAgainTicks());
	}

	@Test
	public void unknownOrdinalFallsBackToHumanPort() {
		final CRace race = new CRace(9);
		final CMeleeAIRacePort port = CMeleeAIRacePort.forRace(race);
		assertSame(race, port.getRace());
		assertEquals("rifles", port.getStrategyId());
		assertEquals(26, port.getWeight());
		assertEquals(4800, port.getExpandAtTicks());
	}

	@Test
	public void sameRaceProducesSamePortValues() {
		final CMeleeAIRacePort first = CMeleeAIRacePort.forRace(new CRace(3));
		final CMeleeAIRacePort second = CMeleeAIRacePort.forRace(new CRace(3));
		assertEquals(first.getStrategyId(), second.getStrategyId());
		assertEquals(first.getTier(), second.getTier());
		assertEquals(first.getWeight(), second.getWeight());
		assertEquals(first.getExpandAtTicks(), second.getExpandAtTicks());
		assertEquals(first.getExpandAgainTicks(), second.getExpandAgainTicks());
	}
}
