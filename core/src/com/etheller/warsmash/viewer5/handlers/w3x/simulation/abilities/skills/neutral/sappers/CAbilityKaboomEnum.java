package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.sappers;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CWeaponSoundTypeJass;

public class CAbilityKaboomEnum implements CUnitEnumFunction {
	private final CAbilityKaboom outer;
	private final CSimulation simulation;
	private final CUnit caster;

	public CAbilityKaboomEnum(final CAbilityKaboom outer, final CSimulation simulation, final CUnit caster) {
		this.outer = outer;
		this.simulation = simulation;
		this.caster = caster;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
		if (enumUnit.canBeTargetedBy(this.simulation, this.caster, this.outer.getTargetsAllowed())) {
			float damageAmount;
			if (this.caster.canReach(enumUnit, this.outer.fullDamageRadius)) {
				damageAmount = this.outer.fullDamageAmount;
			}
			else {
				damageAmount = this.outer.partialDamageAmount;
			}
			if (enumUnit.isBuilding()) {
				damageAmount *= this.outer.buildingDamageFactor;
			}
			enumUnit.damage(this.simulation, this.caster, false, true, CAttackType.SPELLS, CDamageType.DEMOLITION,
					CWeaponSoundTypeJass.WHOKNOWS.name(), damageAmount);
		}
		return false;
	}
}
