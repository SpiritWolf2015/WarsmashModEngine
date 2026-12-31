package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.condition.unit.ABConditionIsUnitHero;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.condition.unit.ABConditionIsUnitSummoned;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABCondition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.AbilityBuilderGsonBuilder;
import com.google.gson.Gson;

import org.junit.jupiter.api.Test;

/** 职责：验证英雄与召唤物分类条件的注册契约与空单位分支。 */
public class UnitClassificationConditionContractTest {

	private static final String UNIT = "{\"type\":\"getStoredUnitByKey\","
			+ "\"key\":{\"type\":\"rawString\",\"value\":\"u\"}}";

	@Test
	public void classificationConditionsAreRegisteredAndHandleAbsentUnit() {
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final ABCondition hero = gson.fromJson("{\"type\":\"isUnitHero\",\"unit\":" + UNIT + "}", ABCondition.class);
		final ABCondition summoned = gson.fromJson("{\"type\":\"isUnitSummoned\",\"unit\":" + UNIT + "}",
				ABCondition.class);
		assertNotNull(hero);
		assertNotNull(summoned);
		assertTrue(hero instanceof ABConditionIsUnitHero);
		assertTrue(summoned instanceof ABConditionIsUnitSummoned);
		final Map<String, Object> localStore = new HashMap<>();
		assertFalse(hero.evaluate(null, null, localStore, 0));
		assertFalse(summoned.evaluate(null, null, localStore, 0));
	}
}
