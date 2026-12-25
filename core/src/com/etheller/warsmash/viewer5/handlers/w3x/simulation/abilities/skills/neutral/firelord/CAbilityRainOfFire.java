package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.firelord;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.archmage.CAbilityBlizzard;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;

/** 职责：火焰领主「火焰雨」，复用本项目已有的暴风雪波次范围伤害实现，仅覆盖基础指令 id；W3AndroidEngine 用同一个
 * `CAbilityBlizzard` 三参构造服务 `AHbz` 与 `ANrf`，本项目为不动已验证的 `AHbz` 路径而新建具名子类，属近似移植。 */
public class CAbilityRainOfFire extends CAbilityBlizzard {
	public CAbilityRainOfFire(final int handleId, final War3ID alias) {
		super(handleId, alias);
	}

	@Override
	public int getBaseOrderId() {
		return OrderIds.rainoffire;
	}
}
