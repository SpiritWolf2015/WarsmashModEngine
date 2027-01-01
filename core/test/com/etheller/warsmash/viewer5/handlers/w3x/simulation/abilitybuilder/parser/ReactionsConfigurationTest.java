package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.AbilityBuilderGsonBuilder;
import com.google.gson.Gson;

import org.junit.jupiter.api.Test;

/** 职责：验证反应子族配置的解析契约、id 集合与速度因素来源。 */
public class ReactionsConfigurationTest {

	@Test
	public void reactionsParseWithSemanticFields() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "reactions.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("createNonStackingStatBuff"), "speed factors must use existing stat buffs");
		assertTrue(json.contains("removeNonStackingStatBuff"), "stat buffs must be removed in pairs");
		assertTrue(json.contains("getStoredNonStackingStatBuffByKey"), "removal must read stored buffs");
		assertTrue(json.contains("negativeFloat"), "speed factors must be negative float callbacks");
		assertTrue(json.contains("\"dataField\": \"C\""), "Def3 movement factor field must be named");
		assertTrue(json.contains("\"dataField\": \"D\""), "Def4 attack rate factor field must be named");
		assertTrue(json.contains("iddMvspd"), "Def3 buff must be stored for removal");
		assertTrue(json.contains("iddAtkspd"), "Def4 buff must be stored for removal");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(5, file.getAbilityList().size());
		assertEquals(List.of("ANss"), idsOf(file.getAbilityList().get(0)));
		assertEquals(List.of("ANse"), idsOf(file.getAbilityList().get(1)));
		assertEquals(List.of("AIdd"), idsOf(file.getAbilityList().get(2)));
		assertEquals(List.of("Adef"), idsOf(file.getAbilityList().get(3)));
		assertEquals(List.of("Amdf"), idsOf(file.getAbilityList().get(4)));
		assertNotNull(file.getAbilityList().get(2).getOnAddAbility());
		assertNotNull(file.getAbilityList().get(2).getOnRemoveAbility());
		assertTrue(!file.getAbilityList().get(2).getOnRemoveAbility().isEmpty());
		final Set<String> allIds = new HashSet<>();
		for (final AbilityBuilderParser parser : file.getAbilityList()) {
			for (final String id : idsOf(parser)) {
				assertTrue(allIds.add(id), "no code may be declared twice");
			}
		}
		assertEquals(5, allIds.size());
	}

	private static List<String> idsOf(final AbilityBuilderParser parser) {
		final List<String> ids = new ArrayList<>();
		for (final AbilityBuilderDupe dupe : parser.getIds()) {
			ids.add(dupe.getId());
		}
		return ids;
	}
}
