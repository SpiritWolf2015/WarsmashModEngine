package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.AbilityBuilderGsonBuilder;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

/** 职责：验证复杂召唤/复活/引导配置的解析契约、id 集合与数据字段来源。 */
public class ComplexSummonsConfigurationTest {

	@Test
	public void complexSummonsParseWithDataDrivenUnitAndDuration() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "complexSummons.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("getAbilityUnitId"), "summoned unit must come from the UnitID1 field");
		assertTrue(json.contains("getAbilityDataAsInteger"), "summon or corpse count must come from a confirmed Data field");
		assertTrue(json.contains("getAbilityArea"), "corpse search must use the confirmed Area field");
		assertTrue(json.contains("resurrect"), "resurrection must use the existing resurrect action");
		assertTrue(json.contains("beginChanneling"), "channeling must use the existing channel actions");
		assertTrue(json.contains("isStackingFlagSet"), "parasite summon must be gated by the KILLUNIT bit");
		assertTrue(json.contains("\"dataField\": \"D\""), "parasite Poi4 field must be named");
		assertTrue(json.contains("\"flag\": \"KILLUNIT\""), "the KILLUNIT stacking flag must be named");
		assertTrue(json.contains("createDeathReplacementEffect"), "parasite must use the death replacement shape");
		assertTrue(json.contains("removeDeathReplacementEffect"), "death replacement must be removed in pairs");
		assertTrue(json.contains("getStoredDeathReplacementByKey"), "removal must read the stored listener");
		assertTrue(json.contains("createTimedTickingBuff"), "parasite poison must use the ticking buff shape");
		assertTrue(json.contains("parasiteDot"), "parasite periodic damage must have its own unique key");
		assertTrue(json.contains("createNonStackingStatBuff"), "parasite factors must use existing stat buffs");
		assertTrue(json.contains("getSecondBuffId"), "summoned units must use the second buff id");
		assertTrue(json.contains("getDyingUnit"), "summon location must come from the dying unit");assertTrue(json.contains("iterateUnitsInRangeOfLocationMatchingCondition"), "inferno must use range iteration");assertTrue(json.contains("\"dataField\": \"A\""), "Uin1 damage field must be named");
		final List<String> durations = new ArrayList<>();
		collectFieldTypes(JsonParser.parseString(json), "duration", durations);
		for (final String type : durations) {
			assertTrue(!"rawFloat".equals(type), "no hardcoded duration literal");
		}
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(9, file.getAbilityList().size());
		assertEquals(List.of("AIan", "AIrs", "ACad"), idsOf(file.getAbilityList().get(0)));
		assertEquals(List.of("Aps2"), idsOf(file.getAbilityList().get(1)));
		assertEquals(List.of("ANdo"), idsOf(file.getAbilityList().get(2)));
		assertEquals(List.of("ANin", "AUin"), idsOf(file.getAbilityList().get(3)));
		assertEquals(List.of("ANpa"), idsOf(file.getAbilityList().get(4)));
		assertEquals(List.of("ANsl"), idsOf(file.getAbilityList().get(5)));
		assertEquals(List.of("ANwm"), idsOf(file.getAbilityList().get(6)));
		assertEquals(List.of("Abtl"), idsOf(file.getAbilityList().get(7)));
		assertEquals(List.of("Agyd"), idsOf(file.getAbilityList().get(8)));
		assertEquals(AbilityBuilderType.NORMAL_NOTARGET, file.getAbilityList().get(0).getType());
		assertEquals(AbilityBuilderType.NORMAL_UNITTARGET, file.getAbilityList().get(1).getType());
		assertEquals(1, file.getAbilityList().get(1).getOnBeginCasting().size());
		assertEquals(1, file.getAbilityList().get(1).getOnEndChannel().size());
		for (int i = 2; i < 9; i++) {
			assertNotNull(file.getAbilityList().get(i).getOnEndCasting());
			assertTrue(!file.getAbilityList().get(i).getOnEndCasting().isEmpty());
		}
	}

	private static void collectFieldTypes(final JsonElement element, final String field, final List<String> out) {
		if (element.isJsonObject()) {
			final JsonObject object = element.getAsJsonObject();
			final JsonElement value = object.get(field);
			if ((value != null) && value.isJsonObject()) {
				final JsonElement type = value.getAsJsonObject().get("type");
				if (type != null) {
					out.add(type.getAsString());
				}
			}
			for (final String key : object.keySet()) {
				collectFieldTypes(object.get(key), field, out);
			}
		} else if (element.isJsonArray()) {
			for (final JsonElement child : element.getAsJsonArray()) {
				collectFieldTypes(child, field, out);
			}
		}
	}

	private static List<String> idsOf(final AbilityBuilderParser parser) {
		final List<String> ids = new ArrayList<>();
		for (final AbilityBuilderDupe dupe : parser.getIds()) {
			ids.add(dupe.getId());
		}
		return ids;
	}
}
