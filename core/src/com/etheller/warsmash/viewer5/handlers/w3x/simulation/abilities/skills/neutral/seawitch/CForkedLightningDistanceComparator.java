package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.seawitch;

import java.util.Comparator;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

/** 职责：叉状闪电候选单位按到施法点平方距离升序排列的比较器，替代方法引用以符合禁 lambda 与方法引用的热更形状约束。 */
public class CForkedLightningDistanceComparator implements Comparator<CUnit> {
	private final float originX;
	private final float originY;

	public CForkedLightningDistanceComparator(final float originX, final float originY) {
		this.originX = originX;
		this.originY = originY;
	}

	@Override
	public int compare(final CUnit first, final CUnit second) {
		return Double.compare(first.distanceSquaredNoCollision(this.originX, this.originY),
				second.distanceSquaredNoCollision(this.originX, this.originY));
	}
}
