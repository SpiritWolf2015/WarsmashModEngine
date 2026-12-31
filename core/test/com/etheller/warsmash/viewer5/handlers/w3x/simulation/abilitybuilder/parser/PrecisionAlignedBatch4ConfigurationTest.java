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

/** 职责：验证第四批精度对齐骨架配置的解析契约、id 集合、时长字段与减伤几率形状来源。 */
public class PrecisionAlignedBatch4ConfigurationTest {

	@Test
	public void batch4UsesDurationDrivenTimedBuffs() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "precisionAlignedBatch4.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("getAbilityDuration"), "duration must come from the ability duration");
		assertTrue(!json.contains("PASSIVE"), "no no-action placeholder may remain");
		assertTrue(json.contains("\"type\": \"f<\""), "the Ssk1 chance must use the existing f< shape");
		assertTrue(json.contains("randomBoundedFloat"), "the Ssk1 chance must use the seeded random callback");
		assertTrue(json.contains("\"dataField\": \"A\""), "the Ssk1 chance field must be named");
		assertTrue(json.contains("createDamageTakenModificationListener"), "chance must gate a listener");
		assertTrue(json.contains("reduceDamageTaken"), "the hit must reduce damage by an amount");
		assertTrue(json.contains("\"dataField\": \"B\""), "the Ssk2 minimum field must be named");
		assertTrue(json.contains("\"dataField\": \"C\""), "the Ssk3 ignored damage field must be named");
		assertTrue(json.contains("isTriggeringDamageRanged"), "ranged state must use existing callback");
		assertTrue(json.contains("getAbilityDataAsBoolean"), "inclusion flags must read ability data");
		assertTrue(json.contains("\"dataField\": \"D\""), "the Ssk4 ranged field must be named");
		assertTrue(json.contains("\"dataField\": \"E\""), "the Ssk5 melee field must be named");
		assertTrue(json.contains("\"type\": \"or\""), "the two inclusion branches must be combined");
		assertTrue(json.contains("removeDamageTakenModificationListener"), "listener must be removed");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(3, file.getAbilityList().size());
		assertEquals(List.of("Aalr", "Afrz", "Asal", "Ashs", "Aspa", "Aspi", "Atlp", "Atsp"),
				idsOf(file.getAbilityList().get(1)));
		assertEquals(List.of("Assk"), idsOf(file.getAbilityList().get(2)));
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
