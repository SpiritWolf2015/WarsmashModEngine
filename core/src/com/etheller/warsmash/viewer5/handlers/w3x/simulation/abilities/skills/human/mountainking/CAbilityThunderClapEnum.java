package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.mountainking;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util.CBuffSlow;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CWeaponSoundTypeJass;

public class CAbilityThunderClapEnum implements CUnitEnumFunction {
	private final CAbilityThunderClap outer;
	private final CSimulation simulation;
	private final CUnit caster;

	public CAbilityThunderClapEnum(final CAbilityThunderClap outer, final CSimulation simulation, final CUnit caster) {
		this.outer = outer;
		this.simulation = simulation;
		this.caster = caster;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
		if (!enumUnit.isUnitAlly(this.simulation.getPlayer(this.caster.getPlayerIndex()))
				&& enumUnit.canBeTargetedBy(this.simulation, this.caster, this.outer.getTargetsAllowed())) {
			enumUnit.add(this.simulation,
					new CBuffSlow(this.simulation.getHandleIdAllocator().createId(), this.outer.buffId,
							this.outer.getDurationForTarget(enumUnit), this.outer.attackSpeedReductionPercent,
							this.outer.movementSpeedReductionPercent));
			enumUnit.damage(this.simulation, this.caster, false, true, CAttackType.SPELLS, CDamageType.UNIVERSAL,
					CWeaponSoundTypeJass.WHOKNOWS.name(), this.outer.damage);
		}
		return false;
	}
}
