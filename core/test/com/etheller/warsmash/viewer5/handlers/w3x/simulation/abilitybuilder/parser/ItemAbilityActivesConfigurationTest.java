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

/** 职责：验证物品子族配置的解析契约、id 集合、模板类型与数据字段来源。 */
public class ItemAbilityActivesConfigurationTest {

	@Test
	public void itemAbilityActivesParseWithDataDrivenFields() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "itemAbilityActives.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("getAbilityDataAsFloat"), "restore amounts must come from confirmed Data fields");
		assertTrue(json.contains("getAbilityDataAsInteger"), "summon count must come from the confirmed data field");
		assertTrue(json.contains("getAbilityUnitId"), "item summon unit must come from the UnitID1 field");
		assertTrue(json.contains("getAbilityArea"), "area heals must use the confirmed Area field");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(11, file.getAbilityList().size());
		assertEquals(List.of("AIhe"), idsOf(file.getAbilityList().get(0)));
		assertEquals(List.of("AIre"), idsOf(file.getAbilityList().get(1)));
		assertEquals(List.of("AIha"), idsOf(file.getAbilityList().get(2)));
		assertEquals(List.of("AImr"), idsOf(file.getAbilityList().get(3)));
		assertEquals(List.of("AIra"), idsOf(file.getAbilityList().get(4)));
		assertEquals(List.of("AIlu"), idsOf(file.getAbilityList().get(5)));
		assertEquals(List.of("AIsa", "AIsp"), idsOf(file.getAbilityList().get(6)));
		assertEquals(List.of("AIda"), idsOf(file.getAbilityList().get(7)));
		assertEquals(List.of("AIpv"), idsOf(file.getAbilityList().get(8)));
		assertEquals(List.of("AIpm"), idsOf(file.getAbilityList().get(9)));
		assertEquals(List.of("AImo"), idsOf(file.getAbilityList().get(10)));
		assertEquals(AbilityBuilderType.NORMAL_NOTARGET, file.getAbilityList().get(0).getType());
		assertEquals(AbilityBuilderType.NORMAL_POINTTARGET, file.getAbilityList().get(2).getType());
		assertEquals(AbilityBuilderType.TEMPLATE, file.getAbilityList().get(6).getType());
		assertEquals(AbilityBuilderTemplateType.PASSIVE_STATS, file.getAbilityList().get(6).getTemplateType());
		assertEquals(1, file.getAbilityList().get(6).getStatBuffsFromDataFields().size());
		assertEquals(2, file.getAbilityList().get(8).getStatBuffsFromDataFields().size());
		assertEquals(2, file.getAbilityList().get(10).getOnEndCasting().size());
		assertEquals(3, file.getAbilityList().get(7).getStatBuffsFromDataFields().size());
		assertTrue(json.contains("\"type\": \"MAXHP\""), "item defense must read the confirmed Ihp2 field");
		assertTrue(json.contains("\"type\": \"MAXMP\""), "item defense must read the confirmed Imp2 field");
		assertTrue(json.contains("\"percentageBooleanField\": \"C\""), "vampirism must read the confirmed ipv3 flag");
	}

	private static List<String> idsOf(final AbilityBuilderParser parser) {
		final List<String> ids = new ArrayList<>();
		for (final AbilityBuilderDupe dupe : parser.getIds()) {
			ids.add(dupe.getId());
		}
		return ids;
	}
}
