package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.undead.lich;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructableEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.harvest.CAbilityWispHarvest;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.BooleanAbilityTargetCheckReceiver;

/** 职责：死亡凋零每次脉冲时清除范围内存活树木的枚举器，仅作用于符合 TREE/ALIVE 目标类型的可破坏物。 */
public class CDeathAndDecayTreeEnum implements CDestructableEnumFunction {
	private final CSimulation simulation;
	private final CUnit caster;

	public CDeathAndDecayTreeEnum(final CSimulation simulation, final CUnit caster) {
		this.simulation = simulation;
		this.caster = caster;
	}

	@Override
	public boolean call(final CDestructable destructable) {
		if (destructable.canBeTargetedBy(this.simulation, this.caster, CAbilityWispHarvest.TREE_ALIVE_TYPE_ONLY,
				new BooleanAbilityTargetCheckReceiver<CWidget>())) {
			destructable.setLife(this.simulation, 0);
		}
		return false;
	}
}
