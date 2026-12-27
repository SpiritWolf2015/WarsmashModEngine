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

import org.junit.jupiter.api.Test;

/** 职责：验证敌对 dot 光环配置的 AURA 模板契约、id 集合与字段来源。 */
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
		assertNull(file.getAbilityList().get(2).getAddToAuraActions());
	}

	private static List<String> idsOf(final AbilityBuilderParser parser) {
		final List<String> ids = new ArrayList<>();
		for (final AbilityBuilderDupe dupe : parser.getIds()) {
			ids.add(dupe.getId());
		}
		return ids;
	}
}
