package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.combat;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CWeaponType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackEffectListenerStacking;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackPostDamageListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackPreDamageListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackPreDamageListenerDamageModResult;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;

/** 职责：黑暗之球攻击监听器，攻击前附加 DataA 伤害，攻击结算后交给能力挂标记或直接召唤。 */
public class CBlackArrowAttackListener
		implements CUnitAttackPreDamageListener, CUnitAttackPostDamageListener {
	private final CAbilityBlackArrowSummon ability;

	public CBlackArrowAttackListener(final CAbilityBlackArrowSummon ability) {
		this.ability = ability;
	}

	@Override
	public CUnitAttackEffectListenerStacking onAttack(final CSimulation simulation, final CUnit attacker,
			final AbilityTarget target, final CWeaponType weaponType, final CAttackType attackType,
			final CDamageType damageType, final CUnitAttackPreDamageListenerDamageModResult damageResult) {
		damageResult.addBonusDamage(this.ability.getBonusDamage());
		return new CUnitAttackEffectListenerStacking();
	}

	@Override
	public void onHit(final CSimulation simulation, final CUnit attacker, final AbilityTarget target,
			final float damage) {
		this.ability.onAttackHit(simulation, attacker, target);
	}
}
