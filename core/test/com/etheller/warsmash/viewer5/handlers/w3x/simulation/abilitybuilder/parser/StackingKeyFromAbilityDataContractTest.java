package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitTypeRequirement;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.stringcallbacks.ABCallbackGetStackingKeyFromAbilityData;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.stringcallbacks.ABStringCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABLocalStoreKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.AbilityBuilderGsonBuilder;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.types.impl.CAbilityTypeAbilityBuilderLevelData;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.NonStackingStatBuff;
import com.google.gson.Gson;

import org.junit.jupiter.api.Test;

/** 职责：验证叠加键形状的注册契约、位命中与未命中分支及标签位序。 */
public class StackingKeyFromAbilityDataContractTest {

	private static final Gson GSON = AbilityBuilderGsonBuilder.create();

	@Test
	public void registeredShapeResolvesToNewCallback() {
		final ABStringCallback callback = parse("MOVEMENT");
		assertEquals(ABCallbackGetStackingKeyFromAbilityData.class, callback.getClass());
	}

	@Test
	public void damageOnlyFlagsUseNonStackingKey() {
		assertEquals("poisonMovement", parse("MOVEMENT").callback(null, null, store("1"), 0));
		assertEquals("poisonMovement", parse("ATTACKRATE").callback(null, null, store("1"), 0));
		assertEquals("poisonMovement", parse("MOVEMENT").callback(null, null, store("-"), 0));
	}

	@Test
	public void setBitReturnsAllowStackingKey() {
		assertEquals(NonStackingStatBuff.ALLOW_STACKING_KEY,
				parse("MOVEMENT").callback(null, null, store("3"), 0));
		assertEquals(NonStackingStatBuff.ALLOW_STACKING_KEY,
				parse("ATTACKRATE").callback(null, null, store("5"), 0));
	}

	@Test
	public void everyConfirmedFlagHasItsOwnBit() {
		final String[] names = { "DAMAGE", "MOVEMENT", "ATTACKRATE", "KILLUNIT" };
		final String[] values = { "1", "2", "4", "8" };
		for (int i = 0; i < names.length; i++) {
			assertEquals(NonStackingStatBuff.ALLOW_STACKING_KEY,
					parse(names[i]).callback(null, null, store(values[i]), 0));
			assertEquals("poisonMovement", parse(names[i]).callback(null, null, store("0"), 0));
		}
	}

	@Test
	public void unknownFlagIsRejected() {
		try {
			parse("UNKNOWN").callback(null, null, store("1"), 0);
			fail("unknown flag must be rejected");
		}
		catch (final IllegalArgumentException expected) {
			assertEquals("unknown stacking flag: UNKNOWN", expected.getMessage());
		}
	}

	private static ABStringCallback parse(final String flag) {
		final String json = "{\"type\":\"getStackingKeyFromAbilityData\",\"dataField\":\"D\",\"flag\":\"" + flag
				+ "\",\"nonStackingKey\":{\"type\":\"rawString\",\"value\":\"poisonMovement\"}}";
		return GSON.fromJson(json, ABStringCallback.class);
	}

	private static Map<String, Object> store(final String stackingFlags) {
		final List<String> data = new ArrayList<>();
		data.add("4");
		data.add("0");
		data.add("0");
		data.add(stackingFlags);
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
