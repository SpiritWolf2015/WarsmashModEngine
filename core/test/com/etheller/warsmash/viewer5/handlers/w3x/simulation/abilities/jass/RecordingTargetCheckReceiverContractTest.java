package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.jass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 职责：验证记录型目标检查接收器的状态往返、共享实例与重置行为。 */
public class RecordingTargetCheckReceiverContractTest {

	@Test
	public void sharedInstanceKeepsTargetAndFlags() {
		final RecordingAbilityTargetCheckReceiver<String> receiver = RecordingAbilityTargetCheckReceiver.getInstance();
		assertNotNull(RecordingAbilityTargetCheckReceiver.INSTANCE);
		assertSame(receiver, receiver.reset());
		assertNull(receiver.getTarget());
		assertFalse(receiver.isTargetOk());
		receiver.targetOk("chosen");
		assertEquals("chosen", receiver.getTarget());
		assertTrue(receiver.isTargetOk());
		receiver.notAnActiveAbility();
		assertTrue(receiver.isNotActive());
		receiver.orderIdNotAccepted();
		assertTrue(receiver.isWrongId());
		receiver.targetCheckFailed("Nogold");
		assertEquals("Nogold", receiver.getCommandStringErrorKey());
	}

	@Test
	public void resetClearsEveryObservableField() {
		final RecordingAbilityTargetCheckReceiver<String> receiver = new RecordingAbilityTargetCheckReceiver<>();
		receiver.targetOk("chosen");
		receiver.notAnActiveAbility();
		receiver.orderIdNotAccepted();
		receiver.targetCheckFailed("Nogold");
		assertSame(receiver, receiver.reset());
		assertNull(receiver.getTarget());
		assertNull(receiver.getCommandStringErrorKey());
		assertFalse(receiver.isTargetOk());
		assertFalse(receiver.isNotActive());
		assertFalse(receiver.isWrongId());
	}
}
