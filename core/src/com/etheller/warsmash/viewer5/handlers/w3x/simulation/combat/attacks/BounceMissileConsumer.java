package com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks;
import static com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissileBounce.*;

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

	public  final class BounceMissileConsumer implements CUnitEnumFunction {
		static final BounceMissileConsumer INSTANCE = new BounceMissileConsumer();
		final Rectangle rect = new Rectangle();
		CUnitAttackMissileBounce attack;
		CSimulation simulation;
		CUnit source;
		CWidget target;
		float x;
		float y;
		float damage;
		int bounceIndex;
		CUnitAttackListener attackListener;
		boolean launched = false;

		public void nextBounce(final CSimulation simulation, final CUnit source, final CWidget target,
				final CUnitAttackMissileBounce attack, final float x, final float y, final float damage,
				final int bounceIndex, final CUnitAttackListener attackListener) {
			this.simulation = simulation;
			this.source = source;
			this.target = target;
			this.attack = attack;
			this.x = x;
			this.y = y;
			this.damage = damage;
			this.bounceIndex = bounceIndex;
			this.attackListener = attackListener;
			this.launched = false;
			final float doubleMaxArea = attack.areaOfEffectFullDamage
					+ (this.simulation.getGameplayConstants().getCloseEnoughRange() * 2);
			final float maxArea = doubleMaxArea / 2;
			this.rect.set(x - maxArea, y - maxArea, doubleMaxArea, doubleMaxArea);
			simulation.getWorldCollision().enumUnitsInRect(this.rect, this);

		}

		@Override
		public boolean call(final CUnit enumUnit) {
			if (enumUnit == this.target) {
				return false;
			}
			if (enumUnit.canBeTargetedBy(this.simulation, this.source, this.attack.areaOfEffectTargets)) {
				if (this.launched) {
					throw new IllegalStateException("already launched");
				}
				final float dx = enumUnit.getX() - this.x;
				final float dy = enumUnit.getY() - this.y;
				final float angle = (float) Math.atan2(dy, dx);
				this.simulation.createProjectile(this.source, this.x, this.y, angle, this.attack, enumUnit,
						this.damage * (1.0f - this.attack.damageLossFactor), this.bounceIndex, this.attackListener);
				this.launched = true;
				return true;
			}
			return false;
		}
	}
