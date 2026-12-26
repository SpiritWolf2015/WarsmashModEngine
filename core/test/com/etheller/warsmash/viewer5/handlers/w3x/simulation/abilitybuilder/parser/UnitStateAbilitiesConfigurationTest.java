package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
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

/** 职责：验证单位状态法术配置的解析契约、id 集合、占位边界与数据字段来源。 */
public class UnitStateAbilitiesConfigurationTest {

	@Test
	public void unitStateAbilitiesParseWithDataDrivenAndPlaceholderBoundary() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "unitStateAbilities.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("getAbilityDataAsFloat"), "values must come from confirmed Data fields");
		assertTrue(json.contains("getAbilityDuration"), "duration must come from the ability duration");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(9, file.getAbilityList().size());
		assertEquals(List.of("Anhe"), idsOf(file.getAbilityList().get(0)));
		assertEquals(List.of("ACtb"), idsOf(file.getAbilityList().get(1)));
		assertEquals(List.of("Ablo"), idsOf(file.getAbilityList().get(2)));
		assertEquals(List.of("Afzy"), idsOf(file.getAbilityList().get(3)));
		assertEquals(List.of("Aast"), idsOf(file.getAbilityList().get(4)));
		assertEquals(List.of("Achd"), idsOf(file.getAbilityList().get(5)));
		assertEquals(List.of("Aprg"), idsOf(file.getAbilityList().get(6)));
		assertEquals(List.of("Aens", "Aweb"), idsOf(file.getAbilityList().get(7)));
		assertEquals(AbilityBuilderType.NORMAL_UNITTARGET, file.getAbilityList().get(0).getType());
		assertEquals(AbilityBuilderType.TEMPLATE, file.getAbilityList().get(2).getType());
		assertEquals(AbilityBuilderTemplateType.PASSIVE_STATS, file.getAbilityList().get(2).getTemplateType());
		assertEquals(2, file.getAbilityList().get(2).getStatBuffsFromDataFields().size());
		assertEquals(17, file.getAbilityList().get(8).getIds().size());
		assertEquals(AbilityBuilderType.PASSIVE, file.getAbilityList().get(8).getType());
		assertNull(file.getAbilityList().get(8).getOnAddAbility(), "placeholder must not claim passive behavior");
		assertNull(file.getAbilityList().get(8).getOnEndCasting(), "placeholder must not claim cast behavior");
		final List<String> values = new ArrayList<>();
		final List<String> durations = new ArrayList<>();
		collectFieldTypes(JsonParser.parseString(json), "amount", values);
		collectFieldTypes(JsonParser.parseString(json), "damage", values);
		collectFieldTypes(JsonParser.parseString(json), "duration", durations);
		for (final String type : values) {
			assertEquals("getAbilityDataAsFloat", type, "value must not be a literal");
		}
		for (final String type : durations) {
			assertEquals("getAbilityDuration", type, "duration must not be a literal");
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
