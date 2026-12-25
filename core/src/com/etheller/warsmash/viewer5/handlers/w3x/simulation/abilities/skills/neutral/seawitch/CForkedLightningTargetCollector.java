package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.seawitch;

import java.util.EnumSet;
import java.util.List;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.BooleanAbilityTargetCheckReceiver;

/** 职责：叉状闪电的候选目标枚举器，按锥形范围、友军口径与目标类型筛选，并以距离施法点由近到远收集。 */
public class CForkedLightningTargetCollector implements CUnitEnumFunction {
	private final CSimulation simulation;
	private final CUnit caster;
	private final CUnit primary;
	private final float originX;
	private final float originY;
	private final float dirX;
	private final float dirY;
	private final boolean alliesHit;
	private final float distance;
	private final float areaOfEffect;
	private final float finalArea;
	private final EnumSet<CTargetType> targetsAllowed;
	private final List<CUnit> candidates;

	public CForkedLightningTargetCollector(final CSimulation simulation, final CUnit caster, final CUnit primary,
			final float originX, final float originY, final float dirX, final float dirY, final boolean alliesHit,
			final float distance, final float areaOfEffect, final float finalArea,
			final EnumSet<CTargetType> targetsAllowed, final List<CUnit> candidates) {
		this.simulation = simulation;
		this.caster = caster;
		this.primary = primary;
		this.originX = originX;
		this.originY = originY;
		this.dirX = dirX;
		this.dirY = dirY;
		this.alliesHit = alliesHit;
		this.distance = distance;
		this.areaOfEffect = areaOfEffect;
		this.finalArea = finalArea;
		this.targetsAllowed = targetsAllowed;
		this.candidates = candidates;
	}

	/** 仅收集锥形内、符合友军口径且可被该技能作为范围目标选中的单位；本项目以非指向性目标判定近似原版可见性口径。 */
	@Override
	public boolean call(final CUnit enumUnit) {
		if ((enumUnit != this.primary) && isInCone(enumUnit) && isAllowedAlly(enumUnit)
				&& enumUnit.canBeTargetedBy(this.simulation, this.caster, false, this.targetsAllowed,
						new BooleanAbilityTargetCheckReceiver<CWidget>())) {
			this.candidates.add(enumUnit);
		}
		return false;
	}

	private boolean isAllowedAlly(final CUnit enumUnit) {
		return this.alliesHit || (enumUnit.getPlayerIndex() == this.caster.getPlayerIndex())
				|| !enumUnit.isUnitAlly(this.simulation.getPlayer(this.caster.getPlayerIndex()));
	}

	/** 锥形自施法者处的作用范围线性张开到最远距离处的最终范围，两侧距离都按到目标方向连线的垂距计算。 */
	private boolean isInCone(final CUnit unit) {
		final float dx = unit.getX() - this.originX;
		final float dy = unit.getY() - this.originY;
		final float forward = (dx * this.dirX) + (dy * this.dirY);
		if ((forward < 0) || (forward > this.distance)) {
			return false;
		}
		final float side = Math.abs((dx * this.dirY) - (dy * this.dirX));
		final float width = this.areaOfEffect
				+ (((this.finalArea - this.areaOfEffect) * forward) / this.distance);
		return side <= width;
	}
}
