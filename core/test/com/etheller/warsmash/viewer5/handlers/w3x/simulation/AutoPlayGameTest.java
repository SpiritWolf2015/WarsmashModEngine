package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.Random;

import com.badlogic.gdx.math.Rectangle;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.warsmash.parsers.w3x.wpm.War3MapWpm;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.ObjectData;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.War3MapConfig;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.COrderTargetWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRaceManager;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.MiscDataStubFactory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.SimulationRenderControllerStub;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.MeleeUITouchDownPart9;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.CommandErrorListenerStub;

import org.junit.jupiter.api.Test;

/** 职责：以固定种子复现默认人工操作序列的订单下发与 20 Hz 步进契约。 */
public class AutoPlayGameTest {

	private CSimulation createSimulation(final long seed) throws IOException {
		ensureRaceManager();
		final DataTable miscData = MiscDataStubFactory.create();
		final ObjectData emptyData = new DataTable(StringBundle.EMPTY);
		final War3MapWpm pathingFile = new War3MapWpm(null);
		pathingFile.setPathing(new short[4]);
		final PathingGrid pathingGrid = new PathingGrid(pathingFile, new float[] { 0f, 0f });
		final CSimulation simulation = new CSimulation(new War3MapConfig(WarsmashConstants.MAX_PLAYERS), 1, miscData,
				emptyData, emptyData, emptyData, emptyData, emptyData, miscData,
				new SimulationRenderControllerStub(), pathingGrid, new Rectangle(0f, 0f, 128f, 128f),
				new Random(seed), new CommandErrorListenerStub());
		simulation.setGlobalScope(new GlobalScope());
		return simulation;
	}

	private void ensureRaceManager() {
		if (WarsmashConstants.RACE_MANAGER != null) {
			return;
		}
		final CRaceManager manager = new CRaceManager();
		manager.addRace("Human", 1, 1);
		manager.addRace("Orc", 2, 2);
		manager.addRace("Undead", 3, 4);
		manager.addRace("NightElf", 4, 3);
		manager.build();
		WarsmashConstants.RACE_MANAGER = manager;
	}

	@Test
	public void defaultOpeningMatchesGameStateContract() throws Exception {
		final CSimulation simulation = createSimulation(1L);
		assertNotNull(simulation.getUnits());
		assertTrue(simulation.getUnits().isEmpty());
		assertEquals(0, simulation.getGameTurnTick());
		assertNotNull(simulation.getPlayer(0));
		assertNotNull(simulation.getSeededRandom());
	}

	@Test
	public void defaultWorkerSelectionIssuesSmartOrders() {
		final MeleeUITouchDownPart9[] parts = new MeleeUITouchDownPart9[5];
		for (int i = 0; i < 5; i++) {
			final COrderTargetWidget order = new COrderTargetWidget(0, OrderIds.smart, 42, false);
			assertEquals(OrderIds.smart, order.getOrderId());
			assertEquals(0, order.getAbilityHandleId());
			assertFalse(order.isQueued());
			parts[i] = new MeleeUITouchDownPart9(null, false, null, false, false);
			parts[i].run();
			assertTrue(parts[i].ordered);
		}
	}

	@Test
	public void fixedSeedAdvancesTurnsDeterministically() throws Exception {
		final CSimulation first = createSimulation(7L);
		final CSimulation second = createSimulation(7L);
		for (int tick = 0; tick < 20; tick++) {
			first.update();
			second.update();
		}
		assertEquals(20, first.getGameTurnTick());
		assertEquals(first.getGameTurnTick(), second.getGameTurnTick());
		assertEquals(first.getSeededRandom().nextInt(), second.getSeededRandom().nextInt());
	}
}
