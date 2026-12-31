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

/** 职责：验证亡灵主动子族配置的解析契约、id 集合与 Replenish 阈值字段来源。 */
public class UndeadUnitActivesConfigurationTest {

	@Test
	public void undeadUnitActivesParseWithReplenishThresholds() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "undeadUnitActives.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("\"type\": \"f>=\""), "the Rpb3/Rpb4 thresholds must use the existing f>= shape");
		assertTrue(json.contains("getUnitCurrentHp"), "the minimum life requirement must read current hp");
		assertTrue(json.contains("getUnitCurrentMana"), "the minimum mana requirement must read current mana");
		assertTrue(json.contains("\"dataField\": \"C\""), "the Rpb3 minimum life field must be named");
		assertTrue(json.contains("\"dataField\": \"D\""), "the Rpb4 minimum mana field must be named");
		assertTrue(json.contains("\"type\": \"heal\""), "the Arpl life replenish must remain");
		assertTrue(json.contains("\"type\": \"addMp\""), "the Arpm mana replenish must remain");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(6, file.getAbilityList().size());
		assertEquals(List.of("Acan"), idsOf(file.getAbilityList().get(0)));
		assertEquals(List.of("Asac"), idsOf(file.getAbilityList().get(1)));
		assertEquals(List.of("Alam"), idsOf(file.getAbilityList().get(2)));
		assertEquals(List.of("Arpl"), idsOf(file.getAbilityList().get(3)));
		assertEquals(List.of("Arpm"), idsOf(file.getAbilityList().get(4)));
		assertEquals(List.of("Acrs"), idsOf(file.getAbilityList().get(5)));
	}

	private static List<String> idsOf(final AbilityBuilderParser parser) {
		final List<String> ids = new ArrayList<>();
		for (final AbilityBuilderDupe dupe : parser.getIds()) {
			ids.add(dupe.getId());
		}
		return ids;
	}
}
