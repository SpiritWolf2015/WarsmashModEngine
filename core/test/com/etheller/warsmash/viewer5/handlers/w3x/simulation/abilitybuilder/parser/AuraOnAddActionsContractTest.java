package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitTypeRequirement;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.template.CAbilityAbilityBuilderAuraTemplate;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABAction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABLocalStoreKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.AbilityBuilderGsonBuilder;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.template.StatBuffFromDataField;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.types.impl.CAbilityTypeAbilityBuilderLevelData;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.types.impl.CAbilityTypeAbilityTemplateBuilder;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.google.gson.Gson;

import org.junit.jupiter.api.Test;

/** 职责：验证 AURA 模板 onAddActions 形状的构造传递与一次性执行契约。 */
public class AuraOnAddActionsContractTest {

	private static final String AURA_PARSER_JSON = "{\"templateFields\":{\"templateType\":\"AURA\"}}";

	@Test
	public void onAddActionsRunOnceWithTemplateLocalStore() {
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderParser parser = gson.fromJson(AURA_PARSER_JSON, AbilityBuilderParser.class);
		final List<ABAction> actions = new ArrayList<>();
		final RecordingABAction action = new RecordingABAction();
		actions.add(action);
		parser.setOnAddActions(actions);
		assertSame(actions, parser.getOnAddActions());

		final CAbilityTypeAbilityTemplateBuilder builder = new CAbilityTypeAbilityTemplateBuilder(
				War3ID.fromString("Aapl"), War3ID.fromString("Aapl"), null,
				new ArrayList<CAbilityTypeAbilityBuilderLevelData>(), parser);
		final CAbilityAbilityBuilderAuraTemplate template =
				(CAbilityAbilityBuilderAuraTemplate) builder.createAbility(1);
		template.onAdd(null, null);
		assertEquals(1, action.getRunCount());
		assertTrue(action.getLastLocalStore().containsKey(ABLocalStoreKeys.AURAGROUP));
	}

	@Test
	public void otherTemplateTypesKeepTheirConstructors() {
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final List<CAbilityTypeAbilityBuilderLevelData> levelData = new ArrayList<>();
		levelData.add(new CAbilityTypeAbilityBuilderLevelData(EnumSet.noneOf(CTargetType.class), 0, 0, 0, 0, 0, 0,
				new ArrayList<War3ID>(), new ArrayList<War3ID>(), 0, new ArrayList<String>(), War3ID.NONE,
				new ArrayList<CUnitTypeRequirement>()));
		final String[] names = { "PASSIVE_STATS", "AURA_STATS", "AURA_SIMPLE" };
		for (final String name : names) {
			final AbilityBuilderParser parser = gson.fromJson("{\"templateFields\":{\"templateType\":\""
					+ name + "\"}}", AbilityBuilderParser.class);
			parser.setStatBuffsFromDataFields(new ArrayList<StatBuffFromDataField>());
			final CAbilityTypeAbilityTemplateBuilder builder = new CAbilityTypeAbilityTemplateBuilder(
					War3ID.fromString("Aapl"), War3ID.fromString("Aapl"), null, levelData, parser);
			assertNotNull(builder.createAbility(3));
		}
	}

	@Test
	public void absentOnAddActionsKeepsOnAddBehaviour() {
		final Gson gson = AbilityBuilderGsonBuilder.create();
		final AbilityBuilderParser parser = gson.fromJson(AURA_PARSER_JSON, AbilityBuilderParser.class);
		assertNull(parser.getOnAddActions());
		final CAbilityTypeAbilityTemplateBuilder builder = new CAbilityTypeAbilityTemplateBuilder(
				War3ID.fromString("Aapl"), War3ID.fromString("Aapl"), null,
				new ArrayList<CAbilityTypeAbilityBuilderLevelData>(), parser);
		final CAbilityAbilityBuilderAuraTemplate template =
				(CAbilityAbilityBuilderAuraTemplate) builder.createAbility(2);
		template.onAdd(null, null);
		assertNull(parser.getOnAddActions());
	}
}
