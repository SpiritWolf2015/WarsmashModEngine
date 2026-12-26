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

/** 职责：验证剩余区域/波次配置的解析契约、id 集合、占位边界与数据字段来源。 */
public class RemainingAreaAbilitiesConfigurationTest {

	@Test
	public void remainingAreaAbilitiesParseWithDataDrivenAndPlaceholderBoundary() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "remainingAreaAbilities.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("getAbilityArea"), "radius must come from the confirmed Area field");
		assertTrue(json.contains("getAbilityDataAsFloat"), "values must come from confirmed Data fields");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(3, file.getAbilityList().size());
		assertEquals(List.of("AOhw"), idsOf(file.getAbilityList().get(0)));
		assertEquals(List.of("Advc"), idsOf(file.getAbilityList().get(1)));
		assertEquals(AbilityBuilderType.NORMAL_POINTTARGET, file.getAbilityList().get(0).getType());
		assertEquals(AbilityBuilderType.NORMAL_POINTTARGET, file.getAbilityList().get(1).getType());
		assertEquals(AbilityBuilderType.PASSIVE, file.getAbilityList().get(2).getType());
		assertEquals(10, file.getAbilityList().get(2).getIds().size());
		assertNull(file.getAbilityList().get(2).getOnEndCasting(), "placeholder must not claim behavior actions");
		assertNull(file.getAbilityList().get(2).getOnAddAbility(), "placeholder must not claim passive behavior");
		final List<String> ranges = new ArrayList<>();
		final List<String> values = new ArrayList<>();
		collectFieldTypes(JsonParser.parseString(json), "range", ranges);
		collectFieldTypes(JsonParser.parseString(json), "amount", values);
		collectFieldTypes(JsonParser.parseString(json), "damage", values);
		for (final String type : ranges) {
			assertEquals("getAbilityArea", type, "radius must not be a literal");
		}
		for (final String type : values) {
			assertEquals("getAbilityDataAsFloat", type, "value must not be a literal");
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
