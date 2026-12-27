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

/** 职责：验证第四批精度对齐骨架配置的解析契约、id 集合与时长字段来源。 */
public class PrecisionAlignedBatch4ConfigurationTest {

	@Test
	public void batch4UsesDurationDrivenTimedBuffs() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "precisionAlignedBatch4.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("getAbilityDuration"), "duration must come from the ability duration");
		assertTrue(!json.contains("PASSIVE"), "no no-action placeholder may remain");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(2, file.getAbilityList().size());
		final List<String> ids = new ArrayList<>();
		for (final AbilityBuilderParser parser : file.getAbilityList()) {
			assertNotNull(parser.getOnEndCasting());
			assertEquals(2, parser.getOnEndCasting().size());
			ids.addAll(idsOf(parser));
		}
		assertEquals(51, ids.size());
		assertTrue(!ids.contains("Asod"), "Asod must leave the skeleton file");
		assertTrue(!ids.contains("AIaa"), "AIaa must leave the skeleton file");
		assertTrue(ids.contains("AEbu"));
		assertTrue(ids.contains("Awan"));
		final Set<String> placeholderIds = new HashSet<>();
		final List<String> sources = new ArrayList<>();
		sources.add("buildingUnitPlaceholders.json");
		sources.add("dataDrivenPassives.json");
		for (final String name : sources) {
			final Path source = Path.of("assets", "abilityBehaviors", name);
			final AbilityBuilderFile other = gson.fromJson(Files.readString(source), AbilityBuilderFile.class);
			for (final AbilityBuilderParser parser : other.getAbilityList()) {
				if ((parser.getType() == AbilityBuilderType.PASSIVE) && (parser.getOnEndCasting() == null)) {
					placeholderIds.addAll(idsOf(parser));
				}
			}
		}
		for (final String id : ids) {
			assertTrue(!placeholderIds.contains(id), "aligned id must be removed from placeholders: " + id);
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
