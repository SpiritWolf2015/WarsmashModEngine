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

/** 职责：验证区域/波次子族配置的解析契约、id 集合与数据字段来源。 */
public class AreaWaveAbilitiesConfigurationTest {

	@Test
	public void areaWaveAbilitiesParseWithDataDrivenAreaAndDamage() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "areaWaveAbilities.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("getAbilityArea"), "radius must come from the confirmed Area field");
		assertTrue(json.contains("getAbilityDataAsFloat"), "damage must come from a confirmed Data field");
		assertTrue(json.contains("getAbilityDuration"), "wave duration must come from the ability duration");
		assertTrue(json.contains("createTimedTickingBuff"), "waves must use the existing ticking buff template");
		assertTrue(json.contains("subtractMp"), "death and decay must apply the confirmed per-unit mana loss");
		assertTrue(json.contains("getFirstEffectId"), "effect models must come from the EfctID1 asset row");
		assertTrue(json.contains("\"type\": \"f+\""), "Ctc2 extra damage must use the existing f+ shape");
		assertTrue(json.contains("createNonStackingStatBuff"), "Ctc3/Ctc4 must use existing stat buffs");
		assertTrue(json.contains("removeNonStackingStatBuff"), "stat buffs must be removed in pairs");
		assertTrue(json.contains("getStoredNonStackingStatBuffByKey"), "removal must read stored buffs");
		assertTrue(json.contains("negativeFloat"), "slow factors must be negative float callbacks");
		assertTrue(json.contains("\"dataField\": \"B\""), "Ctc2 extra damage field must be named");
		assertTrue(json.contains("\"dataField\": \"C\""), "Ctc3 slow field must be named");
		assertTrue(json.contains("\"dataField\": \"D\""), "Ctc4 slow field must be named");
		assertTrue(json.contains("createLocationFromOffset"), "Ucs3 wave distance must use the offset shape");
		assertTrue(json.contains("getAngleBetweenLocations"), "wave direction must come from caster and target");
		assertTrue(json.contains("getUnitLocation"), "wave origin must come from the caster");
		assertTrue(json.contains("createTimedTickingBuff"), "Nbf5 must use the ticking buff shape");
		assertTrue(json.contains("breathFrostDot"), "breath dot must have its own unique key");
		assertTrue(json.contains("\"dataField\": \"C\""), "Ucs3 distance field must be named");
		assertTrue(json.contains("\"dataField\": \"E\""), "Nbf5 per-second damage field must be named");
		assertTrue(json.contains("getBuffCastingUnit"), "breath dot source must be the buff caster");
		assertTrue(json.contains("earthquakeWave"), "earthquake must keep its unique wave key");
		assertTrue(json.contains("createTimedBuff"), "Oeq3 slow must use the existing timed buff shape");
		assertTrue(json.contains("oeqMvspd"), "Oeq3 slow must be stored for removal");
		assertTrue(json.contains("\"dataField\": \"A\""), "Oeq1 effect delay field must be named");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
			assertEquals(7, file.getAbilityList().size());
			assertEquals(List.of("ACbf"), idsOf(file.getAbilityList().get(0)));
			assertEquals(List.of("ACtc"), idsOf(file.getAbilityList().get(1)));
			assertEquals(List.of("Adtn"), idsOf(file.getAbilityList().get(2)));
			assertEquals(List.of("Advm"), idsOf(file.getAbilityList().get(3)));
			assertEquals(List.of("AOeq"), idsOf(file.getAbilityList().get(4)));
			assertEquals(List.of("Alsh"), idsOf(file.getAbilityList().get(5)));
			assertEquals(List.of("ANmo"), idsOf(file.getAbilityList().get(6)));
		for (final AbilityBuilderParser parser : file.getAbilityList()) {
			assertEquals(AbilityBuilderType.NORMAL_POINTTARGET, parser.getType());
			assertNotNull(parser.getOnEndCasting());
			assertTrue(!parser.getOnEndCasting().isEmpty());
		}
			assertEquals(3, file.getAbilityList().get(4).getOnEndCasting().size());
			assertEquals(3, file.getAbilityList().get(6).getOnEndCasting().size());
			final List<String> ranges = new ArrayList<>();
			final List<String> damages = new ArrayList<>();
			final List<String> durations = new ArrayList<>();
			final List<String> operands = new ArrayList<>();
			collectFieldTypes(JsonParser.parseString(json), "range", ranges);
			collectFieldTypes(JsonParser.parseString(json), "damage", damages);
			collectFieldTypes(JsonParser.parseString(json), "duration", durations);
			collectAddFloatOperandTypes(JsonParser.parseString(json), operands);
			assertTrue(!ranges.isEmpty(), "area iteration must be present");
			assertTrue(!damages.isEmpty(), "damage actions must be present");
			for (final String type : ranges) {
				assertTrue("getAbilityArea".equals(type) || "getAbilityDataAsFloat".equals(type), "radius not a literal");
			}
			for (final String type : damages) {
				assertTrue("getAbilityDataAsFloat".equals(type) || "f+".equals(type), "damage must not be a literal");
			}
			for (final String type : operands) {
					assertEquals("getAbilityDataAsFloat", type, "f+ operands must come from data fields");
			}
		for (final String type : durations) {
			assertEquals("getAbilityDuration", type, "duration must not be a literal");
		}
	}

	private static void collectAddFloatOperandTypes(final JsonElement element, final List<String> out) {
		if (element.isJsonObject()) {
			final JsonObject object = element.getAsJsonObject();
			final JsonElement type = object.get("type");
			if ((type != null) && "f+".equals(type.getAsString())) {
				for (final String operand : new String[] { "value1", "value2" }) {
					final JsonElement value = object.get(operand);
					if ((value != null) && value.isJsonObject()) {
						out.add(value.getAsJsonObject().get("type").getAsString());
					}
				}
			}
			for (final String key : object.keySet()) {
				collectAddFloatOperandTypes(object.get(key), out);
			}
		} else if (element.isJsonArray()) {
			for (final JsonElement child : element.getAsJsonArray()) {
				collectAddFloatOperandTypes(child, out);
			}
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
