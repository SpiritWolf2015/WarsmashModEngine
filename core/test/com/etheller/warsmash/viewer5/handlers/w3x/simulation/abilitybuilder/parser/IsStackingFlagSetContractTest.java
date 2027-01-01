package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitTypeRequirement;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.condition.ABConditionIsStackingFlagSet;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABCondition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABLocalStoreKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.AbilityBuilderGsonBuilder;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.types.impl.CAbilityTypeAbilityBuilderLevelData;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.google.gson.Gson;

import org.junit.jupiter.api.Test;

/** 职责：验证叠加位条件的注册契约、位命中与未命中分支及标签位序。 */
public class IsStackingFlagSetContractTest {

	private static final Gson GSON = AbilityBuilderGsonBuilder.create();

	@Test
	public void registeredShapeResolvesToNewCondition() {
		final ABCondition condition = parse("KILLUNIT");
		assertEquals(ABConditionIsStackingFlagSet.class, condition.getClass());
	}

	@Test
	public void killUnitBitGatesSummoning() {
		assertTrue(parse("KILLUNIT").evaluate(null, null, store("8"), 0));
		assertTrue(parse("KILLUNIT").evaluate(null, null, store("9"), 0));
		assertFalse(parse("KILLUNIT").evaluate(null, null, store("1"), 0));
		assertFalse(parse("KILLUNIT").evaluate(null, null, store("0"), 0));
		assertFalse(parse("KILLUNIT").evaluate(null, null, store("-"), 0));
	}

	@Test
	public void everyConfirmedFlagHasItsOwnBit() {
		final String[] names = { "DAMAGE", "MOVEMENT", "ATTACKRATE", "KILLUNIT" };
		final String[] values = { "1", "2", "4", "8" };
		for (int i = 0; i < names.length; i++) {
			assertTrue(parse(names[i]).evaluate(null, null, store(values[i]), 0));
			assertFalse(parse(names[i]).evaluate(null, null, store("0"), 0));
		}
	}

	@Test
	public void unknownFlagIsRejected() {
		try {
			parse("UNKNOWN").evaluate(null, null, store("8"), 0);
			fail("unknown flag must be rejected");
		}
		catch (final IllegalArgumentException expected) {
			assertEquals("unknown stacking flag: UNKNOWN", expected.getMessage());
		}
	}

	private static ABCondition parse(final String flag) {
		final String json = "{\"type\":\"isStackingFlagSet\",\"flags\":{\"type\":\"getAbilityDataAsInteger\","
				+ "\"dataField\":\"D\"},\"flag\":\"" + flag + "\"}";
		return GSON.fromJson(json, ABCondition.class);
	}

	private static Map<String, Object> store(final String stackingFlags) {
		final List<String> data = new ArrayList<>();
		data.add("5");
		data.add("0");
		data.add("0");
		data.add(stackingFlags);
		data.add("1");
		final List<CAbilityTypeAbilityBuilderLevelData> levelData = new ArrayList<>();
		levelData.add(new CAbilityTypeAbilityBuilderLevelData(EnumSet.noneOf(CTargetType.class), 0, 0, 0, 0, 0, 0,
				new ArrayList<War3ID>(), new ArrayList<War3ID>(), 0, data, War3ID.NONE,
				new ArrayList<CUnitTypeRequirement>()));
		final Map<String, Object> localStore = new HashMap<>();
		localStore.put(ABLocalStoreKeys.LEVELDATA, levelData);
		localStore.put(ABLocalStoreKeys.CURRENTLEVEL, 1);
		return localStore;
	}
}
