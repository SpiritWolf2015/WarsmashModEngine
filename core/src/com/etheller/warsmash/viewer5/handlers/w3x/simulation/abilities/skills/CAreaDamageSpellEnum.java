package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CWeaponSoundTypeJass;

/** 职责：范围伤害技能的单位枚举器，按施法者敌对关系与目标类型过滤后造成法术伤害。 */
public class CAreaDamageSpellEnum implements CUnitEnumFunction {
	private final CAbilityNoTargetAreaDamageBase outer;
	private final CSimulation simulation;
	private final CUnit caster;

	public CAreaDamageSpellEnum(final CAbilityNoTargetAreaDamageBase outer, final CSimulation simulation,
			final CUnit caster) {
		this.outer = outer;
		this.simulation = simulation;
		this.caster = caster;
	}

	/** 仅对施法者的非友方且可被该技能目标类型选中的单位结算伤害，单位遍历顺序由仿真范围枚举决定。 */
	@Override
	public boolean call(final CUnit enumUnit) {
		if (!enumUnit.isUnitAlly(this.simulation.getPlayer(this.caster.getPlayerIndex()))
				&& enumUnit.canBeTargetedBy(this.simulation, this.caster, this.outer.getTargetsAllowed())) {
			enumUnit.damage(this.simulation, this.caster, false, true, CAttackType.SPELLS, CDamageType.UNIVERSAL,
					CWeaponSoundTypeJass.WHOKNOWS.name(), this.outer.damage);
		}
		return false;
	}
}
