package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABAction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABCondition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CommandStringErrorKeysEnum;
import org.junit.jupiter.api.Test;

/** 职责：验证能力解析器值对象的字段往返、默认值与类型枚举句柄。 */
public class AbilityBuilderParserFieldsContractTest {

	@Test
	public void scalarAndObjectFieldsRoundTrip() {
		final AbilityBuilderParser parser = new AbilityBuilderParser();
		assertNull(parser.getIds());
		assertNull(parser.getType());
		assertNull(parser.getDisplayFields());
		assertNull(parser.getSpecialFields());
		assertNull(parser.getOverrideFields());
		final List<AbilityBuilderDupe> ids = new ArrayList<>();
		final AbilityBuilderSpecialDisplayFields display = new AbilityBuilderSpecialDisplayFields();
		final AbilityBuilderSpecialConfigFields special = new AbilityBuilderSpecialConfigFields();
		final AbilityBuilderOverrideFields override = new AbilityBuilderOverrideFields();
		parser.setIds(ids);
		parser.setType(AbilityBuilderType.PASSIVE);
		parser.setDisplayFields(display);
		parser.setSpecialFields(special);
		parser.setOverrideFields(override);
		assertSame(ids, parser.getIds());
		assertSame(AbilityBuilderType.PASSIVE, parser.getType());
		assertSame(display, parser.getDisplayFields());
		assertSame(special, parser.getSpecialFields());
		assertSame(override, parser.getOverrideFields());
	}

	@Test
	public void actionAndConditionListsRoundTrip() {
		final AbilityBuilderParser parser = new AbilityBuilderParser();
		assertNull(parser.getExtraTargetConditions());
		assertNull(parser.getOnAddAbility());
		assertNull(parser.getOnEndChannel());
		final List<ABCondition> conditions = new ArrayList<>();
		final List<ABAction> actions = new ArrayList<>();
		final List<ABAction> endChannel = new ArrayList<>();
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
		parser.setOnBeginCasting(actions);
		parser.setOnLevelChange(actions);
		parser.setOnEndCasting(actions);
		parser.setOnChannelTick(actions);
		parser.setOnEndChannel(endChannel);
		assertSame(conditions, parser.getExtraTargetConditions());
		assertSame(conditions, parser.getExtraAutoTargetConditions());
		assertSame(conditions, parser.getExtraAutoNoTargetConditions());
		assertSame(conditions, parser.getExtraCastConditions());
		assertSame(actions, parser.getOnAddAbility());
		assertSame(actions, parser.getOnAddDisabledAbility());
		assertSame(actions, parser.getOnRemoveAbility());
		assertSame(actions, parser.getOnRemoveDisabledAbility());
		assertSame(actions, parser.getOnDeathPreCast());
		assertSame(actions, parser.getOnCancelPreCast());
		assertSame(actions, parser.getOnOrderIssued());
		assertSame(actions, parser.getOnActivate());
		assertSame(actions, parser.getOnDeactivate());
		assertSame(actions, parser.getOnBeginCasting());
		assertSame(actions, parser.getOnLevelChange());
		assertSame(actions, parser.getOnEndCasting());
		assertSame(actions, parser.getOnChannelTick());
		assertSame(endChannel, parser.getOnEndChannel());
	}

	@Test
	public void configAndDisplayFieldsKeepNullDefaultsAndEnumValues() {
		final AbilityBuilderSpecialConfigFields special = new AbilityBuilderSpecialConfigFields();
		assertNull(special.getBufferManaRequired());
		assertNull(special.getPairUnitTypeError());
		assertNull(special.getBehaviorCategory());
		special.setPairUnitTypeError(CommandStringErrorKeysEnum.NOT_ENOUGH_GOLD);
		assertSame(CommandStringErrorKeysEnum.NOT_ENOUGH_GOLD, special.getPairUnitTypeError());
		final List<ABCondition> conditions = new ArrayList<>();
		special.setPointTargeted(conditions);
		assertSame(conditions, special.getPointTargeted());
		final AbilityBuilderSpecialDisplayFields display = new AbilityBuilderSpecialDisplayFields();
		assertNull(display.getShowOnAndOffIcons());
		assertNull(display.getFoodCost());
		assertEquals(15, AbilityBuilderType.VALUES.length);
		assertEquals(0, AbilityBuilderType.NORMAL_AUTOTARGET.getHandleId());
	}
}
