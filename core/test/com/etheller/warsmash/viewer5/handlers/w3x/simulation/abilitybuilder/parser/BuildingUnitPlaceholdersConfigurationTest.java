package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.AbilityBuilderGsonBuilder;
import com.google.gson.Gson;

import org.junit.jupiter.api.Test;

/** 职责：验证建筑/单位通用能力占位注册的解析契约、id 集合与无动作边界。 */
public class BuildingUnitPlaceholdersConfigurationTest {

	@Test
	public void buildingUnitPlaceholdersParseWithoutClaimingBehavior() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "buildingUnitPlaceholders.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(!json.contains("onAddAbility"), "placeholder must not declare passive behavior");
		assertTrue(!json.contains("onEndCasting"), "placeholder must not declare cast behavior");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(1, file.getAbilityList().size());
		final AbilityBuilderParser parser = file.getAbilityList().get(0);
		assertEquals(AbilityBuilderType.PASSIVE, parser.getType());
		assertEquals(29, parser.getIds().size());
		assertEquals(List.of("ACsp", "AEbu", "AGbu", "AHbu", "AHer", "ANbu", "AObu", "AUbu"),
				idsOf(parser).subList(0, 8));
		assertNull(parser.getOnAddAbility(), "placeholder must not claim passive behavior");
		assertNull(parser.getOnEndCasting(), "placeholder must not claim cast behavior");
		assertNull(parser.getOnBeginCasting(), "placeholder must not claim channel behavior");
	}

	private static List<String> idsOf(final AbilityBuilderParser parser) {
		final List<String> ids = new ArrayList<>();
		for (final AbilityBuilderDupe dupe : parser.getIds()) {
			ids.add(dupe.getId());
		}
		return ids;
	}
}
