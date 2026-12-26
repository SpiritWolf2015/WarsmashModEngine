package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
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

/** 职责：验证 43 个被动与剩余 orb 按语义表分组接线的解析契约、id 集合与字段来源。 */
public class DataDrivenPassivesConfigurationTest {

	@Test
	public void dataDrivenPassivesParseWithSemanticFields() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "dataDrivenPassives.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("getAbilityDataAsFloat"), "values must come from the ability data fields");
		assertTrue(json.contains("PASSIVE_STATS"), "the regen group must use the stat template");
		assertTrue(json.contains("periodicExecute"), "the dot group must tick on the simulation clock");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(13, file.getAbilityList().size());
		assertEquals(List.of("Arel"), idsOf(file.getAbilityList().get(0)));
		assertEquals(AbilityBuilderType.TEMPLATE, file.getAbilityList().get(0).getType());
		assertEquals(AbilityBuilderTemplateType.PASSIVE_STATS, file.getAbilityList().get(0).getTemplateType());
		assertEquals(List.of("Acor", "Aliq"), idsOf(file.getAbilityList().get(1)));
		assertEquals(List.of("Awar"), idsOf(file.getAbilityList().get(2)));
		assertEquals(List.of("Aflk", "Afsh"), idsOf(file.getAbilityList().get(5)));
		assertEquals(List.of("AIcb"), idsOf(file.getAbilityList().get(10)));
		assertEquals(List.of("AIlp"), idsOf(file.getAbilityList().get(11)));
		final Set<String> allIds = new HashSet<>();
		for (final AbilityBuilderParser parser : file.getAbilityList()) {
			for (final String id : idsOf(parser)) {
				assertTrue(allIds.add(id), "no code may be declared twice");
			}
		}
		assertEquals(43, allIds.size());
		assertTrue(allIds.contains("AIcb"));
		assertTrue(allIds.contains("Afbk"));
		assertTrue(allIds.contains("Awar"));
		assertTrue(allIds.contains("Assk"));
		assertNull(file.getAbilityList().get(12).getOnAddAbility());
		assertEquals(26, file.getAbilityList().get(12).getIds().size());
	}

	private static List<String> idsOf(final AbilityBuilderParser parser) {
		final List<String> ids = new ArrayList<>();
		for (final AbilityBuilderDupe dupe : parser.getIds()) {
			ids.add(dupe.getId());
		}
		return ids;
	}
}
