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

/** 职责：验证光环子族配置的解析契约、id 集合与百分比标志来源。 */
public class AurasConfigurationTest {

	@Test
	public void aurasParseWithConfirmedPercentageFlag() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "auras.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("statBuffsFromDataFields"), "aura stats must come from data fields");
		assertTrue(json.contains("\"percentageOverride\": true"), "vampiric aura must read the confirmed Uav1 percentage");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		AbilityBuilderParser vampiric = null;
		for (final AbilityBuilderParser parser : file.getAbilityList()) {
			if (idsOf(parser).contains("AUav")) {
				vampiric = parser;
			}
		}
		assertNotNull(vampiric, "AUav must have its own aura entry");
		assertEquals(AbilityBuilderTemplateType.AURA_STATS, vampiric.getTemplateType());
		assertEquals(1, vampiric.getStatBuffsFromDataFields().size());
		assertEquals(Boolean.TRUE, vampiric.getStatBuffsFromDataFields().get(0).isPercentageOverride());
		assertEquals("A", vampiric.getStatBuffsFromDataFields().get(0).getDataField().name());
	}

	private static List<String> idsOf(final AbilityBuilderParser parser) {
		final List<String> ids = new ArrayList<>();
		for (final AbilityBuilderDupe dupe : parser.getIds()) {
			ids.add(dupe.getId());
		}
		return ids;
	}
}
