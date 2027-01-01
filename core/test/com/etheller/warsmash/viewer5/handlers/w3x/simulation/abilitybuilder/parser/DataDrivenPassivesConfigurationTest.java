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
		assertTrue(json.contains("subtractMp"), "the Prg6 mana loss must use the existing subtractMp action");
		assertTrue(json.contains("\"type\": \"f<\""), "the War1 chance must use the existing f< shape");
		assertTrue(json.contains("randomBoundedFloat"), "the War1 chance must use the seeded random callback");
			assertTrue(json.contains("\"dataField\": \"A\""), "the War1 chance field must be named");
			assertTrue(json.contains("createNonStackingStatBuff"), "liq2/liq3 must use existing stat buffs");
			assertTrue(json.contains("removeNonStackingStatBuff"), "stat buffs must be removed in pairs");
			assertTrue(json.contains("getStoredNonStackingStatBuffByKey"), "removal must read stored buffs");
			assertTrue(json.contains("negativeFloat"), "slow factors must be negative float callbacks");
			assertTrue(json.contains("\"dataField\": \"B\""), "liq2 slow field must be named");
			assertTrue(json.contains("\"dataField\": \"C\""), "liq3 slow field must be named");
			final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
			assertEquals(13, file.getAbilityList().size());
			assertEquals(List.of("Arel"), idsOf(file.getAbilityList().get(0)));
			assertEquals(AbilityBuilderType.TEMPLATE, file.getAbilityList().get(0).getType());
			assertEquals(AbilityBuilderTemplateType.PASSIVE_STATS, file.getAbilityList().get(0).getTemplateType());
			assertEquals(List.of("Acor"), idsOf(file.getAbilityList().get(1)));
			assertEquals(List.of("Aliq"), idsOf(file.getAbilityList().get(2)));
			assertEquals(List.of("Awar"), idsOf(file.getAbilityList().get(3)));
			assertEquals(List.of("Aflk", "Afsh"), idsOf(file.getAbilityList().get(6)));
			assertEquals(List.of("AIcb"), idsOf(file.getAbilityList().get(11)));
			assertEquals(List.of("AIlp"), idsOf(file.getAbilityList().get(12)));
		final Set<String> allIds = new HashSet<>();
		for (final AbilityBuilderParser parser : file.getAbilityList()) {
			for (final String id : idsOf(parser)) {
				assertTrue(allIds.add(id), "no code may be declared twice");
			}
		}
		assertEquals(14, allIds.size());
		assertTrue(allIds.contains("AIcb"));
		assertTrue(allIds.contains("Afbk"));
		assertTrue(allIds.contains("Awar"));
		assertTrue(!allIds.contains("Assk"));
	}

	private static List<String> idsOf(final AbilityBuilderParser parser) {
		final List<String> ids = new ArrayList<>();
		for (final AbilityBuilderDupe dupe : parser.getIds()) {
			ids.add(dupe.getId());
		}
		return ids;
	}
}
