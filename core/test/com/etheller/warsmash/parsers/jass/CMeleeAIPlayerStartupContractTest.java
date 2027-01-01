package com.etheller.warsmash.parsers.jass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Random;

import com.etheller.interpreter.ast.util.JassProgram;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai.AIDifficulty;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai.CMeleeAIPlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.CBasePlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.War3MapConfig;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CMapControl;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CPlayerSlotState;

import net.warsmash.parsers.jass.SmashJassParser;

import org.junit.jupiter.api.Test;

/** 职责：验证电脑槽位 Java AI 控制器登记、去重与确定性 tick 决策。 */
public class CMeleeAIPlayerStartupContractTest {

	private JassProgram createAIProgram() throws Exception {
		final JassProgram program = new JassProgram();
		final String script = "function InitAI takes nothing returns nothing\nendfunction\n";
		try (InputStreamReader reader = new InputStreamReader(
				new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)))) {
			new SmashJassParser(reader).scanAndParse("common.ai", program);
		}
		program.initialize();
		return program;
	}

	private War3MapConfig createConfig() {
		final War3MapConfig config = new War3MapConfig(WarsmashConstants.MAX_PLAYERS);
		config.setPlayerCount(3);
		final CBasePlayer insane = config.getPlayer(0);
		insane.setController(CMapControl.COMPUTER);
		insane.setSlotState(CPlayerSlotState.PLAYING);
		insane.setAIDifficulty(AIDifficulty.INSANE);
		final CBasePlayer user = config.getPlayer(1);
		user.setController(CMapControl.USER);
		user.setSlotState(CPlayerSlotState.PLAYING);
		final CBasePlayer normal = config.getPlayer(2);
		normal.setController(CMapControl.COMPUTER);
		normal.setSlotState(CPlayerSlotState.PLAYING);
		return config;
	}

	@Test
	public void registersOnlyComputerSlotsWithDifficulty() throws Exception {
		final JassAIEnvironment environment = new JassAIEnvironment(createAIProgram(), createConfig());
		environment.startComputerPlayers();
		assertEquals(2, environment.getMeleeAIPlayers().size());
		assertEquals(Arrays.asList(0, 2), environment.getStartedPlayerIndices());
		final CMeleeAIPlayer insane = environment.getMeleeAIPlayers().get(0);
		assertEquals(0, insane.getPlayerIndex());
		assertEquals(AIDifficulty.INSANE, insane.getProfile().getDifficulty());
		assertEquals("rifles", insane.getPort().getStrategyId());
		assertEquals(2, insane.getDecision().getTargetingTier());
		final CMeleeAIPlayer normal = environment.getMeleeAIPlayers().get(2);
		assertEquals(AIDifficulty.NORMAL, normal.getProfile().getDifficulty());
		assertEquals(1, normal.getDecision().getTargetingTier());
	}

	@Test
	public void startAIIsIdempotentPerSlot() throws Exception {
		final JassAIEnvironment environment = new JassAIEnvironment(createAIProgram(), createConfig());
		environment.startAI(0, "human.ai");
		environment.startAI(0, "human.ai");
		assertEquals(1, environment.getMeleeAIPlayers().size());
		assertEquals(Arrays.asList(0), environment.getStartedPlayerIndices());
	}

	@Test
	public void sameConfigurationProducesSameControllers() throws Exception {
		final JassAIEnvironment first = new JassAIEnvironment(createAIProgram(), createConfig());
		final JassAIEnvironment second = new JassAIEnvironment(createAIProgram(), createConfig());
		first.startComputerPlayers();
		second.startComputerPlayers();
		assertEquals(first.getMeleeAIPlayers().keySet(), second.getMeleeAIPlayers().keySet());
		assertEquals(first.getMeleeAIPlayers().get(0).getProfile().getDifficulty(),
				second.getMeleeAIPlayers().get(0).getProfile().getDifficulty());
	}

	@Test
	public void tickDecisionDoesNotDrawFromSeededStream() throws Exception {
		final JassAIEnvironment environment = new JassAIEnvironment(createAIProgram(), createConfig());
		environment.startComputerPlayers();
		final CMeleeAIPlayer player = environment.getMeleeAIPlayers().get(0);
		final Random seeded = new Random(42);
		assertTrue(player.onTick(10, seeded));
		assertEquals(1, player.getDecisions());
		assertFalse(player.onTick(11, seeded));
		assertEquals(1, player.getDecisions());
		assertTrue(player.onTick(20, seeded));
		assertEquals(2, player.getDecisions());
		assertEquals(new Random(42).nextInt(), seeded.nextInt());
	}
}
