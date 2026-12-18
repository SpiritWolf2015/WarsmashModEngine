package com.etheller.warsmash.parsers.jass.triggers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CGameSpeed;

import org.junit.jupiter.api.Test;

/** 职责：用内存值验证 JASS 触发器句柄列表、条件与动作对象、布尔表达式组合。 */
public class TriggerValueObjectsContractTest {

	@Test
	public void stringListConvertsToAndFromJavaValues() {
		final List<String> values = new ArrayList<>(Arrays.asList("alpha", "beta"));
		final StringList list = new StringList(7, values);
		assertEquals(7, list.getHandleId());
		assertEquals(2, list.size());
		assertEquals(values, list.asJavaValue());
		final StringList empty = new StringList(9);
		assertEquals(9, empty.getHandleId());
		assertTrue(empty.asJavaValue().isEmpty());
		empty.add(com.etheller.interpreter.ast.value.StringJassValue.of("gamma"));
		assertEquals(Arrays.asList("gamma"), empty.asJavaValue());
	}

	@Test
	public void triggerConditionAndActionKeepConstructorFields() {
		final FixedBooleanExpression boolexpr = new FixedBooleanExpression(true);
		final TriggerCondition condition = new TriggerCondition(boolexpr, null, 3);
		assertSame(boolexpr, condition.getBoolexpr());
		assertNull(condition.getTrigger());
		assertEquals(3, condition.getConditionIndex());
		final TriggerAction action = new TriggerAction(null, null, 5);
		assertNull(action.getTrigger());
		assertNull(action.getActionFunc());
		assertEquals(5, action.getActionIndex());
	}

	@Test
	public void booleanExpressionCompositionIsObservable() {
		final FixedBooleanExpression yes = new FixedBooleanExpression(true);
		final FixedBooleanExpression no = new FixedBooleanExpression(false);
		assertTrue(new BoolExprAnd(yes, yes).evaluate(null, null));
		assertFalse(new BoolExprAnd(yes, no).evaluate(null, null));
		assertTrue(new BoolExprOr(no, yes).evaluate(null, null));
		assertFalse(new BoolExprOr(no, no).evaluate(null, null));
		assertFalse(new BoolExprNot(no).evaluate(null, null));
		assertTrue(new BoolExprNot(yes).evaluate(null, null));
	}

	@Test
	public void handleContainersKeepIdsAndContents() {
		final HandleList handles = new HandleList(11);
		assertEquals(11, handles.getHandleId());
		assertTrue(handles.isEmpty());
		final UnitGroup group = new UnitGroup(13);
		assertEquals(13, group.getHandleId());
		assertTrue(group.isEmpty());
		final EnumSet<CGameSpeed> speeds = EnumSet.of(CGameSpeed.NORMAL, CGameSpeed.FAST);
		final EnumSetHandle<CGameSpeed> handle = new EnumSetHandle<>(17, speeds);
		assertEquals(17, handle.getHandleId());
		assertSame(speeds, handle.getEnumSet());
		assertTrue(handle.getEnumSet().contains(CGameSpeed.FAST));
	}

	@Test
	public void locationJassExposesCoordinatesAndHandle() {
		final LocationJass location = new LocationJass(12.5f, -8f, 19);
		assertEquals(19, location.getHandleId());
		assertEquals(12.5f, location.getX(), 0.0001f);
		assertEquals(-8f, location.getY(), 0.0001f);
	}
}
