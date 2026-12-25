package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills;

import java.util.EnumSet;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CWeaponSoundTypeJass;

/** 职责：范围技能共用的单位结算器，按治疗/伤害口径筛选友方或敌方单位并结算，避免每个技能重复实现枚举逻辑。 */
public class CAreaSpellEffectEnum implements CUnitEnumFunction {
	private final CSimulation simulation;
	private final CUnit caster;
	private final EnumSet<CTargetType> targetsAllowed;
	private final float amount;
	private final boolean heal;

	public CAreaSpellEffectEnum(final CSimulation simulation, final CUnit caster,
			final EnumSet<CTargetType> targetsAllowed, final float amount, final boolean heal) {
		this.simulation = simulation;
		this.caster = caster;
		this.targetsAllowed = targetsAllowed;
		this.amount = amount;
		this.heal = heal;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
		final boolean friendly = enumUnit.isUnitAlly(this.simulation.getPlayer(this.caster.getPlayerIndex()));
		if ((friendly != this.heal) || !enumUnit.canBeTargetedBy(this.simulation, this.caster, this.targetsAllowed)) {
			return false;
		}
		if (this.heal) {
			enumUnit.heal(this.simulation, this.amount);
		} else {
			enumUnit.damage(this.simulation, this.caster, false, true, CAttackType.SPELLS, CDamageType.UNIVERSAL,
					CWeaponSoundTypeJass.WHOKNOWS.name(), this.amount);
		}
		return false;
	}
}
