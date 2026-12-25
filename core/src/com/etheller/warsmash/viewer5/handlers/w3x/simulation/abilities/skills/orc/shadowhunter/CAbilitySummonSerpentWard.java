package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.orc.shadowhunter;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.archmage.CAbilitySummonWaterElemental;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;

/** 职责：暗影猎手「毒蛇守卫」，复用既有召唤实现，仅覆盖基础指令 id。 */
public class CAbilitySummonSerpentWard extends CAbilitySummonWaterElemental {
	public CAbilitySummonSerpentWard(final int handleId, final War3ID alias) {
		super(handleId, alias);
	}

	@Override
	public int getBaseOrderId() {
		return OrderIds.ward;
	}
}
