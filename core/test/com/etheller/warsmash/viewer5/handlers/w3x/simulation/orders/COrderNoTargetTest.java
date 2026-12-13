package com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 职责：验证无目标订单的句柄、订单号与排队标志。 */
public class COrderNoTargetTest {

	@Test
	public void constructorKeepsOrderFields() {
		final COrderNoTarget order = new COrderNoTarget(7, OrderIds.stop, false);
		assertEquals(7, order.getAbilityHandleId());
		assertEquals(OrderIds.stop, order.getOrderId());
		assertFalse(order.isQueued());
	}

	@Test
	public void queuedFlagRoundTrips() {
		final COrderNoTarget queued = new COrderNoTarget(0, OrderIds.smart, true);
		assertTrue(queued.isQueued());
		assertEquals(0, queued.getAbilityHandleId());
	}
}
