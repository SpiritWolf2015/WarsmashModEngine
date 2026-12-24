package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.firelord;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.archmage.CAbilitySummonWaterElemental;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;

public class CAbilitySummonVolcano extends CAbilitySummonWaterElemental {
	public CAbilitySummonVolcano(final int handleId, final War3ID alias) {
		super(handleId, alias);
	}

	@Override
	public int getBaseOrderId() {
		return OrderIds.volcano;
	}
}
