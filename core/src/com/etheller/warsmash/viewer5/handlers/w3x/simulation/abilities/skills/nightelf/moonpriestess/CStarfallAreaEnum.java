package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.nightelf.moonpriestess;

import java.util.EnumSet;
import java.util.Set;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;

/** 职责：流星雨作用范围内可命中单位的收集器；本项目以指向性目标判定近似原版的「仅可见单位」范围可见性口径。 */
public class CStarfallAreaEnum implements CUnitEnumFunction {
	private final CSimulation simulation;
	private final CUnit caster;
	private final EnumSet<CTargetType> targetsAllowed;
	private final Set<CUnit> inArea;

	public CStarfallAreaEnum(final CSimulation simulation, final CUnit caster,
			final EnumSet<CTargetType> targetsAllowed, final Set<CUnit> inArea) {
		this.simulation = simulation;
		this.caster = caster;
		this.targetsAllowed = targetsAllowed;
		this.inArea = inArea;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
		if (enumUnit.canBeTargetedBy(this.simulation, this.caster, this.targetsAllowed)) {
			this.inArea.add(enumUnit);
		}
		return false;
	}
}
