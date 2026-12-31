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

import org.junit.jupiter.api.Test;

/** 职责：验证敌对 dot 光环配置的 AURA 模板契约、id 集合、字段来源与距离分级 / 魔法缓冲形状。 */
public class HostileDotAuraConfigurationTest {

	@Test
	public void hostileDotAurasParseWithDataDrivenDamage() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "hostileDotAuras.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("periodicExecute"), "the aura dot must tick on the simulation clock");
		assertTrue(json.contains("subtractMp"), "the Eim2 mana per second must be applied to the aura owner");
		assertTrue(json.contains("getAbilityDataAsFloat"), "damage and duration must come from ability data");
		assertTrue(json.contains("\"dataField\": \"A\""), "the aura duration field must be named");
		assertTrue(json.contains("\"dataField\": \"B\""), "the damage per second field must be named");
		assertTrue(json.contains("\"type\": \"if\""), "the distance band and mana buffer must use the existing if shape");
		assertTrue(json.contains("\"type\": \"f<=\""), "the damage radius must use the existing f<= shape");
		assertTrue(json.contains("\"type\": \"f>=\""), "the mana buffer must use the existing f>= shape");
		assertTrue(json.contains("getDistanceBetweenLocations"), "the distance band must use the existing distance callback");
		assertTrue(json.contains("getUnitCurrentMana"), "the mana buffer must use the existing mana callback");
		assertTrue(json.contains("\"dataField\": \"C\""), "the medium damage and mana buffer fields must be named");
		assertTrue(json.contains("\"dataField\": \"D\""), "the small damage radius field must be named");
		assertTrue(json.contains("\"dataField\": \"E\""), "the smaller damage value field must be named");
		assertTrue(json.contains("onAddActions"), "the Apl3 ward must use the AURA on-add action slot");
		assertTrue(json.contains("createTimedLifeBuff"), "the ward lifetime must use the existing timed life buff");
		assertTrue(json.contains("getAbilityUnitId"), "the ward unit type must come from the Aplu asset row");
		assertTrue(json.contains("\"dataField\": \"C\""), "the ward lifetime must read the Apl3 data field");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(3, file.getAbilityList().size());
		for (final AbilityBuilderParser parser : file.getAbilityList()) {
			assertEquals(AbilityBuilderType.TEMPLATE, parser.getType());
			assertEquals(AbilityBuilderTemplateType.AURA, parser.getTemplateType());
		}
		assertEquals(List.of("Aapl"), idsOf(file.getAbilityList().get(0)));
		assertEquals(List.of("ANpi", "Apig"), idsOf(file.getAbilityList().get(1)));
		assertEquals(List.of("Atdg"), idsOf(file.getAbilityList().get(2)));
		assertEquals(2, file.getAbilityList().get(0).getAddToAuraActions().size());
		assertEquals(2, file.getAbilityList().get(1).getAddToAuraActions().size());
		assertEquals(2, file.getAbilityList().get(2).getAddToAuraActions().size());
		assertEquals(3, file.getAbilityList().get(0).getOnAddActions().size());
	}

	private static List<String> idsOf(final AbilityBuilderParser parser) {
		final List<String> ids = new ArrayList<>();
		for (final AbilityBuilderDupe dupe : parser.getIds()) {
			ids.add(dupe.getId());
		}
		return ids;
	}
}
