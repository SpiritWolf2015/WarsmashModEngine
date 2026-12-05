package com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks;
import static com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissileSplash.*;

import java.util.EnumSet;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructableEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetWidgetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CWeaponType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackPreDamageListenerDamageModResult;

	public  final class SplashDamageConsumer implements CUnitEnumFunction, CDestructableEnumFunction {
		static final SplashDamageConsumer INSTANCE = new SplashDamageConsumer();
		final Rectangle rect = new Rectangle();
		CUnitAttackMissileSplash attack;
		CSimulation simulation;
		CUnit source;
		AbilityTarget target;
		float x;
		float y;
		float damage;
		float bonusDamage;
		CUnitAttackListener attackListener;
		boolean hitTarget;

		public void doDamage(final CSimulation simulation, final CUnit source, final AbilityTarget target,
				final CUnitAttackMissileSplash attack, final float x, final float y, final float damage,
				final CUnitAttackListener attackListener) {
			this.simulation = simulation;
			this.source = source;
			this.target = target;
			this.attack = attack;
			this.x = x;
			this.y = y;
			this.damage = damage;
			this.attackListener = attackListener;
			this.hitTarget = false;
			final float doubleMaxArea = Math.max(Math.max(attack.areaOfEffectFullDamage, attack.areaOfEffectMediumDamage), attack.areaOfEffectSmallDamage) * 2;
			final float maxArea = doubleMaxArea / 2;
			this.rect.set(x - maxArea, y - maxArea, doubleMaxArea, doubleMaxArea);
			CUnitAttackPreDamageListenerDamageModResult result = this.attack.runPreDamageListeners(simulation, this.source, this.target, this.damage);
			this.damage = result.computeFinalDamage();
			this.bonusDamage = result.getBonusDamage();
			simulation.getWorldCollision().enumUnitsInRect(this.rect, this);
			simulation.getWorldCollision().enumDestructablesInRect(this.rect, this);
		}

		@Override
		public boolean call(final CUnit enumUnit) {
			if (enumUnit != this.source && enumUnit.canBeTargetedBy(this.simulation, this.source, this.attack.areaOfEffectTargets)) {
				float damageDealt = damageTarget(enumUnit);
				if (enumUnit == this.target) {
					this.hitTarget = true;
					this.attack.runPostDamageListeners(simulation, this.source, target, damageDealt);
				}
			}
			return false;
		}

		@Override
		public boolean call(final CDestructable enumDestructable) {
			if (enumDestructable.canBeTargetedBy(this.simulation, this.source, this.attack.areaOfEffectTargets)) {
				float damageDealt = damageTarget(enumDestructable);
				if (enumDestructable == this.target) {
					this.hitTarget = true;
					this.attack.runPostDamageListeners(simulation, this.source, target, damageDealt);
				}
			}
			return false;
		}

		public float damageTarget(final CWidget enumUnit) {
			float damageDealt = this.damage;
			final double distance = enumUnit.distance(this.x, this.y);
			if (distance <= (this.attack.areaOfEffectFullDamage)) {
				damageDealt = enumUnit.damage(this.simulation, this.source, true, true, this.attack.getAttackType(),
						this.attack.getWeaponType().getDamageType(), this.attack.getWeaponSound(), this.damage, this.bonusDamage);
				this.attackListener.onHit(enumUnit, this.damage + this.bonusDamage);
			} else if (distance <= (this.attack.areaOfEffectMediumDamage)) {
				damageDealt = enumUnit.damage(this.simulation, this.source, true, true, this.attack.getAttackType(),
						this.attack.getWeaponType().getDamageType(), this.attack.getWeaponSound(),
						this.damage * this.attack.damageFactorMedium, this.bonusDamage * this.attack.damageFactorMedium);
				this.attackListener.onHit(enumUnit, this.damage + this.bonusDamage);
			} else if (distance <= (this.attack.areaOfEffectSmallDamage)) {
				damageDealt = enumUnit.damage(this.simulation, this.source, true, true, this.attack.getAttackType(),
						this.attack.getWeaponType().getDamageType(), this.attack.getWeaponSound(),
						this.damage * this.attack.damageFactorSmall, this.bonusDamage * this.attack.damageFactorSmall);
				this.attackListener.onHit(enumUnit, this.damage + this.bonusDamage);
			}
			return damageDealt;
		}
	}
