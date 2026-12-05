package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.undead.deathknight;

import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilityTargetSpellBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityFields;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CAbilityProjectileListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.CUnitTypeJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CommandStringErrorKeys;

public class CAbilityDeathCoilAnon701 implements CAbilityProjectileListener {
	private final AbilityTarget target;
private final CAbilityDeathCoil outer;
	private final CUnit caster;
	private final float healAmount;
	private final CSimulation simulation;

	public CAbilityDeathCoilAnon701(final CAbilityDeathCoil outer, final CUnit caster, final float healAmount, final CSimulation simulation, final AbilityTarget target) {
		this.target = target;
		this.outer = outer;
		this.caster = caster;
		this.healAmount = healAmount;
		this.simulation = simulation;
	}

					@Override
					public void onLaunch(final CSimulation game, CProjectile projectile, final AbilityTarget target) {

					}

					@Override
					public void onHit(final CSimulation game, CProjectile projectile, final AbilityTarget abilTarget) {
						final CUnit targetUnit = target.visit(AbilityTargetVisitor.UNIT);
						if (targetUnit != null) {
							if (!targetUnit.isUnitType(CUnitTypeJass.UNDEAD)) {
								targetUnit.damage(this.simulation, this.caster, false, true, CAttackType.SPELLS, CDamageType.DEATH, null,
										this.healAmount * .5f);
							}
							else {
								targetUnit.heal(this.simulation, this.healAmount);
							}
							this.simulation.createPersistentSpellEffectOnUnit(targetUnit, this.outer.getAlias(), CEffectType.SPECIAL, 0).remove();
						}
					}
				}
