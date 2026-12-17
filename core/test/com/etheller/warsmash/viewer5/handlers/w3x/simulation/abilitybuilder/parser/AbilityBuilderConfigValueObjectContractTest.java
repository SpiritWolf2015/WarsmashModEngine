package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABAction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABCondition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.template.MeleeRangeTargetOverride;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.template.StatBuffFromDataField;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorCategory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CommandStringErrorKeysEnum;

import org.junit.jupiter.api.Test;

/** 职责：用固定字段组合验证 ability builder 配置值对象的 getter/setter、构造复制与列表字段契约。 */
public class AbilityBuilderConfigValueObjectContractTest {


	@Test
	public void specialConfigFieldsRoundTripEveryGetter() {
		final AbilityBuilderSpecialConfigFields fields = new AbilityBuilderSpecialConfigFields();
		assertNull(fields.getBufferManaRequired());
		assertNull(fields.getManaDrainedPerSecond());
		assertNull(fields.getPointTargeted());
		assertNull(fields.getTargetedSpell());
		assertNull(fields.getAutoAquireTarget());
		assertNull(fields.getPairAbilityId());
		assertNull(fields.getPairUnitId());
		assertNull(fields.getPairUnitTypeError());
		assertNull(fields.getCantTargetError());
		assertNull(fields.getCantPairError());
		assertNull(fields.getCantPairOffError());
		assertNull(fields.getPairSearchRadius());
		assertNull(fields.getAutoTargetPartner());
		assertNull(fields.getMaxPartners());
		assertNull(fields.getPairingOrderId());
		assertNull(fields.getPairingOffOrderId());
		assertNull(fields.getOrderPairedUnit());
		assertNull(fields.getOrderPairedUnitOrderId());
		assertNull(fields.getOrderPairedUnitOffOrderId());
		assertNull(fields.getBehaviorCategory());
		final List<ABCondition> conditions = new ArrayList<>();
		final List<ABAction> actions = new ArrayList<>();
		fields.setPointTargeted(conditions);
		fields.setTargetedSpell(conditions);
		fields.setAutoAquireTarget(actions);
		fields.setPairUnitTypeError(CommandStringErrorKeysEnum.NOT_ENOUGH_MANA);
		fields.setCantTargetError(CommandStringErrorKeysEnum.NOT_ENOUGH_MANA);
		fields.setCantPairError(CommandStringErrorKeysEnum.NOT_ENOUGH_MANA);
		fields.setCantPairOffError(CommandStringErrorKeysEnum.NOT_ENOUGH_MANA);
		fields.setBehaviorCategory(CBehaviorCategory.MOVEMENT);
		assertSame(conditions, fields.getPointTargeted());
		assertSame(actions, fields.getAutoAquireTarget());
		assertEquals(CommandStringErrorKeysEnum.NOT_ENOUGH_MANA, fields.getPairUnitTypeError());
		assertEquals(CBehaviorCategory.MOVEMENT, fields.getBehaviorCategory());
	}

	@Test
	public void specialDisplayAndOverrideFieldsRoundTripEveryGetter() {
		final AbilityBuilderSpecialDisplayFields display = new AbilityBuilderSpecialDisplayFields();
		assertNull(display.getShowOnAndOffIcons());
		assertNull(display.getFoodCost());
		assertNull(display.getGoldCost());
		assertNull(display.getLumberCost());
		assertNull(display.getHideAreaCursor());
		assertNull(display.getInstantCast());
		assertNull(display.getCastlessNoTarget());
		assertNull(display.getToggleable());
		assertNull(display.getCastToggleOff());
		assertNull(display.getSeparateOnAndOff());
		assertNull(display.getAlternateUnitId());
		display.setFoodCost(null);
		display.setGoldCost(null);
		display.setLumberCost(null);
		display.setHideAreaCursor(null);
		display.setInstantCast(null);
		display.setCastlessNoTarget(null);
		display.setToggleable(null);
		display.setCastToggleOff(null);
		display.setSeparateOnAndOff(null);
		display.setAlternateUnitId(null);
		assertNull(display.getFoodCost());
		assertNull(display.getAlternateUnitId());

		final AbilityBuilderOverrideFields overrides = new AbilityBuilderOverrideFields();
		assertNull(overrides.getAreaOverride());
		assertNull(overrides.getRangeOverride());
		assertNull(overrides.getCooldownOverride());
		assertNull(overrides.getManaCostOverride());
		assertNull(overrides.getAutocastTypeOverride());
		assertNull(overrides.getOnTooltipOverride());
		assertNull(overrides.getOffTooltipOverride());
		assertNull(overrides.getPhysicalSpell());
		assertNull(overrides.getUniversalSpell());
		overrides.setAreaOverride(null);
		overrides.setRangeOverride(null);
		overrides.setCooldownOverride(null);
		overrides.setManaCostOverride(null);
		overrides.setAutocastTypeOverride(null);
		overrides.setOnTooltipOverride(null);
		overrides.setOffTooltipOverride(null);
		overrides.setPhysicalSpell(null);
		overrides.setUniversalSpell(null);
		assertNull(overrides.getAreaOverride());
		assertNull(overrides.getUniversalSpell());
	}

	@Test
	public void parserTemplateFieldsRoundTripMapsAndLists() {
		final AbilityBuilderParserTemplateFields fields = new AbilityBuilderParserTemplateFields();
		assertNull(fields.getTemplateType());
		assertNull(fields.getAddToAuraActions());
		assertNull(fields.getUpdateAuraLevelActions());
		assertNull(fields.getRemoveFromAuraActions());
		assertNull(fields.getAbilityIdsToAddPerLevel());
		assertNull(fields.getLevellingAbilityIdsToAdd());
		assertNull(fields.getStatBuffsFromDataFields());
		assertNull(fields.getMeleeRangeTargetOverride());
		final List<ABAction> auraActions = new ArrayList<>();
		final Map<Integer, List<War3ID>> perLevel = new HashMap<>();
		final List<War3ID> ids = new ArrayList<>();
		final List<StatBuffFromDataField> buffs = new ArrayList<>();
		final MeleeRangeTargetOverride override = new MeleeRangeTargetOverride();
		fields.setTemplateType(AbilityBuilderTemplateType.AURA);
		fields.setAddToAuraActions(auraActions);
		fields.setUpdateAuraLevelActions(auraActions);
		fields.setRemoveFromAuraActions(auraActions);
		fields.setAbilityIdsToAddPerLevel(perLevel);
		fields.setLevellingAbilityIdsToAdd(ids);
		fields.setStatBuffsFromDataFields(buffs);
		fields.setMeleeRangeTargetOverride(override);
		assertEquals(AbilityBuilderTemplateType.AURA, fields.getTemplateType());
		assertSame(auraActions, fields.getAddToAuraActions());
		assertSame(perLevel, fields.getAbilityIdsToAddPerLevel());
		assertSame(ids, fields.getLevellingAbilityIdsToAdd());
		assertSame(buffs, fields.getStatBuffsFromDataFields());
		assertSame(override, fields.getMeleeRangeTargetOverride());
	}

	@Test
	public void parserAndConfigurationCopyEveryListField() {
		final AbilityBuilderParser parser = new AbilityBuilderParser();
		final List<ABCondition> conditions = new ArrayList<>();
		final List<ABAction> actions = new ArrayList<>();
		parser.setIds(new ArrayList<>());
		parser.setType(AbilityBuilderType.NORMAL_UNITTARGET);
		parser.setDisplayFields(new AbilityBuilderSpecialDisplayFields());
		parser.setSpecialFields(new AbilityBuilderSpecialConfigFields());
		parser.setOverrideFields(new AbilityBuilderOverrideFields());
		parser.setExtraTargetConditions(conditions);
		parser.setExtraAutoTargetConditions(conditions);
		parser.setExtraAutoNoTargetConditions(conditions);
		parser.setExtraCastConditions(conditions);
		parser.setOnAddAbility(actions);
		parser.setOnAddDisabledAbility(actions);
		parser.setOnRemoveAbility(actions);
		parser.setOnRemoveDisabledAbility(actions);
		parser.setOnDeathPreCast(actions);
		parser.setOnCancelPreCast(actions);
		parser.setOnOrderIssued(actions);
		parser.setOnActivate(actions);
		parser.setOnDeactivate(actions);
		parser.setOnLevelChange(actions);
		parser.setOnBeginCasting(actions);
		parser.setOnEndCasting(actions);
		parser.setOnChannelTick(actions);
		parser.setOnEndChannel(actions);
		assertSame(conditions, parser.getExtraTargetConditions());
		assertSame(actions, parser.getOnEndChannel());

		final AbilityBuilderDupe dupe = new AbilityBuilderDupe();
		dupe.setId("AHbz");
		dupe.setCastId("AHbz");
		dupe.setUncastId("AHbz");
		dupe.setAutoCastOnId("AHbz");
		dupe.setAutoCastOffId("AHbz");
		final AbilityBuilderConfiguration configuration = new AbilityBuilderConfiguration(parser, dupe);
		assertEquals("AHbz", configuration.getId());
		assertEquals("AHbz", configuration.getCastId());
		assertEquals("AHbz", configuration.getUncastId());
		assertEquals("AHbz", configuration.getAutoCastOnId());
		assertEquals("AHbz", configuration.getAutoCastOffId());
		assertEquals(AbilityBuilderType.NORMAL_UNITTARGET, configuration.getType());
		assertSame(conditions, configuration.getExtraTargetConditions());
		assertSame(actions, configuration.getOnEndChannel());
		assertNotNull(configuration.createDefinition());
	}
}
