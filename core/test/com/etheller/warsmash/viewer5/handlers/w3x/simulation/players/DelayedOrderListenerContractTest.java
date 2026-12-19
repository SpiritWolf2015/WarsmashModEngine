package com.etheller.warsmash.viewer5.handlers.w3x.simulation.players;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/** 职责：验证延迟订单监听器缓存七类动作、发布顺序与发布后清空行为。 */
public class DelayedOrderListenerContractTest {

	@Test
	public void allSevenActionsAreDelayedThenPublishedInOrder() {
		final RecordingCPlayerUnitOrderListener recorder = new RecordingCPlayerUnitOrderListener();
		final CPlayerUnitOrderListenerDelaying delaying = new CPlayerUnitOrderListenerDelaying(recorder);
		delaying.issueTargetOrder(1, 2, 3, 4, true);
		delaying.issuePointOrder(5, 6, 7, 1.5f, 2.5f, false);
		delaying.issueDropItemAtPointOrder(8, 9, 10, 11, 3.5f, 4.5f, true);
		delaying.issueDropItemAtTargetOrder(12, 13, 14, 15, 16, false);
		delaying.issueImmediateOrder(17, 18, 19, true);
		delaying.unitCancelTrainingItem(20, 21);
		delaying.issueGuiPlayerEvent(22);
		assertTrue(recorder.getCalls().isEmpty());
		delaying.publishDelayedActions();
		final List<String> calls = recorder.getCalls();
		assertEquals(7, calls.size());
		assertEquals("target:1,2,3,4,true", calls.get(0));
		assertEquals("point:5,6,7,1.5,2.5,false", calls.get(1));
		assertEquals("dropPoint:8,9,10,11,3.5,4.5,true", calls.get(2));
		assertEquals("dropTarget:12,13,14,15,16,false", calls.get(3));
		assertEquals("immediate:17,18,19,true", calls.get(4));
		assertEquals("cancel:20,21", calls.get(5));
		assertEquals("gui:22", calls.get(6));
		delaying.publishDelayedActions();
		assertEquals(7, calls.size());
	}
}
