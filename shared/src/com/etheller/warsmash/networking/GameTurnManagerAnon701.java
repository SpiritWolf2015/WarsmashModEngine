package com.etheller.warsmash.networking;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GameTurnManagerAnon701 implements GameTurnManager {

	public GameTurnManagerAnon701() {
	}

		@Override
		public int getLatestCompletedTurn() {
			return Integer.MAX_VALUE;
		}

		@Override
		public void turnCompleted(final int gameTurnTick) {
		}

		@Override
		public void framesSkipped(final float skippedCount) {
		}
	}
