package com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks;

import java.util.EnumSet;

import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetWidgetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CWeaponType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.BooleanAbilityTargetCheckReceiver;

public class CUnitAttackMissileBounce extends CUnitAttackMissile {
	 float damageLossFactor;
	private int maximumNumberOfTargets;
	 final int areaOfEffectFullDamage;
	 final EnumSet<CTargetType> areaOfEffectTargets;

	public CUnitAttackMissileBounce(final float animationBackswingPoint, final float animationDamagePoint,
			final CAttackType attackType, final float cooldownTime, final int damageBase, final int damageDice,
			final int damageSidesPerDie, final int damageUpgradeAmount, final int range, final float rangeMotionBuffer,
			final boolean showUI, final EnumSet<CTargetType> targetsAllowed, final String weaponSound,
			final CWeaponType weaponType, final float projectileArc, final String projectileArt,
			final boolean projectileHomingEnabled, final int projectileSpeed, final float damageLossFactor,
			final int maximumNumberOfTargets, final int areaOfEffectFullDamage,
			final EnumSet<CTargetType> areaOfEffectTargets) {
		super(animationBackswingPoint, animationDamagePoint, attackType, cooldownTime, damageBase, damageDice,
				damageSidesPerDie, damageUpgradeAmount, range, rangeMotionBuffer, showUI, targetsAllowed, weaponSound,
				weaponType, projectileArc, projectileArt, projectileHomingEnabled, projectileSpeed);
		this.damageLossFactor = damageLossFactor;
		this.maximumNumberOfTargets = maximumNumberOfTargets;
		this.areaOfEffectFullDamage = areaOfEffectFullDamage;
		this.areaOfEffectTargets = areaOfEffectTargets;
	}

	@Override
	public CUnitAttack copy() {
		return new CUnitAttackMissileBounce(getAnimationBackswingPoint(), getAnimationDamagePoint(), getAttackType(),
				getCooldownTime(), getDamageBase(), getDamageDice(), getDamageSidesPerDie(), getDamageUpgradeAmount(),
				getRange(), getRangeMotionBuffer(), isShowUI(), getTargetsAllowed(), getWeaponSound(), getWeaponType(),
				getProjectileArc(), getProjectileArt(), isProjectileHomingEnabled(), getProjectileSpeed(),
				this.damageLossFactor, this.maximumNumberOfTargets, this.areaOfEffectFullDamage,
				this.areaOfEffectTargets);
	}

	public float getDamageLossFactor() {
		return this.damageLossFactor;
	}

	public int getMaximumNumberOfTargets() {
		return this.maximumNumberOfTargets;
	}

	public void setDamageLossFactor(final float damageLossFactor) {
		this.damageLossFactor = damageLossFactor;
	}

	public void setMaximumNumberOfTargets(final int maximumNumberOfTargets) {
		this.maximumNumberOfTargets = maximumNumberOfTargets;
	}

	@Override
	public void doDamage(final CSimulation cSimulation, final CUnit source, final AbilityTarget target,
			final float damage, final float x, final float y, final int bounceIndex,
			final CUnitAttackListener attackListener) {
		super.doDamage(cSimulation, source, target, damage, x, y, bounceIndex, attackListener);
		final CWidget widget = target.visit(AbilityTargetWidgetVisitor.INSTANCE);
		if (widget != null) {
			final int nextBounceIndex = bounceIndex + 1;
			if (nextBounceIndex != this.maximumNumberOfTargets) {
				BounceMissileConsumer.INSTANCE.nextBounce(cSimulation, source, widget, this, x, y, damage,
						nextBounceIndex, attackListener);
			}
		}
	}


}
