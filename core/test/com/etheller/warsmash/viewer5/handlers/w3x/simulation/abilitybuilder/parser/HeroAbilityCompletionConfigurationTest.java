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

/** 职责：验证英雄技能补完配置的解析契约、id 集合与数据字段来源。 */
public class HeroAbilityCompletionConfigurationTest {

	@Test
	public void heroAbilityCompletionParseWithDataDrivenDurationAndDefense() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "heroAbilityCompletion.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("getAbilityDataAsFloat"), "duration and armor must come from confirmed Data fields");
		assertTrue(json.contains("getAbilityDuration"), "hero duration must come from the ability duration");
		assertTrue(json.contains("addDefenseBonus"), "frost armor must use the existing defense bonus action");
		assertTrue(json.contains("createTimedTickingBuff"), "soul burn must use the confirmed ticking buff shape");
		assertTrue(json.contains("soulBurn"), "soul burn periodic damage must have its own unique key");
		assertTrue(json.contains("createNonStackingStatBuff"), "soul burn reductions must use existing stat buffs");
		assertTrue(json.contains("removeNonStackingStatBuff"), "stat buffs must be removed in pairs");
		assertTrue(json.contains("getStoredNonStackingStatBuffByKey"), "removal must read stored buffs");
		assertTrue(json.contains("negativeFloat"), "reduction columns must be negative float callbacks");
		assertTrue(json.contains("\"ALLATKPCT\""), "Nso3 must use the existing attack percentage buff type");
		assertTrue(json.contains("\"MVSPDPCT\""), "Nso4 must use the existing move speed buff type");
		assertTrue(json.contains("\"ATKSPD\""), "Nso5 must use the existing attack speed buff type");
		assertTrue(json.contains("\"dataField\": \"B\""), "Nso2 tick interval field must be named");
		assertTrue(json.contains("\"dataField\": \"C\""), "Nso3 attack reduction field must be named");
		assertTrue(json.contains("\"dataField\": \"D\""), "Nso4 move speed reduction field must be named");
		assertTrue(json.contains("\"dataField\": \"E\""), "Nso5 attack speed reduction field must be named");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(2, file.getAbilityList().size());
		assertEquals(List.of("AUfa", "AUfu"), idsOf(file.getAbilityList().get(0)));
		assertEquals(List.of("ANso"), idsOf(file.getAbilityList().get(1)));
		for (final AbilityBuilderParser parser : file.getAbilityList()) {
			assertEquals(AbilityBuilderType.NORMAL_UNITTARGET, parser.getType());
			assertEquals(2, parser.getOnEndCasting().size());
		}
		final List<String> durations = new ArrayList<>();
		final List<String> defenses = new ArrayList<>();
		final List<String> delays = new ArrayList<>();
		collectFieldTypes(JsonParser.parseString(json), "duration", durations);
		collectFieldTypes(JsonParser.parseString(json), "defenseValue", defenses);
		collectFieldTypes(JsonParser.parseString(json), "delaySeconds", delays);
		for (final String type : durations) {
			final boolean dataField = "getAbilityDataAsFloat".equals(type);
			final boolean abilityDuration = "getAbilityDuration".equals(type);
			assertTrue(dataField || abilityDuration, "duration must not be a literal");
		}
		for (final String type : defenses) {
			assertEquals("getAbilityDataAsFloat", type, "armor bonus must not be a literal");
		}
		assertEquals(1, delays.size(), "soul burn must declare one tick interval");
		for (final String type : delays) {
			assertEquals("getAbilityDataAsFloat", type, "tick interval must not be a literal");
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
