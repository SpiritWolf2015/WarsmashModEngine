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

/** 职责：验证第一批骨架清零配置的解析契约、id 集合与数据字段来源。 */
public class PrecisionAlignedSkeletonClearanceConfigurationTest {

	@Test
	public void skeletonClearanceReadsConfirmedDataFields() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "precisionAlignedSkeletonClearance.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(!json.contains("\"type\": \"PASSIVE\""), "no no-action placeholder may remain");
		assertTrue(!json.contains("createTimedBuff"), "cleared ids must not use timed-state skeletons");
		assertTrue(json.contains("PASSIVE_STATS"), "AIaa must use the passive stats template");
		assertTrue(json.contains("AURA_STATS"), "ANht must use the aura stats template");
		assertTrue(json.contains("statBuffsFromDataFields"), "stat buffs must come from data fields");
		assertTrue(json.contains("getAbilityDataAsInteger"), "unit count must come from a data field");
		assertTrue(json.contains("getAbilityDataAsID"), "unit type must come from a data field");
		assertTrue(json.contains("getAbilityUnitId"), "summoned unit type must come from the ability data");
		assertTrue(json.contains("getAbilityArea"), "area must come from the ability data");
		assertTrue(json.contains("getAbilityDataAsFloat"), "damage must come from a data field");
		assertTrue(json.contains("getAbilityDuration"), "duration must come from the ability duration");
		assertTrue(json.contains("createTimedTickingBuff"), "cloak of flames must tick on the simulation clock");
		assertTrue(json.contains("\"type\": \"f>=\""), "the Icfx mana requirement must use the existing f>= shape");
		assertTrue(json.contains("getUnitCurrentMana"), "the extra mana requirement must read current mana");
		assertTrue(json.contains("subtractMp"), "the Icfm mana per second must be applied");
		assertTrue(json.contains("\"dataField\": \"B\""), "the Icfm mana per second field must be named");
		assertTrue(json.contains("\"dataField\": \"C\""), "the Icfx extra mana field must be named");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(5, file.getAbilityList().size());
		final List<String> ids = new ArrayList<>();
		for (final AbilityBuilderParser parser : file.getAbilityList()) {
			ids.addAll(idsOf(parser));
		}
		assertEquals(7, ids.size());
		assertTrue(ids.contains("Asod"));
		assertTrue(ids.contains("Aspd"));
		assertTrue(ids.contains("Assp"));
		assertTrue(ids.contains("AIbl"));
		assertTrue(ids.contains("AIcf"));
		assertTrue(ids.contains("AIaa"));
		assertTrue(ids.contains("ANht"));
		final Set<String> skeletonIds = new HashSet<>();
		final List<String> sources = new ArrayList<>();
		sources.add("precisionAlignedBatch4.json");
		sources.add("precisionAlignedBatch5.json");
		for (final String name : sources) {
			final Path source = Path.of("assets", "abilityBehaviors", name);
			final AbilityBuilderFile other = gson.fromJson(Files.readString(source), AbilityBuilderFile.class);
			for (final AbilityBuilderParser parser : other.getAbilityList()) {
				skeletonIds.addAll(idsOf(parser));
			}
		}
		for (final String id : ids) {
			assertTrue(!skeletonIds.contains(id), "cleared id must leave the skeleton files: " + id);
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
