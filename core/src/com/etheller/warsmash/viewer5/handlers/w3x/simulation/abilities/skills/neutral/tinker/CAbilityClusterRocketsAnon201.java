package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.tinker;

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
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util.CBuffStun;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityFields;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbstractCAbilityTypeDefinition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CAbilityProjectileListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CWeaponSoundTypeJass;

public class CAbilityClusterRocketsAnon201 implements CUnitEnumFunction {
	private final CAbilityClusterRockets outer;
	private final List<CUnit> damageTargets;
	private final CSimulation simulation;
	private final AbilityTarget target;
	private final CUnit unit;

	public CAbilityClusterRocketsAnon201(final CAbilityClusterRockets outer, final List<CUnit> damageTargets, final CSimulation simulation, final AbilityTarget target, final CUnit unit) {
		this.outer = outer;
		this.damageTargets = damageTargets;
		this.simulation = simulation;
		this.target = target;
		this.unit = unit;
	}

	@Override
	public boolean call(final CUnit possibleTarget) {
									if (possibleTarget.canReach(this.target, this.outer.areaOfEffect)
											&& possibleTarget.canBeTargetedBy(this.simulation, this.unit, this.outer.getTargetsAllowed())) {
										damageTargets.add(possibleTarget);
									}
									return false;
									}
}
