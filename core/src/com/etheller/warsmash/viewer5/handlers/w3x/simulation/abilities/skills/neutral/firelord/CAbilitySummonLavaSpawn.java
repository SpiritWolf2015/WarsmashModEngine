package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.firelord;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.archmage.CAbilitySummonWaterElemental;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;

/** 职责：火焰领主「召唤岩浆怪」，复用既有召唤实现，仅覆盖基础指令 id。 */
public class CAbilitySummonLavaSpawn extends CAbilitySummonWaterElemental {
	public CAbilitySummonLavaSpawn(final int handleId, final War3ID alias) {
		super(handleId, alias);
	}

	@Override
	public int getBaseOrderId() {
		return OrderIds.lavamonster;
	}
}
