package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.unitlisteners;

import java.util.Map;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.floatcallbacks.ABFloatCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABAction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABLocalStoreKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackDamageTakenModificationListenerDamageModResult;

/** 职责：把本次伤害减少指定数量并保持在下限之上。 */
public class ABActionDamageTakenModificationReduceDamage implements ABAction {

	private ABFloatCallback amount;
	private ABFloatCallback minimum;

	@Override
	public void runAction(final CSimulation game, final CUnit caster, final Map<String, Object> localStore,
			final int castId) {
		final CUnitAttackDamageTakenModificationListenerDamageModResult result =
				(CUnitAttackDamageTakenModificationListenerDamageModResult) localStore
						.get(ABLocalStoreKeys.DAMAGEMODRESULT + castId);
		final float damage = result.computeFinalDamage();
		final float reduced = Math.max(this.minimum.callback(game, caster, localStore, castId),
				damage - this.amount.callback(game, caster, localStore, castId));
		result.addBonusDamage(reduced - damage);
	}
}
