package com.etheller.warsmash.networking;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public interface GameTurnManager {
	Logger LOGGER = LogManager.getLogger(GameTurnManager.class);

	int getLatestCompletedTurn();

	void turnCompleted(int gameTurnTick);

	void framesSkipped(float skippedCount);

	GameTurnManager PAUSED = new GameTurnManagerAnon702();

	GameTurnManager LOCAL = new GameTurnManagerAnon701();

}
