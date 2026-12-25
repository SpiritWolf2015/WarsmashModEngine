package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.undead.cryptlord;

import java.util.EnumSet;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CWeaponSoundTypeJass;

/** 职责：蝗虫群每波范围结算的枚举器，对范围内敌方单位造成伤害并累计携带量，供引导技能按返回系数治疗施法者。 */
public class CLocustSwarmWaveEnum implements CUnitEnumFunction {
	private final CSimulation simulation;
	private final CUnit caster;
	private final EnumSet<CTargetType> targetsAllowed;
	private final float damagePerBite;
	private float carried;

	public CLocustSwarmWaveEnum(final CSimulation simulation, final CUnit caster,
			final EnumSet<CTargetType> targetsAllowed, final float damagePerBite) {
		this.simulation = simulation;
		this.caster = caster;
		this.targetsAllowed = targetsAllowed;
		this.damagePerBite = damagePerBite;
	}

	/** 仅结算施法者敌对且可被该技能目标类型选中的单位；累计量按结算口径而非实际扣血计算，保持确定性。 */
	@Override
	public boolean call(final CUnit enumUnit) {
		if (enumUnit.isUnitAlly(this.simulation.getPlayer(this.caster.getPlayerIndex()))
				|| !enumUnit.canBeTargetedBy(this.simulation, this.caster, this.targetsAllowed)) {
			return false;
		}
		enumUnit.damage(this.simulation, this.caster, false, true, CAttackType.SPELLS, CDamageType.UNIVERSAL,
				CWeaponSoundTypeJass.WHOKNOWS.name(), this.damagePerBite);
		this.carried += this.damagePerBite;
		return false;
	}

	public float getCarried() {
		return this.carried;
	}
}
