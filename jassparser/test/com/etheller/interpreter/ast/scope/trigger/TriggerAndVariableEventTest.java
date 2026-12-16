package com.etheller.interpreter.ast.scope.trigger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.QueuedTrigger;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.scope.variableevent.CLimitOp;
import com.etheller.interpreter.ast.scope.variableevent.VariableEvent;
import com.etheller.interpreter.ast.value.CodeJassValue;
import com.etheller.interpreter.ast.value.IntegerJassValue;

import org.junit.jupiter.api.Test;

/** 职责：验证触发器的条件、动作、事件与变量事件的回调次数、启用状态和边界行为。 */
public class TriggerAndVariableEventTest {

	@Test
	public void triggerEvaluatesConditionsAndExecutesActions() {
		final GlobalScope globals = new GlobalScope();
		final Trigger trigger = new Trigger();
		final RecordingJassFunction action = new RecordingJassFunction(IntegerJassValue.ZERO);
		final RecordingTriggerBooleanExpression passing = new RecordingTriggerBooleanExpression(true);
		final RecordingTriggerBooleanExpression failing = new RecordingTriggerBooleanExpression(false);
		assertEquals(0, trigger.addAction(action));
		assertEquals(0, trigger.addCondition(passing));
		assertTrue(trigger.evaluate(globals, TriggerExecutionScope.EMPTY));
		assertEquals(1, passing.getCalls());
		trigger.execute(globals, TriggerExecutionScope.EMPTY);
		assertEquals(1, action.getCalls());
		assertEquals(0, trigger.getEvalCount());
		assertEquals(0, trigger.getExecCount());
		assertEquals(1, trigger.addCondition(failing));
		assertFalse(trigger.evaluate(globals, TriggerExecutionScope.EMPTY));
		trigger.removeCondition(failing);
		assertTrue(trigger.evaluate(globals, TriggerExecutionScope.EMPTY));
		trigger.addCondition(failing);
		trigger.removeConditionAtIndex(1);
		assertTrue(trigger.evaluate(globals, TriggerExecutionScope.EMPTY));
		trigger.addCondition(failing);
		trigger.clearConditions();
		assertTrue(trigger.evaluate(globals, TriggerExecutionScope.EMPTY));
		assertTrue(trigger.isEnabled());
		trigger.setEnabled(false);
		assertFalse(trigger.isEnabled());
		trigger.setEnabled(true);
		assertTrue(trigger.isWaitOnSleeps());
		trigger.setWaitOnSleeps(false);
		assertFalse(trigger.isWaitOnSleeps());
		assertTrue(trigger.getHandleId() > 0);
		trigger.reset();
		assertEquals(0, trigger.getEvalCount());
	}

	@Test
	public void triggerDestroyRemovesRegisteredEvents() {
		final Trigger trigger = new Trigger();
		final RemovableTriggerEventAnon1301 event = new RemovableTriggerEventAnon1301(trigger);
		assertNotSame(event, RemovableTriggerEvent.doNothing(trigger));
		trigger.destroy();
		final RemovableTriggerEvent nothing = RemovableTriggerEvent.doNothing(trigger);
		trigger.removeEvent(nothing);
		trigger.destroy();
		assertTrue(trigger.isEnabled());
	}

	@Test
	public void codeActionQueuesThreadAndTriggerScopeExposesTrigger() {
		final GlobalScope globals = new GlobalScope();
		final Trigger trigger = new Trigger();
		assertEquals(0, trigger.addAction(new CodeJassValue(3)));
		assertSame(trigger, trigger.getTriggerExecutionScope().getTriggeringTrigger());
		trigger.execute(globals, TriggerExecutionScope.EMPTY);
		assertNull(globals.getCurrentThread());
		assertTrue(trigger.isEnabled());
	}

	@Test
	public void variableEventMatchesLimitOperatorsAndFiresTrigger() {
		final Trigger trigger = new Trigger();
		final RecordingJassFunction action = new RecordingJassFunction(IntegerJassValue.ZERO);
		trigger.addAction(action);
		assertEquals(6, CLimitOp.VALUES.length);
		assertEquals(2, CLimitOp.EQUAL.getHandleId());
		assertTrue(new VariableEvent(trigger, CLimitOp.EQUAL, 4.0).isMatching(4.0));
		assertFalse(new VariableEvent(trigger, CLimitOp.EQUAL, 4.0).isMatching(4.5));
		assertTrue(new VariableEvent(trigger, CLimitOp.GREATER_THAN, 4.0).isMatching(4.5));
		assertFalse(new VariableEvent(trigger, CLimitOp.GREATER_THAN, 4.0).isMatching(4.0));
		assertTrue(new VariableEvent(trigger, CLimitOp.GREATER_THAN_OR_EQUAL, 4.0).isMatching(4.0));
		assertTrue(new VariableEvent(trigger, CLimitOp.LESS_THAN, 4.0).isMatching(3.5));
		assertTrue(new VariableEvent(trigger, CLimitOp.LESS_THAN_OR_EQUAL, 4.0).isMatching(4.0));
		assertTrue(new VariableEvent(trigger, CLimitOp.NOT_EQUAL, 4.0).isMatching(4.5));
		final VariableEvent event = new VariableEvent(trigger, CLimitOp.GREATER_THAN, 4.0);
		assertSame(trigger, event.getTrigger());
		assertSame(CLimitOp.GREATER_THAN, event.getLimitOp());
		assertEquals(4.0, event.getDoubleValue(), 0.0001);
		final GlobalScope globals = new GlobalScope();
		event.fire(globals);
		assertEquals(1, action.getCalls());
		globals.replayQueuedTriggers();
		assertEquals(1, action.getCalls());
	}

	@Test
	public void queuedTriggerHonorsFilterButNotEnabledState() {
		final GlobalScope globals = new GlobalScope();
		final Trigger trigger = new Trigger();
		final RecordingJassFunction action = new RecordingJassFunction(IntegerJassValue.ZERO);
		trigger.addAction(action);
		final TriggerExecutionScope scope = TriggerExecutionScope.EMPTY;
		final QueuedTrigger passing = new QueuedTrigger(null, scope, trigger, scope, scope);
		passing.fire(globals);
		assertEquals(1, action.getCalls());
		trigger.setEnabled(false);
		passing.fire(globals);
		assertEquals(2, action.getCalls());
		trigger.setEnabled(true);
		final RecordingTriggerBooleanExpression filter = new RecordingTriggerBooleanExpression(false);
		final QueuedTrigger filtered = new QueuedTrigger(filter, scope, trigger, scope, scope);
		filtered.fire(globals);
		assertEquals(2, action.getCalls());
		assertEquals(1, filter.getCalls());
		globals.queueTrigger(null, null, trigger, scope, scope);
		assertEquals(3, action.getCalls());
		trigger.setEnabled(false);
		globals.queueTrigger(null, null, trigger, scope, scope);
		assertEquals(3, action.getCalls());
	}
}
