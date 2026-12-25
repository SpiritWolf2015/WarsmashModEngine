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

/** 职责：验证物品法球攻击附带伤害配置的解析契约、id 集合与数据字段来源。 */
public class OrbDamageBonusConfigurationTest {

	@Test
	public void orbDamageBonusConfigurationParsesWithDataDrivenDamage() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "orbDamageBonuses.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("getAbilityDataAsFloat"), "damage must come from the ability data field");
		assertTrue(json.contains("\"dataField\": \"A\""), "the confirmed DataA field must be named");
		assertTrue(!json.contains("rawFloat"), "no hardcoded damage literal");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(1, file.getAbilityList().size());
		final AbilityBuilderParser parser = file.getAbilityList().get(0);
		assertEquals(AbilityBuilderType.PASSIVE, parser.getType());
		final List<String> ids = new ArrayList<>();
		for (final AbilityBuilderDupe dupe : parser.getIds()) {
			ids.add(dupe.getId());
		}
		assertEquals(8, ids.size());
		assertTrue(ids.contains("AIfb"));
		assertTrue(ids.contains("AIlb"));
		assertTrue(ids.contains("AIob"));
		assertTrue(ids.contains("AIzb"));
		assertTrue(ids.contains("AHfa"));
		assertTrue(ids.contains("AEpa"));
		assertTrue(ids.contains("ANba"));
		assertTrue(ids.contains("ANbs"));
		assertNotNull(parser.getOnAddAbility());
		assertEquals(2, parser.getOnAddAbility().size());
	}
}
