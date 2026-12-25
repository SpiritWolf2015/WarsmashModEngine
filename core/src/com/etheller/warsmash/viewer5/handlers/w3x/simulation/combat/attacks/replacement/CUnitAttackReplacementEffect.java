package com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.replacement;

import java.util.List;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackPreDamageListener;

/** 职责：攻击替换效果的数值载体，保存替换后的投射物美术、速度、弧度、追踪标志与攻击前伤害监听器。
 * 由 CUnitAttackMissile 的取值方法与 CUnitAttack 的伤害监听链消费，数值应由调用方从资产字段装配，不在此类硬编码。 */
public class CUnitAttackReplacementEffect {
	private final List<CUnitAttackPreDamageListener> preDamageListeners;
	private final float projectileArc;
	private final String projectileArt;
	private final boolean projectileHomingEnabled;
	private final int projectileSpeed;

	public CUnitAttackReplacementEffect(final List<CUnitAttackPreDamageListener> preDamageListeners,
			final float projectileArc, final String projectileArt, final boolean projectileHomingEnabled,
			final int projectileSpeed) {
		this.preDamageListeners = preDamageListeners;
		this.projectileArc = projectileArc;
		this.projectileArt = projectileArt;
		this.projectileHomingEnabled = projectileHomingEnabled;
		this.projectileSpeed = projectileSpeed;
	}

	public List<CUnitAttackPreDamageListener> getPreDamageListeners() {
		return this.preDamageListeners;
	}

	public float getProjectileArc() {
		return this.projectileArc;
	}

	public String getProjectileArt() {
		return this.projectileArt;
	}

	public boolean isProjectileHomingEnabled() {
		return this.projectileHomingEnabled;
	}

	public int getProjectileSpeed() {
		return this.projectileSpeed;
	}

	/** 当前不额外扣资源；自动施法箭的法力消耗由 CAutocastArrowDamageListener 按 Cost 字段结算。 */
	public boolean chargeResources(final CUnit unit) {
		return false;
	}
}
