package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.brewmaster;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilityNoTargetAreaDamageBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;

/** 职责：熊猫酒仙「火焰呼吸」，使用通用范围伤害基类接线，省略原版锥形方向与持续灼烧，属近似移植。 */
public class CAbilityBreathOfFire extends CAbilityNoTargetAreaDamageBase {
	public CAbilityBreathOfFire(final int handleId, final War3ID alias) {
		super(handleId, alias);
	}

	@Override
	public int getBaseOrderId() {
		return OrderIds.breathoffire;
	}
}
