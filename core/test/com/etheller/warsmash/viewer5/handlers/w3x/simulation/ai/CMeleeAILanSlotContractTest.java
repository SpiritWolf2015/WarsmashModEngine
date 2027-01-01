package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.CBasePlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.War3MapConfig;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CMapControl;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CPlayerSlotState;

import org.junit.jupiter.api.Test;

/** 职责：验证联机电脑槽位三档难度与共用可用性门判定。 */
public class CMeleeAILanSlotContractTest {

	private War3MapConfig createConfig() {
		final War3MapConfig config = new War3MapConfig(WarsmashConstants.MAX_PLAYERS);
		config.setPlayerCount(6);
		seed(config, 0, CMapControl.COMPUTER, CPlayerSlotState.PLAYING, AIDifficulty.NEWBIE);
		seed(config, 1, CMapControl.COMPUTER, CPlayerSlotState.PLAYING, AIDifficulty.NORMAL);
		seed(config, 2, CMapControl.COMPUTER, CPlayerSlotState.PLAYING, AIDifficulty.INSANE);
		seed(config, 3, CMapControl.USER, CPlayerSlotState.PLAYING, AIDifficulty.INSANE);
		seed(config, 4, CMapControl.COMPUTER, CPlayerSlotState.EMPTY, AIDifficulty.NORMAL);
		seed(config, 5, CMapControl.COMPUTER, CPlayerSlotState.PLAYING, null);
		return config;
	}

	private void seed(final War3MapConfig config, final int index, final CMapControl control,
			final CPlayerSlotState state, final AIDifficulty difficulty) {
		final CBasePlayer player = config.getPlayer(index);
		player.setController(control);
		player.setSlotState(state);
		player.setAIDifficulty(difficulty);
	}

	@Test
	public void threeDifficultiesMapToEligibleComputerSlots() {
		final War3MapConfig config = createConfig();
		assertEquals(AIDifficulty.NEWBIE, CMeleeAILanSlot.fromConfig(config, 0).getDifficulty());
		assertEquals(AIDifficulty.NORMAL, CMeleeAILanSlot.fromConfig(config, 1).getDifficulty());
		assertEquals(AIDifficulty.INSANE, CMeleeAILanSlot.fromConfig(config, 2).getDifficulty());
		final CMeleeAILanSlot insane = CMeleeAILanSlot.fromConfig(config, 2);
		assertEquals(2, insane.getPlayerIndex());
		assertEquals(CMapControl.COMPUTER, insane.getController());
		assertEquals(CPlayerSlotState.PLAYING, insane.getSlotState());
		assertTrue(insane.isEligible());
	}

	@Test
	public void userAndNonPlayingSlotsAreIneligible() {
		final War3MapConfig config = createConfig();
		final CMeleeAILanSlot user = CMeleeAILanSlot.fromConfig(config, 3);
		assertEquals(CMapControl.USER, user.getController());
		assertFalse(user.isEligible());
		final CMeleeAILanSlot empty = CMeleeAILanSlot.fromConfig(config, 4);
		assertEquals(CPlayerSlotState.EMPTY, empty.getSlotState());
		assertFalse(empty.isEligible());
	}

	@Test
	public void unsetDifficultyFallsBackToNormal() {
		final War3MapConfig config = createConfig();
		final CMeleeAILanSlot slot = CMeleeAILanSlot.fromConfig(config, 5);
		assertEquals(AIDifficulty.NORMAL, slot.getDifficulty());
		assertTrue(slot.isEligible());
	}

	@Test
	public void sameConfigProducesSameSlots() {
		final War3MapConfig config = createConfig();
		final CMeleeAILanSlot first = CMeleeAILanSlot.fromConfig(config, 0);
		final CMeleeAILanSlot second = CMeleeAILanSlot.fromConfig(config, 0);
		assertEquals(first.getPlayerIndex(), second.getPlayerIndex());
		assertEquals(first.getController(), second.getController());
		assertEquals(first.getSlotState(), second.getSlotState());
		assertEquals(first.getDifficulty(), second.getDifficulty());
		assertEquals(first.isEligible(), second.isEligible());
	}
}
