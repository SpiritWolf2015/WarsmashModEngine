package com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.etheller.interpreter.ast.scope.trigger.Trigger;

import org.junit.jupiter.api.Test;

/** 职责：验证脚本对话框按钮的帧往返、事件注册与空帧失败原因。 */
public class CScriptDialogButtonContractTest {

	@Test
	public void frameAccessorAndEventRegistrationRoundTrip() {
		final CScriptDialogButton button = new CScriptDialogButton(null, null);
		assertNull(button.getButtonFrame());
		assertTrue(button.eventTriggers.isEmpty());
		assertNotNull(button.addEvent(new Trigger()));
		assertEquals(1, button.eventTriggers.size());
		assertNotNull(button.addEvent(new Trigger()));
		assertEquals(2, button.eventTriggers.size());
	}

	@Test
	public void textAndEventsNeedConfiguredFrames() {
		final CScriptDialogButton button = new CScriptDialogButton(null, null);
		try {
			button.setText(null, "text");
			fail("Expected a null game UI to be rejected");
		}
		catch (final NullPointerException exception) {
			assertTrue(button.eventTriggers.isEmpty());
		}
		try {
			button.setupEvents(null);
			fail("Expected a null button frame to be rejected");
		}
		catch (final NullPointerException exception) {
			assertTrue(button.eventTriggers.isEmpty());
		}
	}
}
