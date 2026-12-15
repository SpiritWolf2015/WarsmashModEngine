package com.etheller.warsmash.parsers.jass.scope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.scope.trigger.Trigger;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.JassGameEventsWar3;

import org.junit.jupiter.api.Test;

/** 职责：验证触发执行作用域在空输入下的字段初值、构造拷贝与订单工厂的字段往返。 */
public class CommonTriggerExecutionScopeTest {

	@Test
	public void nullTriggerKeepsEmptyScope() {
		final CommonTriggerExecutionScope scope = new CommonTriggerExecutionScope((Trigger) null);
		assertNull(scope.getTriggeringTrigger());
		assertNull(scope.getTriggeringUnit());
		assertNull(scope.getTriggerWidget());
		assertNull(scope.getEnumUnit());
		assertNull(scope.getExpiringTimer());
		assertNull(scope.getTriggerEventId());
		assertNull(scope.getEnumFilePath());
		assertNull(scope.getTriggerLocalStore());
		assertEquals(0, scope.getIssuedOrderId());
		assertEquals(0, scope.getLearnedSkill());
		assertEquals(0f, scope.getOrderPointX(), 0f);
		assertEquals(0f, scope.getOrderPointY(), 0f);
	}

	@Test
	public void copyConstructorIsEquivalentToParentScope() {
		final CommonTriggerExecutionScope parent = CommonTriggerExecutionScope.unitOrderScope(
				JassGameEventsWar3.EVENT_UNIT_ISSUED_ORDER, null, null, 852000);
		final CommonTriggerExecutionScope copy = new CommonTriggerExecutionScope(parent);
		assertSame(parent.getTriggerEventId(), copy.getTriggerEventId());
		assertEquals(parent.getIssuedOrderId(), copy.getIssuedOrderId());
		assertNull(copy.getTriggeringTrigger());
		assertNull(copy.getOrderedUnit());
	}

	@Test
	public void orderFactoriesFillScalarFields() {
		final CommonTriggerExecutionScope order = CommonTriggerExecutionScope.unitOrderScope(
				JassGameEventsWar3.EVENT_UNIT_ISSUED_ORDER, null, null, 852001);
		assertSame(JassGameEventsWar3.EVENT_UNIT_ISSUED_ORDER, order.getTriggerEventId());
		assertEquals(852001, order.getIssuedOrderId());
		assertEquals(0f, order.getOrderPointX(), 0f);

		final CommonTriggerExecutionScope pointOrder = CommonTriggerExecutionScope.unitOrderPointScope(
				JassGameEventsWar3.EVENT_UNIT_ISSUED_POINT_ORDER, null, null, 852002, 10f, 20f);
		assertSame(JassGameEventsWar3.EVENT_UNIT_ISSUED_POINT_ORDER, pointOrder.getTriggerEventId());
		assertEquals(852002, pointOrder.getIssuedOrderId());
		assertEquals(10f, pointOrder.getOrderPointX(), 0f);
		assertEquals(20f, pointOrder.getOrderPointY(), 0f);
		assertNull(TriggerExecutionScope.EMPTY.getTriggeringTrigger());
	}
}
