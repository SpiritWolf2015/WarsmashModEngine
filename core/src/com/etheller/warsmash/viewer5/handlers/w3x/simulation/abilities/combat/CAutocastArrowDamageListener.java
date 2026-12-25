package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.combat;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CWeaponType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackEffectListenerStacking;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackPreDamageListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackPreDamageListenerDamageModResult;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;

/** 职责：自动施法箭的攻击前伤害监听器，仅在开关打开且法力足够时把 DataA 伤害加入本次攻击并扣除 Cost 法力。 */
public class CAutocastArrowDamageListener implements CUnitAttackPreDamageListener {
	private final CAbilityColdArrows ability;

	public CAutocastArrowDamageListener(final CAbilityColdArrows ability) {
		this.ability = ability;
	}

	/** 关闭自动施法或法力不足时退化为普通攻击；法力与伤害数值都取能力当前等级的数据，不引入随机数。 */
	@Override
	public CUnitAttackEffectListenerStacking onAttack(final CSimulation simulation, final CUnit attacker,
			final AbilityTarget target, final CWeaponType weaponType, final CAttackType attackType,
			final CDamageType damageType, final CUnitAttackPreDamageListenerDamageModResult damageResult) {
		if (this.ability.isAutoCastActive() && (attacker.getMana() >= this.ability.getArrowManaCost())) {
			damageResult.addBonusDamage(this.ability.getArrowDamage());
			attacker.setMana(attacker.getMana() - this.ability.getArrowManaCost());
		}
		return new CUnitAttackEffectListenerStacking();
	}
}
