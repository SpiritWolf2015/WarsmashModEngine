package com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 职责：验证目标 widget 订单的相等性、散列与排队标志。 */
public class COrderTargetWidgetTest {

	@Test
	public void constructorKeepsOrderFields() {
		final COrderTargetWidget order = new COrderTargetWidget(3, OrderIds.smart, 42, false);
		assertEquals(3, order.getAbilityHandleId());
		assertEquals(OrderIds.smart, order.getOrderId());
		assertFalse(order.isQueued());
	}

	@Test
	public void equalityUsesAllFields() {
		final COrderTargetWidget first = new COrderTargetWidget(3, OrderIds.smart, 42, false);
		final COrderTargetWidget same = new COrderTargetWidget(3, OrderIds.smart, 42, false);
		final COrderTargetWidget other = new COrderTargetWidget(3, OrderIds.smart, 43, false);
		assertTrue(first.equals(same));
		assertEquals(first.hashCode(), same.hashCode());
		assertFalse(first.equals(other));
		assertFalse(first.equals(null));
	}
}
