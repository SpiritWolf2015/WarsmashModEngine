package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.mountainking;

import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilityTargetSpellBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util.CBuffStun;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetUnitVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityFields;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbstractCAbilityTypeDefinition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CAbilityProjectileListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CWeaponSoundTypeJass;

public class CAbilityThunderBoltAnon701 implements CAbilityProjectileListener {
	private final CAbilityThunderBolt outer;
	private final CUnit caster;
	private final float damage;

	public CAbilityThunderBoltAnon701(final CAbilityThunderBolt outer, final CUnit caster, final float damage) {
		this.outer = outer;
		this.caster = caster;
		this.damage = damage;
	}

						@Override
						public void onLaunch(final CSimulation game, CProjectile projectile, final AbilityTarget target) {

						}

						@Override
						public void onHit(final CSimulation game, CProjectile projectile, final AbilityTarget target) {
							final CUnit unitTarget = target.visit(AbilityTargetUnitVisitor.INSTANCE);
							if (unitTarget != null) {
								unitTarget.damage(game, this.caster, false, true, CAttackType.SPELLS, CDamageType.LIGHTNING,
										CWeaponSoundTypeJass.WHOKNOWS.name(), this.damage);
								if (!unitTarget.isDead()) {
									unitTarget.add(game, new CBuffStun(game.getHandleIdAllocator().createId(),
											this.outer.getBuffId(), this.outer.getDurationForTarget(unitTarget)));
								}
							}
						}
					}
