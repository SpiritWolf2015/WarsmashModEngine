package com.etheller.warsmash.viewer5.handlers.w3x.simulation.players;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.fail;

import com.etheller.interpreter.ast.scope.trigger.Trigger;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.CWidgetEvent;

import org.junit.jupiter.api.Test;

/** 职责：验证玩家/组件触发器事件值对象的固定字段与未装配依赖的失败原因。 */
public class PlayerEventValueContractTest {

	@Test
	public void playerEventKeepsTriggerAndEventType() {
		final Trigger trigger = new Trigger();
		final CPlayerEvent event = new CPlayerEvent(null, null, trigger, null, null);
		assertSame(trigger, event.getTrigger());
		assertNull(event.getEventType());
	}

	@Test
	public void widgetEventKeepsTriggerAndEventType() {
		final Trigger trigger = new Trigger();
		final CWidgetEvent event = new CWidgetEvent(null, null, trigger, null, null);
		assertSame(trigger, event.getTrigger());
		assertNull(event.getEventType());
	}

	@Test
	public void firingAndRemovalNeedConfiguredDependencies() {
		final Trigger trigger = new Trigger();
		final CPlayerEvent playerEvent = new CPlayerEvent(null, null, trigger, null, null);
		try {
			playerEvent.remove();
			fail("Expected a null player to be rejected");
		}
		catch (final NullPointerException exception) {
			assertSame(trigger, playerEvent.getTrigger());
		}
		try {
			playerEvent.fire((CPlayer) null, null);
			fail("Expected a null global scope to be rejected");
		}
		catch (final NullPointerException exception) {
			assertNull(playerEvent.getEventType());
		}
		final CWidgetEvent widgetEvent = new CWidgetEvent(null, null, new Trigger(), null, null);
		try {
			widgetEvent.remove();
			fail("Expected a null widget to be rejected");
		}
		catch (final NullPointerException exception) {
			assertNull(widgetEvent.getEventType());
		}
	}
}
