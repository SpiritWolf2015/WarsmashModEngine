package com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog;
import static com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog.CLeaderboard.*;

import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.frames.StringFrame;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;

	public  final class LeaderboardItem {
		final String label;
		final int value;
		final int playerIndex;

		public LeaderboardItem(String label, int value, int playerIndex) {
			this.label = label;
			this.value = value;
			this.playerIndex = playerIndex;
		}
	}
