package com.etheller.warsmash.viewer5.handlers.w3x.simulation.util;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.CommandErrorListener;

/** 职责：记录近战 UI 错误分派的玩家索引与消息，不触碰音频与图形上下文。 */
public class FixedCommandErrorListener implements CommandErrorListener {

	public final List<Integer> players = new ArrayList<>();
	public final List<String> messages = new ArrayList<>();

	@Override
	public void showInterfaceError(final int playerIndex, final String message) {
		this.players.add(Integer.valueOf(playerIndex));
		this.messages.add(message);
	}

	@Override
	public void showCommandErrorWithoutSound(final int playerIndex, final String message) {
		this.players.add(Integer.valueOf(playerIndex));
		this.messages.add(message);
	}

	@Override
	public void showUpgradeCompleteAlert(final int playerIndex, final War3ID queuedRawcode, final int level) {
		this.players.add(Integer.valueOf(playerIndex));
		this.messages.add(queuedRawcode.asStringValue());
	}
}
