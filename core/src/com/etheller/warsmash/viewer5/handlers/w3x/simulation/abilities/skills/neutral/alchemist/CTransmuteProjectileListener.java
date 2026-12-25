package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.alchemist;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetUnitVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CAbilityProjectileListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CProjectile;

/** 职责：转化技能的投射物监听器，仅在命中存活单位时触发转化结算。 */
public class CTransmuteProjectileListener implements CAbilityProjectileListener {
	private final CAbilityTransmute outer;
	private final CUnit caster;

	public CTransmuteProjectileListener(final CAbilityTransmute outer, final CUnit caster) {
		this.outer = outer;
		this.caster = caster;
	}

	@Override
	public void onLaunch(final CSimulation game, final CProjectile projectile, final AbilityTarget target) {
	}

	@Override
	public void onHit(final CSimulation game, final CProjectile projectile, final AbilityTarget target) {
		final CUnit hitUnit = target.visit(AbilityTargetUnitVisitor.INSTANCE);
		if ((hitUnit != null) && !hitUnit.isDead()) {
			this.outer.transmute(game, this.caster, hitUnit);
		}
	}
}
