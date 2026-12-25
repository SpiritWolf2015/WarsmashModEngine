package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.undead.lich;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilityNoTargetAreaDamageBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;

/** 职责：巫妖「霜冻新星」，使用通用范围伤害基类接线，省略原版减速效果，属近似移植。 */
public class CAbilityFrostNova extends CAbilityNoTargetAreaDamageBase {
	public CAbilityFrostNova(final int handleId, final War3ID alias) {
		super(handleId, alias);
	}

	@Override
	public int getBaseOrderId() {
		return OrderIds.frostnova;
	}
}
