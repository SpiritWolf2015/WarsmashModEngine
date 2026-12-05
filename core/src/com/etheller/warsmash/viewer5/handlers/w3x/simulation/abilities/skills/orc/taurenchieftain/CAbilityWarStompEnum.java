package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.orc.taurenchieftain;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util.CBuffStun;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CWeaponSoundTypeJass;

public class CAbilityWarStompEnum implements CUnitEnumFunction {
	private final CAbilityWarStomp outer;
	private final CSimulation simulation;
	private final CUnit caster;

	public CAbilityWarStompEnum(final CAbilityWarStomp outer, final CSimulation simulation, final CUnit caster) {
		this.outer = outer;
		this.simulation = simulation;
		this.caster = caster;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
		if (!enumUnit.isUnitAlly(this.simulation.getPlayer(this.caster.getPlayerIndex()))
				&& enumUnit.canBeTargetedBy(this.simulation, this.caster, this.outer.getTargetsAllowed())) {
			enumUnit.add(this.simulation, new CBuffStun(this.simulation.getHandleIdAllocator().createId(),
					this.outer.buffId, this.outer.getDurationForTarget(enumUnit)));
			enumUnit.damage(this.simulation, this.caster, false, true, CAttackType.SPELLS, CDamageType.UNIVERSAL,
					CWeaponSoundTypeJass.WHOKNOWS.name(), this.outer.damage);
		}
		return false;
	}
}
