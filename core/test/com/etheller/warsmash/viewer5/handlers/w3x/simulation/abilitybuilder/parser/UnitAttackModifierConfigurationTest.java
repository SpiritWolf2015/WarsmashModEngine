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

/** 职责：验证单位攻击附带按语义表逐子族接线的配置解析契约、id 集合与数据字段来源。 */
public class UnitAttackModifierConfigurationTest {

	@Test
	public void unitAttackModifiersParseWithDataDrivenFields() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "unitAttackModifiers.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("getAbilityDataAsFloat"), "damage must come from the ability data field");
		assertTrue(json.contains("\"dataField\": \"A\""), "the confirmed DataA field must be named");
		assertTrue(json.contains("getAbilityDuration"), "buff duration must come from the ability data");
		assertTrue(json.contains("periodicExecute"), "poison must tick on the simulation clock");
		assertTrue(json.contains("\"type\": \"f<\""), "the Iob2 hit chance must use the existing f< shape");
		assertTrue(json.contains("randomBoundedFloat"), "the Iob2 hit chance must use the seeded random callback");
		assertTrue(json.contains("\"dataField\": \"B\""), "the Iob2 hit chance field must be named");
		assertTrue(json.contains("isUnitHero"), "the Iob3 hero chance must use the new classification shape");
		assertTrue(json.contains("isUnitSummoned"), "the Iob4 summoned chance must use the new shape");
		assertTrue(json.contains("getStoredFloatByKey"), "the three chances must share one seeded roll");
		assertTrue(json.contains("\"dataField\": \"C\""), "the Iob3 hero chance field must be named");
		assertTrue(json.contains("\"dataField\": \"D\""), "the Iob4 summoned chance field must be named");
		assertTrue(json.contains("createNonStackingStatBuff"), "slow factors must use existing stat buffs");
		assertTrue(json.contains("removeNonStackingStatBuff"), "stat buffs must be removed in pairs");
		assertTrue(json.contains("getStoredNonStackingStatBuffByKey"), "removal must read stored buffs");
		assertTrue(json.contains("negativeFloat"), "slow factors must be negative float callbacks");
		assertTrue(json.contains("getStackingKeyFromAbilityData"), "stacking type must use the new key shape");
		assertTrue(json.contains("\"dataField\": \"D\""), "Poi4/Spo4 stacking field must be named");
		assertTrue(json.contains("\"flag\": \"MOVEMENT\""), "movement stacking flag must be named");
		assertTrue(json.contains("\"flag\": \"ATTACKRATE\""), "attack rate stacking flag must be named");
		assertTrue(json.contains("poisonMovement"), "non-stacking movement key must be named");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(6, file.getAbilityList().size());
		assertEquals(List.of("Apoi", "Apo2", "Aven"), idsOf(file.getAbilityList().get(0)));
		assertEquals(List.of("Aspo"), idsOf(file.getAbilityList().get(1)));
		assertEquals(List.of("AIpb", "Afak"), idsOf(file.getAbilityList().get(2)));
		assertEquals(List.of("AIsb"), idsOf(file.getAbilityList().get(3)));
		assertEquals(List.of("ANia", "ANic"), idsOf(file.getAbilityList().get(4)));
		assertEquals(List.of("Afra", "Afrb"), idsOf(file.getAbilityList().get(5)));
		for (final AbilityBuilderParser parser : file.getAbilityList()) {
			assertEquals(AbilityBuilderType.PASSIVE, parser.getType());
			assertNotNull(parser.getOnAddAbility());
			assertTrue(!parser.getOnAddAbility().isEmpty());
		}
		assertEquals(3, file.getAbilityList().get(0).getOnAddAbility().size());
		assertNotNull(file.getAbilityList().get(0).getOnRemoveAbility());
		assertEquals(3, file.getAbilityList().get(1).getOnAddAbility().size());
		assertNotNull(file.getAbilityList().get(1).getOnRemoveAbility());
		assertNotNull(file.getAbilityList().get(5).getOnRemoveAbility());
	}

	private static List<String> idsOf(final AbilityBuilderParser parser) {
		final List<String> ids = new ArrayList<>();
		for (final AbilityBuilderDupe dupe : parser.getIds()) {
			ids.add(dupe.getId());
		}
		return ids;
	}
}
