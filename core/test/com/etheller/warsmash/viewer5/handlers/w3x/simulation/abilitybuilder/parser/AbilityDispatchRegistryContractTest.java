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

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.buff.ABActionCreateTimedTickingBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.structural.ABActionIterateUnitsInRangeOfLocationMatchingCondition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.floatcallbacks.ABCallbackGetAbilityDataAsFloat;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.floatcallbacks.ABFloatCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.condition.ABCondition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.condition.ABConditionIsUnitValidTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABAction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.AbilityBuilderGsonBuilder;
import com.google.gson.Gson;

import org.junit.jupiter.api.Test;

/** 职责：验证逐 code 注册表、通用原语注册与统一分派入口的可复算契约。 */
public class AbilityDispatchRegistryContractTest {

	private static final Gson GSON = AbilityBuilderGsonBuilder.create();

	@Test
	public void registryParsesEveryAbilityBehaviorFile() throws Exception {
		final Path root = Path.of("assets", "abilityBehaviors");
		final List<Path> configs = new ArrayList<>();
		try (var directory = Files.newDirectoryStream(root)) {
			for (final Path config : directory) {
				configs.add(config);
			}
		}
		configs.sort(null);
		assertEquals(33, configs.size(), "the registry must cover every ability behavior file");
		int entries = 0;
		final Set<String> allIds = new HashSet<>();
		for (final Path config : configs) {
			final AbilityBuilderFile file = GSON.fromJson(Files.readString(config), AbilityBuilderFile.class);
			assertNotNull(file.getAbilityList(), "configuration file must parse");
			for (final AbilityBuilderParser parser : file.getAbilityList()) {
				entries++;
				for (final AbilityBuilderDupe dupe : parser.getIds()) {
					assertTrue(allIds.add(dupe.getId()), "no code may be declared twice");
				}
			}
		}
		assertEquals(174, entries, "the semantic registry entry count must be reproducible");
		assertEquals(302, allIds.size(), "the configured id count must be reproducible");
	}

	@Test
	public void commonPrimitivesAreRegistered() {
		final ABAction ticking = GSON.fromJson("{\"type\":\"createTimedTickingBuff\","
				+ "\"buffId\":{\"type\":\"getFirstBuffId\"},\"duration\":{\"type\":\"getAbilityDuration\"}}",
				ABAction.class);
		assertEquals(ABActionCreateTimedTickingBuff.class, ticking.getClass());
		final ABAction iterate = GSON.fromJson("{\"type\":\"iterateUnitsInRangeOfLocationMatchingCondition\","
				+ "\"location\":{\"type\":\"getTargetedLocation\"},\"range\":{\"type\":\"getAbilityArea\"},"
				+ "\"condition\":{\"type\":\"isUnitValidTarget\",\"target\":{\"type\":\"getMatchingUnit\"}},"
				+ "\"iterationActions\":[]}", ABAction.class);
		assertEquals(ABActionIterateUnitsInRangeOfLocationMatchingCondition.class, iterate.getClass());
		final ABFloatCallback data = GSON.fromJson("{\"type\":\"getAbilityDataAsFloat\",\"dataField\":\"A\"}",
				ABFloatCallback.class);
		assertEquals(ABCallbackGetAbilityDataAsFloat.class, data.getClass());
		final ABCondition condition = GSON.fromJson("{\"type\":\"isUnitValidTarget\","
				+ "\"target\":{\"type\":\"getMatchingUnit\"}}", ABCondition.class);
		assertEquals(ABConditionIsUnitValidTarget.class, condition.getClass());
	}

	@Test
	public void dispatchEntryUsesBaseCode() throws Exception {
		final Path source = Path.of("src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/data/CAbilityData.java");
		assertTrue(Files.isRegularFile(source), "dispatch source must exist");
		final String text = Files.readString(source);
		assertTrue(text.contains("readSLKTag(\"code\")"), "dispatch key must be the base code");
		assertTrue(text.contains("codeToAbilityTypeDefinition.get(code)"), "definitions must be looked up by code");
	}
}
