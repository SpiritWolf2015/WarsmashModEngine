package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.AbilityBuilderGsonBuilder;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.template.MeleeRangeTargetOverride;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.template.StatBuffFromDataField;
import com.google.gson.Gson;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** 职责：验证 ability builder 配置值对象的字段往返、枚举契约与内存 JSON 文件的回调分派。 */
public class AbilityBuilderParserContractTest {

	@TempDir
	Path tempDir;

	@Test
	public void enumValuesKeepOrdinalsAndHandleIds() {
		assertEquals(15, AbilityBuilderType.VALUES.length);
		assertEquals(0, AbilityBuilderType.NORMAL_AUTOTARGET.getHandleId());
		assertEquals(14, AbilityBuilderType.HIDDEN.getHandleId());
		assertEquals(AbilityBuilderType.PASSIVE, AbilityBuilderType.valueOf("PASSIVE"));
		assertEquals(4, AbilityBuilderTemplateType.values().length);
		assertEquals(AbilityBuilderTemplateType.AURA, AbilityBuilderTemplateType.values()[0]);
		assertEquals(AbilityBuilderTemplateType.PASSIVE_STATS, AbilityBuilderTemplateType.values()[3]);
	}

	@Test
	public void fileAndDupeRoundTripTheirFields() {
		final List<AbilityBuilderParser> parsers = new ArrayList<>();
		final AbilityBuilderParser parser = new AbilityBuilderParser();
		parser.setType(AbilityBuilderType.PASSIVE);
		parsers.add(parser);
		final AbilityBuilderFile file = new AbilityBuilderFile();
		assertNull(file.getAbilityList());
		file.setAbilityList(parsers);
		assertSame(parsers, file.getAbilityList());
		assertEquals(AbilityBuilderType.PASSIVE, file.getAbilityList().get(0).getType());

		final AbilityBuilderDupe dupe = new AbilityBuilderDupe();
		dupe.setId("A000");
		dupe.setCastId("A001");
		dupe.setUncastId("A002");
		dupe.setAutoCastOnId("A003");
		dupe.setAutoCastOffId("A004");
		assertEquals("A000", dupe.getId());
		assertEquals("A001", dupe.getCastId());
		assertEquals("A002", dupe.getUncastId());
		assertEquals("A003", dupe.getAutoCastOnId());
		assertEquals("A004", dupe.getAutoCastOffId());
		assertNull(dupe.getAutoCastType());
	}

	@Test
	public void configurationCopiesParserAndDupeFields() {
		final AbilityBuilderParser parser = new AbilityBuilderParser();
		parser.setType(AbilityBuilderType.NORMAL_UNITTARGET);
		final AbilityBuilderOverrideFields overrides = new AbilityBuilderOverrideFields();
		final AbilityBuilderSpecialConfigFields special = new AbilityBuilderSpecialConfigFields();
		final AbilityBuilderSpecialDisplayFields display = new AbilityBuilderSpecialDisplayFields();
		parser.setOverrideFields(overrides);
		parser.setSpecialFields(special);
		parser.setDisplayFields(display);
		final AbilityBuilderDupe dupe = new AbilityBuilderDupe();
		dupe.setId("AHbz");
		dupe.setCastId("ACbz");
		dupe.setUncastId("AUbz");
		dupe.setAutoCastOnId("ACon");
		dupe.setAutoCastOffId("ACof");

		final AbilityBuilderConfiguration config = new AbilityBuilderConfiguration(parser, dupe);
		assertEquals("AHbz", config.getId());
		assertEquals("ACbz", config.getCastId());
		assertEquals("AUbz", config.getUncastId());
		assertEquals("ACon", config.getAutoCastOnId());
		assertEquals("ACof", config.getAutoCastOffId());
		assertEquals(AbilityBuilderType.NORMAL_UNITTARGET, config.getType());
		assertSame(overrides, config.getOverrideFields());
		assertSame(special, config.getSpecialFields());
		assertSame(display, config.getDisplayFields());
		assertNull(config.getOnAddAbility());
		assertNull(config.getExtraTargetConditions());
		config.setId("A000");
		config.setType(AbilityBuilderType.PASSIVE);
		assertEquals("A000", config.getId());
		assertEquals(AbilityBuilderType.PASSIVE, config.getType());
	}

	@Test
	public void templateFieldsKeepMapAndLists() {
		final AbilityBuilderParserTemplateFields fields = new AbilityBuilderParserTemplateFields();
		fields.setTemplateType(AbilityBuilderTemplateType.AURA_STATS);
		final Map<Integer, List<War3ID>> perLevel = new HashMap<>();
		perLevel.put(1, new ArrayList<>());
		fields.setAbilityIdsToAddPerLevel(perLevel);
		final List<StatBuffFromDataField> buffs = new ArrayList<>();
		fields.setStatBuffsFromDataFields(buffs);
		final MeleeRangeTargetOverride override = new MeleeRangeTargetOverride();
		fields.setMeleeRangeTargetOverride(override);
		assertEquals(AbilityBuilderTemplateType.AURA_STATS, fields.getTemplateType());
		assertSame(perLevel, fields.getAbilityIdsToAddPerLevel());
		assertSame(buffs, fields.getStatBuffsFromDataFields());
		assertSame(override, fields.getMeleeRangeTargetOverride());
		assertNull(fields.getAddToAuraActions());
	}

	@Test
	public void parserUtilDispatchesOneCallbackPerJsonBehavior() throws Exception {
		final Path json = this.tempDir.resolve("abilities.json");
		Files.writeString(json, "{\"abilityList\":[{\"type\":\"PASSIVE\"},{\"type\":\"TOGGLE\"}]}");
		final AbilityBuilderParserCallbackRecorder recorder = new AbilityBuilderParserCallbackRecorder();
		final Gson gson = AbilityBuilderGsonBuilder.create();
		AbilityBuilderParserUtil.loadAbilityBuilderFile(gson, json.toFile(), recorder);
		assertEquals(2, recorder.getCallbackCount());
		assertEquals(AbilityBuilderType.PASSIVE, recorder.getBehaviors().get(0).getType());
		assertEquals(AbilityBuilderType.TOGGLE, recorder.getBehaviors().get(1).getType());
	}

	@Test
	public void parserUtilRecursesDirectoriesAndSkipsMalformedFiles() throws Exception {
		final Path directory = this.tempDir.resolve("nested");
		Files.createDirectory(directory);
		Files.writeString(directory.resolve("valid.json"), "{\"abilityList\":[{\"type\":\"HIDDEN\"}]}");
		Files.writeString(directory.resolve("broken.json"), "{not-json");
		final AbilityBuilderParserCallbackRecorder recorder = new AbilityBuilderParserCallbackRecorder();
		try {
			AbilityBuilderParserUtil.loadAbilityBuilderFile(AbilityBuilderGsonBuilder.create(), directory.toFile(),
					recorder);
			fail("FileNotFoundException expected for directory input");
		}
		catch (final java.io.FileNotFoundException error) {
			assertEquals(1, recorder.getCallbackCount());
			assertEquals(AbilityBuilderType.HIDDEN, recorder.getBehaviors().get(0).getType());
			assertTrue(error.getMessage().contains("nested"));
		}
		final File[] children = directory.toFile().listFiles();
		assertEquals(2, children.length);
	}
}
