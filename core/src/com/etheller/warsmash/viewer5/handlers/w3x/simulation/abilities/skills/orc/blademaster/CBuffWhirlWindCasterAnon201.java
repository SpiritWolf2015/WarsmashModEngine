package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.orc.blademaster;

import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.AnimationTokens.SecondaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util.CBuffTimed;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehavior;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CWeaponSoundTypeJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.CUnitTypeJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.StateModBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.StateModBuffType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityTargetCheckReceiver;

public class CBuffWhirlWindCasterAnon201 implements CUnitEnumFunction {
	private final CBuffWhirlWindCaster outer;
	private final float areaOfEffect;
	private final CUnit caster;
	private final CSimulation game;

	public CBuffWhirlWindCasterAnon201(final CBuffWhirlWindCaster outer, final float areaOfEffect, final CUnit caster, final CSimulation game) {
		this.outer = outer;
		this.areaOfEffect = areaOfEffect;
		this.caster = caster;
		this.game = game;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
					if (this.caster.canReach(enumUnit, this.areaOfEffect) && enumUnit.canBeTargetedBy(this.game, this.caster,
							this.outer.abilityImmolation.getTargetsAllowed())) {
						enumUnit.damage(this.game, this.caster, false, true, CAttackType.SPELLS, CDamageType.NORMAL,
								CWeaponSoundTypeJass.WHOKNOWS.name(),
								this.outer.abilityImmolation.getDamagePerSecond());
					}
					return false;
					}
}
