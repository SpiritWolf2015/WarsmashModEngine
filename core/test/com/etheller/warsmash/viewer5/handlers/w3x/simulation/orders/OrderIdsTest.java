package com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

/** 职责：验证智能、停止、采集等常用订单号的稳定性。 */
public class OrderIdsTest {

	@Test
	public void coreOrderIdsKeepTheirValues() {
		assertEquals(851971, OrderIds.smart);
		assertEquals(851972, OrderIds.stop);
		assertEquals(852018, OrderIds.harvest);
		assertEquals(852185, OrderIds.acolyteharvest);
		assertNotEquals(OrderIds.smart, OrderIds.stop);
	}
}
