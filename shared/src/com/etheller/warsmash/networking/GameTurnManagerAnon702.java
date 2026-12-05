package com.etheller.warsmash.networking;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GameTurnManagerAnon702 implements GameTurnManager {

	public GameTurnManagerAnon702() {
	}

		@Override
		public int getLatestCompletedTurn() {
			return Integer.MIN_VALUE;
		}

		@Override
		public void turnCompleted(final int gameTurnTick) {
			LOGGER.error("got turnCompleted(" + gameTurnTick + ") while paused !!");
		}

		@Override
		public void framesSkipped(final float skippedCount) {
		}
	}
