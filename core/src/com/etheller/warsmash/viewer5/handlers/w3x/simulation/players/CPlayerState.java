package com.etheller.warsmash.viewer5.handlers.w3x.simulation.players;

import com.etheller.interpreter.ast.util.CHandle;

public enum CPlayerState implements CHandle {
	GAME_RESULT,
	// 当前资源数量
	//
	RESOURCE_GOLD,
	RESOURCE_LUMBER,
	RESOURCE_HERO_TOKENS,
	RESOURCE_FOOD_CAP,
	RESOURCE_FOOD_USED,
	FOOD_CAP_CEILING,

	GIVES_BOUNTY,
	ALLIED_VICTORY,
	PLACED,
	OBSERVER_ON_DEATH,
	OBSERVER,
	UNFOLLOWABLE,

	// 各资源的税率
	//
	GOLD_UPKEEP_RATE,
	LUMBER_UPKEEP_RATE,

	// 玩家在本任务中累计采集的资源
	//
	GOLD_GATHERED,
	LUMBER_GATHERED,

	UNKNOWN_STATE_17,
	UNKNOWN_STATE_18,
	UNKNOWN_STATE_19,
	UNKNOWN_STATE_20,
	UNKNOWN_STATE_21,
	UNKNOWN_STATE_22,
	UNKNOWN_STATE_23,
	UNKNOWN_STATE_24,

	NO_CREEP_SLEEP;

	public static CPlayerState[] VALUES = values();

	@Override
	public int getHandleId() {
		return ordinal();
	}
}
