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

/** 职责：验证守卫/召唤子族配置的解析契约、id 集合与数据字段来源。 */
public class SummonedWardsConfigurationTest {

	@Test
	public void summonedWardsParseWithDataDrivenUnitAndDuration() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "summonedWards.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("getAbilityUnitId"), "unit id must come from the UnitID1 field");
		assertTrue(json.contains("getAbilityDuration"), "timed life must come from the ability duration");
		assertTrue(json.contains("getAbilityDataAsInteger"), "summon count must come from the confirmed data field");
		assertTrue(json.contains("createTimedLifeBuff"), "summons must carry timed life");
		assertTrue(!json.contains("rawFloat"), "no hardcoded duration or unit id literal");
		assertTrue(json.contains("createTimedBuff"), "Sta1 must use the existing timed buff shape");
		assertTrue(json.contains("addStunBuff"), "Sta4 must use the existing stun buff shape");
		assertTrue(json.contains("getStoredLocationByKey"), "trap location must be stored and read back");
		assertTrue(json.contains("trapLoc"), "trap location key must be named");
		assertTrue(json.contains("iterateUnitsInRangeOfLocationMatchingCondition"), "Sta3 must use range iteration");
		assertTrue(json.contains("\"dataField\": \"A\""), "Sta1 activation delay field must be named");
		assertTrue(json.contains("\"dataField\": \"C\""), "Sta3 blast area field must be named");
		assertTrue(json.contains("\"dataField\": \"D\""), "Sta4 stun duration field must be named");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
			assertEquals(3, file.getAbilityList().size());
			assertEquals(List.of("Aeye", "Ahwd", "ANto"), idsOf(file.getAbilityList().get(0)));
			assertEquals(List.of("Asta"), idsOf(file.getAbilityList().get(1)));
			assertEquals(List.of("AIsh"), idsOf(file.getAbilityList().get(2)));
		for (final AbilityBuilderParser parser : file.getAbilityList()) {
			assertEquals(AbilityBuilderType.NORMAL_POINTTARGET, parser.getType());
			assertNotNull(parser.getOnEndCasting());
			assertTrue(!parser.getOnEndCasting().isEmpty());
		}
			assertEquals(3, file.getAbilityList().get(0).getOnEndCasting().size());
			assertEquals(3, file.getAbilityList().get(1).getOnEndCasting().size());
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
