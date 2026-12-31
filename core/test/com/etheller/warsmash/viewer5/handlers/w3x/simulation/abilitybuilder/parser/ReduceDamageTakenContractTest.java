package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.HashMap;
import java.util.Map;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.unitlisteners.ABActionDamageTakenModificationReduceDamage;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABAction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABLocalStoreKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.AbilityBuilderGsonBuilder;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackDamageTakenModificationListenerDamageModResult;
import com.google.gson.Gson;

import org.junit.jupiter.api.Test;

/** 职责：验证减少伤害动作的注册契约、减少量与下限分支。 */
public class ReduceDamageTakenContractTest {

	private static final String JSON = "{\"type\":\"reduceDamageTaken\",\"amount\":{\"type\":\"rawFloat\",\"value\":12},"
			+ "\"minimum\":{\"type\":\"rawFloat\",\"value\":3}}";

	@Test
	public void reduceDamageKeepsMinimumAndSubtractsAmount() {
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final ABAction action = gson.fromJson(JSON, ABAction.class);
		assertNotNull(action);
		assertEquals(ABActionDamageTakenModificationReduceDamage.class, action.getClass());
		final Map<String, Object> localStore = new HashMap<>();
		localStore.put(ABLocalStoreKeys.DAMAGEMODRESULT + 0,
				new CUnitAttackDamageTakenModificationListenerDamageModResult(20, 0));
		action.runAction(null, null, localStore, 0);
		assertEquals(8, computeDamage(localStore), 0.001);
	}

	@Test
	public void reduceDamageNeverGoesBelowMinimum() {
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final ABAction action = gson.fromJson(JSON, ABAction.class);
		final Map<String, Object> localStore = new HashMap<>();
		localStore.put(ABLocalStoreKeys.DAMAGEMODRESULT + 0,
				new CUnitAttackDamageTakenModificationListenerDamageModResult(5, 2));
		action.runAction(null, null, localStore, 0);
		assertEquals(3, computeDamage(localStore), 0.001);
	}

	private static float computeDamage(final Map<String, Object> localStore) {
		final CUnitAttackDamageTakenModificationListenerDamageModResult result =
				(CUnitAttackDamageTakenModificationListenerDamageModResult) localStore
						.get(ABLocalStoreKeys.DAMAGEMODRESULT + 0);
		return result.computeFinalDamage();
	}
}
