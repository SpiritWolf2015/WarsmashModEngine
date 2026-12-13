package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayer;

public class CUnitSetBuildQueueItemPart2 {public CPlayer player;
	public int index;
	public CSimulation game;
	public QueueItemType queueItemType;
	public final CUnit outer;
	public CUnitSetBuildQueueItemPart2(final CUnit outer, final int index, final CSimulation game,
			final QueueItemType queueItemType) {
		this.outer = outer;
		this.game = game;
		this.queueItemType = queueItemType;

		this.index = index;

	}

	public void run() {

		this.outer.buildQueueTypes[index] = queueItemType;
		player = game.getPlayer(this.outer.playerIndex);
	}
}
