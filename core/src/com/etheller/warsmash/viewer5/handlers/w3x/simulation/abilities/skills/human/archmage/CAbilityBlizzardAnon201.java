package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.archmage;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilityPointTargetSpellBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityFields;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbstractCAbilityTypeDefinition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CWeaponSoundTypeJass;

public class CAbilityBlizzardAnon201 implements CUnitEnumFunction {
	private final CAbilityBlizzard outer;
	private final CUnit caster;
	private final List<CUnit> damageTargets;
	private final CSimulation simulation;
	private final AbilityTarget target;

	public CAbilityBlizzardAnon201(final CAbilityBlizzard outer, final CUnit caster, final List<CUnit> damageTargets, final CSimulation simulation, final AbilityTarget target) {
		this.outer = outer;
		this.caster = caster;
		this.damageTargets = damageTargets;
		this.simulation = simulation;
		this.target = target;
	}

	@Override
	public boolean call(final CUnit possibleTarget) {
										if (possibleTarget.canReach(this.target, this.outer.areaOfEffect)
												&& possibleTarget.canBeTargetedBy(this.simulation, this.caster,
														this.outer.getTargetsAllowed())) {
											damageTargets.add(possibleTarget);
										}
										return false;
										}
}
