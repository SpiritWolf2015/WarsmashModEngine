package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.nightelf.warden;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.archmage.CAbilitySummonWaterElemental;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;

/** 职责：守望者「复仇之魂」，复用既有召唤实现，仅覆盖基础指令 id。 */
public class CAbilitySummonSpiritOfVengeance extends CAbilitySummonWaterElemental {
	public CAbilitySummonSpiritOfVengeance(final int handleId, final War3ID alias) {
		super(handleId, alias);
	}

	@Override
	public int getBaseOrderId() {
		return OrderIds.spiritofvengeance;
	}
}
