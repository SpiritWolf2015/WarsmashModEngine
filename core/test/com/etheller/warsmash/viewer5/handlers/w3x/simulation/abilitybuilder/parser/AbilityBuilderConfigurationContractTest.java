package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.autocast.AutocastType;

import org.junit.jupiter.api.Test;

/** 职责：验证 abilitybuilder 配置值对象的标识字段、类型字段、条件列表与动作列表往返。 */
public class AbilityBuilderConfigurationContractTest {

	@Test
	public void identifierFieldsRoundTrip() {
		final AbilityBuilderConfiguration config = new AbilityBuilderConfiguration(
				new AbilityBuilderParser(), new AbilityBuilderDupe());
		assertNull(config.getId());
		assertNull(config.getCastId());
		assertNull(config.getUncastId());
		assertNull(config.getAutoCastOnId());
		assertNull(config.getAutoCastOffId());
		config.setId("A000");
		config.setCastId("ANcl");
		config.setUncastId("ANca");
		config.setAutoCastOnId("ANon");
		config.setAutoCastOffId("ANof");
		assertEquals("A000", config.getId());
		assertEquals("ANcl", config.getCastId());
		assertEquals("ANca", config.getUncastId());
		assertEquals("ANon", config.getAutoCastOnId());
		assertEquals("ANof", config.getAutoCastOffId());
	}

	@Test
	public void typeAndSpecialFieldsRoundTrip() {
		final AbilityBuilderConfiguration config = new AbilityBuilderConfiguration(
				new AbilityBuilderParser(), new AbilityBuilderDupe());
		assertNull(config.getAutoCastType());
		assertNull(config.getType());
		config.setAutoCastType(AutocastType.NEARESTENEMY);
		config.setType(AbilityBuilderType.NORMAL_UNITTARGET);
		assertSame(AutocastType.NEARESTENEMY, config.getAutoCastType());
		assertSame(AbilityBuilderType.NORMAL_UNITTARGET, config.getType());
		final AbilityBuilderSpecialDisplayFields display = new AbilityBuilderSpecialDisplayFields();
		final AbilityBuilderSpecialConfigFields special = new AbilityBuilderSpecialConfigFields();
		final AbilityBuilderOverrideFields override = new AbilityBuilderOverrideFields();
		config.setDisplayFields(display);
		config.setSpecialFields(special);
		config.setOverrideFields(override);
		assertSame(display, config.getDisplayFields());
		assertSame(special, config.getSpecialFields());
		assertSame(override, config.getOverrideFields());
	}

	@Test
	public void conditionListsRoundTrip() {
		final AbilityBuilderConfiguration config = new AbilityBuilderConfiguration(
				new AbilityBuilderParser(), new AbilityBuilderDupe());
		assertNull(config.getExtraTargetConditions());
		final List<com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABCondition> conditions = new ArrayList<>();
		config.setExtraTargetConditions(conditions);
		config.setExtraAutoTargetConditions(conditions);
		config.setExtraAutoNoTargetConditions(conditions);
		config.setExtraCastConditions(conditions);
		assertSame(conditions, config.getExtraTargetConditions());
		assertSame(conditions, config.getExtraAutoTargetConditions());
		assertSame(conditions, config.getExtraAutoNoTargetConditions());
		assertSame(conditions, config.getExtraCastConditions());
	}

	@Test
	public void actionListsRoundTrip() {
		final AbilityBuilderConfiguration config = new AbilityBuilderConfiguration(
				new AbilityBuilderParser(), new AbilityBuilderDupe());
		final List<com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABAction> actions = new ArrayList<>();
		config.setOnAddAbility(actions);
		config.setOnAddDisabledAbility(actions);
		config.setOnRemoveAbility(actions);
		config.setOnRemoveDisabledAbility(actions);
		config.setOnDeathPreCast(actions);
		config.setOnCancelPreCast(actions);
		config.setOnOrderIssued(actions);
		config.setOnActivate(actions);
		config.setOnDeactivate(actions);
		config.setOnLevelChange(actions);
		config.setOnBeginCasting(actions);
		config.setOnEndCasting(actions);
		config.setOnChannelTick(actions);
		config.setOnEndChannel(actions);
		assertSame(actions, config.getOnAddAbility());
		assertSame(actions, config.getOnAddDisabledAbility());
		assertSame(actions, config.getOnRemoveAbility());
		assertSame(actions, config.getOnRemoveDisabledAbility());
		assertSame(actions, config.getOnDeathPreCast());
		assertSame(actions, config.getOnCancelPreCast());
		assertSame(actions, config.getOnOrderIssued());
		assertSame(actions, config.getOnActivate());
		assertSame(actions, config.getOnDeactivate());
		assertSame(actions, config.getOnLevelChange());
		assertSame(actions, config.getOnBeginCasting());
		assertSame(actions, config.getOnEndCasting());
		assertSame(actions, config.getOnChannelTick());
		assertSame(actions, config.getOnEndChannel());
	}
}
