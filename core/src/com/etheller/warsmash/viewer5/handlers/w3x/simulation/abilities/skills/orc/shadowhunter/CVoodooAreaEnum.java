package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.orc.shadowhunter;

import java.util.EnumSet;
import java.util.Set;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;

/** 职责：巫毒狂舞的范围单位枚举器，收集施法者同阵营的非英雄可见单位；可见性用本项目已有的隐身判定近似。 */
public class CVoodooAreaEnum implements CUnitEnumFunction {
	private final CSimulation simulation;
	private final CUnit caster;
	private final EnumSet<CTargetType> targetsAllowed;
	private final Set<CUnit> inArea;

	public CVoodooAreaEnum(final CSimulation simulation, final CUnit caster,
			final EnumSet<CTargetType> targetsAllowed, final Set<CUnit> inArea) {
		this.simulation = simulation;
		this.caster = caster;
		this.targetsAllowed = targetsAllowed;
		this.inArea = inArea;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
		if ((enumUnit.getPlayerIndex() == this.caster.getPlayerIndex()) && (enumUnit.getHeroData() == null)
				&& !enumUnit.isHidden()
				&& enumUnit.canBeTargetedBy(this.simulation, this.caster, this.targetsAllowed)) {
			this.inArea.add(enumUnit);
		}
		return false;
	}
}
