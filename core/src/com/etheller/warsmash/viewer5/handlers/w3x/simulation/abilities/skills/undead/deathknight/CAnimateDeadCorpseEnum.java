package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.undead.deathknight;

import java.util.EnumSet;
import java.util.List;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;

/** 职责：操纵死尸收集范围内可用尸体的枚举器，排除英雄尸体与不符合目标类型的单位，达到数量上限即停止遍历。 */
public class CAnimateDeadCorpseEnum implements CUnitEnumFunction {
	private final CSimulation simulation;
	private final CUnit caster;
	private final EnumSet<CTargetType> targetsAllowed;
	private final int maximum;
	private final List<CUnit> corpses;

	public CAnimateDeadCorpseEnum(final CSimulation simulation, final CUnit caster,
			final EnumSet<CTargetType> targetsAllowed, final int maximum, final List<CUnit> corpses) {
		this.simulation = simulation;
		this.caster = caster;
		this.targetsAllowed = targetsAllowed;
		this.maximum = maximum;
		this.corpses = corpses;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
		if ((this.corpses.size() < this.maximum) && (enumUnit.getHeroData() == null)
				&& enumUnit.canBeTargetedBy(this.simulation, this.caster, this.targetsAllowed)) {
			this.corpses.add(enumUnit);
		}
		return this.corpses.size() >= this.maximum;
	}
}
