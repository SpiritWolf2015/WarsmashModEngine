package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayer;

public class CUnitSetBuildQueueItemPart4 {public CPlayer player;
	public int index;
	public CSimulation game;
	public QueueItemType queueItemType;
	public final CUnit outer;
	public CUnitSetBuildQueueItemPart4(final CUnit outer, final int index, final CSimulation game,
			final QueueItemType queueItemType) {
		this.outer = outer;
		this.index = index;
		this.game = game;
		this.queueItemType = queueItemType;

	}

	public void run() {
final CUnitSetBuildQueueItemPart2 _s45p1 = new CUnitSetBuildQueueItemPart2(this.outer, index, game, queueItemType);
_s45p1.run();
player = _s45p1.player;
	}
}
