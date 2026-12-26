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

/** 职责：验证变形子族配置的解析契约、id 集合与数据字段来源。 */
public class MorphAbilitiesConfigurationTest {

	@Test
	public void morphAbilitiesParseWithDataDrivenFormAndDuration() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "morphAbilities.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("getAbilityUnitId"), "alternate form must come from the UnitID1 field");
		assertTrue(json.contains("getAbilityDataAsID"), "base and polymorph form must come from confirmed Data fields");
		assertTrue(json.contains("getAbilityDuration"), "duration must come from the ability duration");
		assertTrue(json.contains("transformUnitInstant"), "morph must use the existing transform action");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(3, file.getAbilityList().size());
		assertEquals(List.of("ANcr", "ANrg"), idsOf(file.getAbilityList().get(0)));
		assertEquals(List.of("Aply"), idsOf(file.getAbilityList().get(1)));
		assertEquals(List.of("AOhx"), idsOf(file.getAbilityList().get(2)));
		assertEquals(AbilityBuilderType.NORMAL_NOTARGET, file.getAbilityList().get(0).getType());
		assertEquals(AbilityBuilderType.NORMAL_UNITTARGET, file.getAbilityList().get(1).getType());
		assertEquals(AbilityBuilderType.NORMAL_UNITTARGET, file.getAbilityList().get(2).getType());
		assertNotNull(file.getAbilityList().get(0).getDisplayFields());
		assertEquals(2, file.getAbilityList().get(0).getOnBeginCasting().size());
		assertEquals(1, file.getAbilityList().get(1).getOnEndCasting().size());
		assertEquals(2, file.getAbilityList().get(2).getOnEndCasting().size());
	}

	private static List<String> idsOf(final AbilityBuilderParser parser) {
		final List<String> ids = new ArrayList<>();
		for (final AbilityBuilderDupe dupe : parser.getIds()) {
			ids.add(dupe.getId());
		}
		return ids;
	}
}
