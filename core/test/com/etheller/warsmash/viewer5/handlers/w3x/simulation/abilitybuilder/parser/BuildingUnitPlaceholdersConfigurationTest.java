package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.AbilityBuilderGsonBuilder;
import com.google.gson.Gson;

import org.junit.jupiter.api.Test;

/** 职责：验证建筑/单位通用能力占位文件在精度对齐后不再声明任何占位条目。 */
public class BuildingUnitPlaceholdersConfigurationTest {

	@Test
	public void buildingUnitPlaceholdersAreDrained() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "buildingUnitPlaceholders.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(!json.contains("PASSIVE"), "no no-action placeholder may remain");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(0, file.getAbilityList().size());
	}
}
