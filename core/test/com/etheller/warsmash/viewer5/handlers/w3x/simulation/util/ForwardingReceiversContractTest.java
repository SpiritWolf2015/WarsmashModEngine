package com.etheller.warsmash.viewer5.handlers.w3x.simulation.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import org.junit.jupiter.api.Test;

/** 职责：验证转发接收器的错误键、目标字段、重置行为与工具枚举句柄。 */
public class ForwardingReceiversContractTest {

	@Test
	public void externStringActivationReceiverMapsEveryFailureToItsKey() {
		final ExternStringMsgAbilityActivationReceiver receiver = new ExternStringMsgAbilityActivationReceiver();
		assertSame(receiver, receiver.reset());
		assertNull(receiver.getExternStringKey());
		assertFalse(receiver.isUseOk());
		receiver.useOk();
		assertTrue(receiver.isUseOk());
		assertNull(receiver.getExternStringKey());
		receiver.reset();
		receiver.unknownReasonUseNotOk();
		assertEquals("Replaceme", receiver.getExternStringKey());
		receiver.notAnActiveAbility();
		assertEquals("", receiver.getExternStringKey());
		receiver.missingRequirement(War3ID.fromString("hfoo"), 2);
		assertEquals("", receiver.getExternStringKey());
		receiver.missingHeroLevelRequirement(3);
		assertEquals("", receiver.getExternStringKey());
		receiver.noHeroSkillPointsAvailable();
		assertEquals("", receiver.getExternStringKey());
		receiver.cooldownNotYetReady(1f, 2f);
		assertEquals("Cooldown", receiver.getExternStringKey());
		receiver.techtreeMaximumReached();
		assertEquals("", receiver.getExternStringKey());
		receiver.techItemAlreadyInProgress();
		assertEquals("", receiver.getExternStringKey());
		receiver.disabled();
		assertEquals("", receiver.getExternStringKey());
		receiver.noChargesRemaining();
		assertEquals("", receiver.getExternStringKey());
		receiver.activationCheckFailed("Nogold");
		assertEquals("Nogold", receiver.getExternStringKey());
		assertNotNull(ExternStringMsgAbilityActivationReceiver.INSTANCE);
	}

	@Test
	public void externStringTargetCheckReceiverKeepsTargetAndKey() {
		final ExternStringMsgTargetCheckReceiver<String> receiver = ExternStringMsgTargetCheckReceiver
				.getInstance();
		assertSame(receiver, receiver.reset());
		assertNull(receiver.getTarget());
		assertNull(receiver.getExternStringKey());
		receiver.targetOk("chosen");
		assertEquals("chosen", receiver.getTarget());
		receiver.reset();
		receiver.notAnActiveAbility();
		assertEquals("", receiver.getExternStringKey());
		receiver.orderIdNotAccepted();
		assertEquals("", receiver.getExternStringKey());
		receiver.targetCheckFailed("Noroom");
		assertEquals("Noroom", receiver.getExternStringKey());
	}

	@Test
	public void pointAndWidgetTargetCheckReceiversKeepOrClearTheirTarget() {
		final PointAbilityTargetCheckReceiver point = new PointAbilityTargetCheckReceiver();
		assertSame(point, point.reset());
		assertNull(point.getTarget());
		final AbilityPointTarget target = new AbilityPointTarget(1f, 2f);
		point.targetOk(target);
		assertSame(target, point.getTarget());
		assertEquals(1f, point.getTarget().getX(), 0.0001f);
		point.notAnActiveAbility();
		assertNull(point.getTarget());
		point.targetOk(target);
		point.orderIdNotAccepted();
		assertNull(point.getTarget());
		point.targetOk(target);
		point.targetCheckFailed("Nogold");
		assertNull(point.getTarget());
		assertNotNull(PointAbilityTargetCheckReceiver.INSTANCE);
		final CWidgetAbilityTargetCheckReceiver widget = new CWidgetAbilityTargetCheckReceiver();
		assertSame(widget, widget.reset());
		widget.notAnActiveAbility();
		assertNull(widget.getTarget());
		widget.orderIdNotAccepted();
		assertNull(widget.getTarget());
		widget.targetCheckFailed("Nogold");
		assertNull(widget.getTarget());
		assertNotNull(CWidgetAbilityTargetCheckReceiver.INSTANCE);
	}

	@Test
	public void smallEnumsKeepDeclaredValuesAndHandleIds() {
		assertEquals(4, ResourceType.VALUES.length);
		assertEquals(0, ResourceType.GOLD.getHandleId());
		assertEquals(3, ResourceType.MANA.getHandleId());
		assertEquals(4, TargetType.values().length);
		assertEquals(TargetType.NO_TARGET, TargetType.valueOf("NO_TARGET"));
		assertEquals(5, TeamType.values().length);
		assertEquals(10, TextTagConfigType.values().length);
		assertEquals("Gold", TextTagConfigType.GOLD.getKey());
		assertEquals("Bash", TextTagConfigType.BASH.getKey());
	}
}
