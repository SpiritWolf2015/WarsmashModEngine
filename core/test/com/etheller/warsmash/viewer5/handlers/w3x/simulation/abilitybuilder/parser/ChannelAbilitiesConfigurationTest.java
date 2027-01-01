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

/** 职责：验证引导子族配置的解析契约、id 集合与时长字段来源。 */
public class ChannelAbilitiesConfigurationTest {

	@Test
	public void channelAbilitiesParseWithChannelActionsAndDurationFields() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "channelAbilities.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("beginChanneling"), "channel must begin with the existing action");
		assertTrue(json.contains("finishChanneling"), "channel must finish with the existing action");
		assertTrue(json.contains("getAbilityDuration"), "duration must come from the ability duration");
		assertTrue(json.contains("getAbilityCastTime"), "cast-time channels must use the confirmed Cast field");
		assertTrue(json.contains("getFirstEffectId"), "effect models must come from the EfctID1 asset row");
		assertTrue(json.contains("\"artType\": \"TARGET\""), "buff target art must use the TargetArt slot");
		assertTrue(json.contains("\"type\": \"f>=\""), "the Rpb3/Rpb4 thresholds must use the existing f>= shape");
		assertTrue(json.contains("getUnitCurrentHp"), "the minimum life requirement must read current hp");
		assertTrue(json.contains("getUnitCurrentMana"), "the minimum mana requirement must read current mana");
		assertTrue(json.contains("\"dataField\": \"C\""), "the Rpb3 minimum life field must be named");
		assertTrue(json.contains("\"dataField\": \"D\""), "the Rpb4 minimum mana field must be named");
		assertTrue(json.contains("\"type\": \"f<\""), "the Nsi2 miss chance must use the existing f< shape");
		assertTrue(json.contains("randomBoundedFloat"), "the Nsi2 miss chance must use the seeded random callback");
		assertTrue(json.contains("preDamageListenerSetMiss"), "the Nsi2 miss must use the existing listener action");
		assertTrue(json.contains("removeAttackPreDamageListener"), "the buff must remove its pre-damage listener");
		assertTrue(json.contains("createNonStackingStatBuff"), "speed must use the existing stat buff shape");
		assertTrue(json.contains("removeNonStackingStatBuff"), "stat buffs must be removed in pairs");
		assertTrue(json.contains("getStoredNonStackingStatBuffByKey"), "removal must read stored buffs");
		assertTrue(json.contains("negativeFloat"), "slow values must be read as negative floats");
		assertTrue(json.contains("\"dataField\": \"A\""), "the A speed field must be named");
		assertTrue(json.contains("\"dataField\": \"B\""), "the B speed field must be named");
		assertTrue(json.contains("createTimedTickingBuff"), "Uhf2 must use the existing ticking buff shape");
		assertTrue(json.contains("periodicExecute"), "Uhf2 damage must tick on the simulation clock");
		assertTrue(json.contains("unholyFrenzyDot"), "Uhf2 periodic damage must have its own unique key");
		assertTrue(json.contains("getBuffCastingUnit"), "Uhf2 damage source must be the buff caster");
		assertTrue(json.contains("clfMvspd"), "Nsi3 movement adjustment must be stored for removal");
			assertTrue(json.contains("clfAtkspd"), "Nsi4 attack rate adjustment must be stored for removal");
			assertTrue(json.contains("\"type\": \"fMin\""), "mfl3/mfl4 caps must use the existing fMin shape");
			assertTrue(json.contains("isUnitHero"), "mfl4 hero cap must use the existing hero condition");
			assertTrue(json.contains("\"dataField\": \"C\""), "mfl3 unit cap field must be named");
			assertTrue(json.contains("\"dataField\": \"D\""), "mfl4 hero cap field must be named");
			assertTrue(json.contains("\"dataField\": \"E\""), "mfl5 interval field must be named");
			final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(8, file.getAbilityList().size());
		assertEquals(List.of("Apos"), idsOf(file.getAbilityList().get(0)));
		assertEquals(List.of("Arpb"), idsOf(file.getAbilityList().get(1)));
		assertEquals(List.of("Amfl"), idsOf(file.getAbilityList().get(2)));
		assertEquals(List.of("ANrc"), idsOf(file.getAbilityList().get(3)));
		assertEquals(List.of("Aclf"), idsOf(file.getAbilityList().get(4)));
		assertEquals(List.of("ANsu", "Aams"), idsOf(file.getAbilityList().get(5)));
		assertEquals(List.of("Apsh"), idsOf(file.getAbilityList().get(6)));
		assertEquals(List.of("Auhf"), idsOf(file.getAbilityList().get(7)));
		assertEquals(AbilityBuilderType.NORMAL_UNITTARGET, file.getAbilityList().get(0).getType());
		assertEquals(AbilityBuilderType.NORMAL_POINTTARGET, file.getAbilityList().get(1).getType());
		assertEquals(AbilityBuilderType.NORMAL_NOTARGET, file.getAbilityList().get(2).getType());
		assertEquals(3, file.getAbilityList().get(3).getOnEndCasting().size());
		for (final AbilityBuilderParser parser : file.getAbilityList()) {
			assertNotNull(parser.getOnBeginCasting());
			assertTrue(!parser.getOnBeginCasting().isEmpty());
			assertNotNull(parser.getOnEndChannel());
			assertNotNull(parser.getOnEndCasting());
			assertTrue(!parser.getOnEndCasting().isEmpty());
		}
		final List<String> durations = new ArrayList<>();
		final List<String> ranges = new ArrayList<>();
		final List<String> damages = new ArrayList<>();
		collectFieldTypes(JsonParser.parseString(json), "duration", durations);
		collectFieldTypes(JsonParser.parseString(json), "range", ranges);
		collectFieldTypes(JsonParser.parseString(json), "damage", damages);
		for (final String type : durations) {
			assertTrue("getAbilityDuration".equals(type) || "getAbilityCastTime".equals(type), "duration must not be a literal");
		}
		for (final String type : ranges) {
			assertEquals("getAbilityArea", type, "radius must not be a literal");
		}
			for (final String type : damages) {
					assertTrue("getAbilityDataAsFloat".equals(type) || "fMin".equals(type), "damage not a literal");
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
