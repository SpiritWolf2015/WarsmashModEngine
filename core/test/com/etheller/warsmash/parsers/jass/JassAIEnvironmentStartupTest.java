package com.etheller.warsmash.parsers.jass;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import com.etheller.interpreter.ast.util.JassProgram;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai.AIDifficulty;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.CBasePlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.War3MapConfig;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CMapControl;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CPlayerSlotState;
import net.warsmash.parsers.jass.SmashJassParser;
import org.junit.jupiter.api.Test;

/** 职责：验证只有电脑槽位启动 AI 线程、难度映射与同配置两次启动序列一致。 */
public class JassAIEnvironmentStartupTest {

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
	public void startsOnlyComputerSlotsWithDifficultyMapping() throws Exception {
		final JassAIEnvironment environment = new JassAIEnvironment(createAIProgram(), createConfig());
		environment.startComputerPlayers();
		assertEquals(Arrays.asList(0, 2), environment.getStartedPlayerIndices());
		assertEquals(AIDifficulty.INSANE, environment.getAIDifficulty(0));
		assertEquals(AIDifficulty.NORMAL, environment.getAIDifficulty(2));
	}

	@Test
	public void sameConfigurationProducesSameStartupSequence() throws Exception {
		final JassAIEnvironment first = new JassAIEnvironment(createAIProgram(), createConfig());
		final JassAIEnvironment second = new JassAIEnvironment(createAIProgram(), createConfig());
		first.startComputerPlayers();
		second.startComputerPlayers();
		assertEquals(first.getStartedPlayerIndices(), second.getStartedPlayerIndices());
	}

	@Test
	public void startAIIsIdempotentPerSlot() throws Exception {
		final JassAIEnvironment environment = new JassAIEnvironment(createAIProgram(), createConfig());
		environment.startAI(0, "human.ai");
		environment.startAI(0, "human.ai");
		assertEquals(Arrays.asList(0), environment.getStartedPlayerIndices());
	}
}
