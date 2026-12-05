package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.nightelf.demonhunter;

import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.AbstractCBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehavior;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CWeaponSoundTypeJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.SimulationRenderComponent;

public class CBuffImmolationCasterAnon201 implements CUnitEnumFunction {
	private final CBuffImmolationCaster outer;
	private final float areaOfEffect;
	private final CUnit caster;
	private final CSimulation game;

	public CBuffImmolationCasterAnon201(final CBuffImmolationCaster outer, final float areaOfEffect, final CUnit caster, final CSimulation game) {
		this.outer = outer;
		this.areaOfEffect = areaOfEffect;
		this.caster = caster;
		this.game = game;
	}

	@Override
	public boolean call(final CUnit enumUnit) {
					if (this.caster.canReach(enumUnit, this.areaOfEffect) && enumUnit.canBeTargetedBy(this.game, this.caster,
							this.outer.abilityImmolation.getTargetsAllowed())) {
						enumUnit.damage(this.game, this.caster, false, true, CAttackType.SPELLS, CDamageType.FIRE, CWeaponSoundTypeJass.WHOKNOWS.name(),
								this.outer.abilityImmolation.getDamagePerInterval());
						this.game.createPersistentSpellEffectOnUnit(enumUnit, this.outer.abilityImmolation.getBuffId(),
								CEffectType.SPECIAL, 0).remove();
					}
					return false;
					}
}
