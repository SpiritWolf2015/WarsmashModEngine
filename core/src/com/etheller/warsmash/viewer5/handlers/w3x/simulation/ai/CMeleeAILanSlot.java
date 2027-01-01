package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.CBasePlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.War3MapConfig;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CMapControl;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CPlayerSlotState;

/** 职责：给出联机电脑槽位的只读契约与共用可用性门判定，不改协议。 */
public final class CMeleeAILanSlot {

	private final int playerIndex;
	private final CMapControl controller;
	private final CPlayerSlotState slotState;
	private final AIDifficulty difficulty;

	private CMeleeAILanSlot(final int playerIndex, final CMapControl controller,
			final CPlayerSlotState slotState, final AIDifficulty difficulty) {
		this.playerIndex = playerIndex;
		this.controller = controller;
		this.slotState = slotState;
		this.difficulty = (difficulty == null) ? AIDifficulty.NORMAL : difficulty;
	}

	public static CMeleeAILanSlot fromConfig(final War3MapConfig config, final int playerIndex) {
		final CBasePlayer player = config.getPlayer(playerIndex);
		return new CMeleeAILanSlot(playerIndex, player.getController(), player.getSlotState(),
				player.getAIDifficulty());
	}

	public boolean isEligible() {
		return (this.controller == CMapControl.COMPUTER) && (this.slotState == CPlayerSlotState.PLAYING);
	}

	public int getPlayerIndex() {
		return this.playerIndex;
	}

	public CMapControl getController() {
		return this.controller;
	}

	public CPlayerSlotState getSlotState() {
		return this.slotState;
	}

	public AIDifficulty getDifficulty() {
		return this.difficulty;
	}
}
