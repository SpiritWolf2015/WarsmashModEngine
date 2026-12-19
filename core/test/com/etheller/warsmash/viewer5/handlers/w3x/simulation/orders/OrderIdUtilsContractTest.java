package com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 职责：验证 OrderIdUtils 反射自建的订单号与名称双向静态映射。 */
public class OrderIdUtilsContractTest {

	@Test
	public void knownOrderNamesResolveToDeclaredIds() {
		assertEquals(OrderIds.cancel, OrderIdUtils.getOrderId("cancel"));
		assertEquals(OrderIds.cancel, OrderIdUtils.getOrderId("CANCEL"));
		assertEquals(OrderIds.buildmenu, OrderIdUtils.getOrderId("buildmenu"));
		assertEquals(OrderIds.itemdrag01, OrderIdUtils.getOrderId("ITEMDRAG01"));
	}

	@Test
	public void unknownNamesResolveToZero() {
		assertEquals(0, OrderIdUtils.getOrderId("not_an_order"));
		assertEquals(0, OrderIdUtils.getOrderId(""));
	}

	@Test
	public void declaredIdsResolveBackToNames() {
		assertEquals("cancel", OrderIdUtils.getStringFromOrderId(OrderIds.cancel));
		final String shared = OrderIdUtils.getStringFromOrderId(OrderIds.build);
		assertNotNull(shared);
		assertTrue("build".equals(shared) || "buildmenu".equals(shared));
		assertNull(OrderIdUtils.getStringFromOrderId(0));
	}

	@Test
	public void orderIdConstantsKeepTheirDocumentedValues() {
		assertEquals(851994, OrderIds.buildmenu);
		assertEquals(851976, OrderIds.cancel);
		assertEquals(852003, OrderIds.itemdrag01);
	}
}
