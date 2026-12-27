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

/** 职责：验证精度对齐配置的解析契约、id 集合与数据字段来源，以及占位不重复注册。 */
public class PrecisionAlignedAbilitiesConfigurationTest {

	@Test
	public void precisionAlignedAbilitiesParseWithDataDrivenFields() throws Exception {
		final Path config = Path.of("assets", "abilityBehaviors", "precisionAlignedAbilities.json");
		assertTrue(Files.isRegularFile(config), "configuration file must exist");
		final String json = Files.readString(config);
		assertTrue(json.contains("getAbilityUnitId"), "unit types must come from the UnitID1 field");
		assertTrue(json.contains("getAbilityDataAsInteger"), "counts must come from confirmed Data fields");
		assertTrue(json.contains("getAbilityDuration"), "durations must come from the ability duration");assertTrue(json.contains("crippleAtkspd"), "cripple must apply the confirmed Cri2 attack speed penalty");assertTrue(json.contains("crippleDamage"), "cripple must apply the confirmed Cri3 damage penalty");
		assertEquals(3, json.split("\"type\": \"subtractMp\"", -1).length - 1, "mana loss uses subtractMp");
		assertEquals(2, json.split("\"type\": \"getFirstEffectId\"", -1).length - 1, "effect art reads EfctID1");
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderFile file = gson.fromJson(json, AbilityBuilderFile.class);
		assertNotNull(file.getAbilityList());
		assertEquals(14, file.getAbilityList().size());
		assertEquals(List.of("Apts"), idsOf(file.getAbilityList().get(0)));
		assertEquals(List.of("Aphx"), idsOf(file.getAbilityList().get(1)));
		assertEquals(List.of("Aexh"), idsOf(file.getAbilityList().get(2)));
		assertEquals(List.of("AIwb"), idsOf(file.getAbilityList().get(3)));
		assertEquals(List.of("ANsa"), idsOf(file.getAbilityList().get(4)));
		assertEquals(List.of("Absk"), idsOf(file.getAbilityList().get(5)));
		assertEquals(List.of("AIta", "Afla", "Andt"), idsOf(file.getAbilityList().get(6)));
		assertEquals(List.of("AIdi", "Adch", "Adis"), idsOf(file.getAbilityList().get(7)));
		assertEquals(List.of("Auco"), idsOf(file.getAbilityList().get(8)));
		assertEquals(List.of("Acri"), idsOf(file.getAbilityList().get(9)));
		assertEquals(List.of("ANmr"), idsOf(file.getAbilityList().get(10)));
		assertEquals(List.of("Aadm"), idsOf(file.getAbilityList().get(11)));
		assertEquals(List.of("Aesn"), idsOf(file.getAbilityList().get(12)));
		assertEquals(List.of("Acyc"), idsOf(file.getAbilityList().get(13)));
		assertEquals(AbilityBuilderType.NORMAL_POINTTARGET, file.getAbilityList().get(0).getType());
		assertEquals(AbilityBuilderType.NORMAL_NOTARGET, file.getAbilityList().get(1).getType());
		assertEquals(AbilityBuilderType.TEMPLATE, file.getAbilityList().get(4).getType());
		assertEquals(AbilityBuilderTemplateType.PASSIVE_STATS, file.getAbilityList().get(4).getTemplateType());
		assertEquals(2, file.getAbilityList().get(5).getStatBuffsFromDataFields().size());
		assertEquals(2, file.getAbilityList().get(11).getOnEndCasting().size());
		final Set<String> placeholderIds = new HashSet<>();
		final List<String> placeholderFiles = new ArrayList<>();
		placeholderFiles.add("dataDrivenPassives.json");
		placeholderFiles.add("itemAbilityActives.json");
		placeholderFiles.add("unitStateAbilities.json");
		placeholderFiles.add("remainingAreaAbilities.json");
		for (final String name : placeholderFiles) {
			final Path otherPath = Path.of("assets", "abilityBehaviors", name);
			final AbilityBuilderFile other = gson.fromJson(Files.readString(otherPath), AbilityBuilderFile.class);
			for (final AbilityBuilderParser parser : other.getAbilityList()) {
				if ((parser.getType() == AbilityBuilderType.PASSIVE) && (parser.getOnAddAbility() == null)
						&& (parser.getOnEndCasting() == null)) {
					placeholderIds.addAll(idsOf(parser));
				}
			}
		}
		final List<String> aligned = new ArrayList<>(List.of("Apts", "Aphx", "Aexh", "AIwb", "ANsa", "Absk"));
		aligned.addAll(List.of("AIta", "Afla", "Andt", "AIdi", "Adch", "Adis", "Auco"));
		aligned.addAll(List.of("Acri", "ANmr", "Aadm", "Aesn", "Acyc"));
		for (final String id : aligned) {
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
