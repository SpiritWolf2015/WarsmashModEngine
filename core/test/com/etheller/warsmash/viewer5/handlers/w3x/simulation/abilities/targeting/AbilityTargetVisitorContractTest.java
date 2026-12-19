package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

import org.junit.jupiter.api.Test;

/** 职责：验证目标访问器的四类分派、存活判定与 JASS 句柄值对象。 */
public class AbilityTargetVisitorContractTest {

	@Test
	public void interfaceConstantsSelectExactlyOneTargetKind() {
		assertNotNull(AbilityTargetVisitor.UNIT);
		assertNotNull(AbilityTargetVisitor.DESTRUCTABLE);
		assertNotNull(AbilityTargetVisitor.POINT);
		assertNotNull(AbilityTargetVisitor.ITEM);
		assertNull(AbilityTargetVisitor.UNIT.accept((AbilityPointTarget) null));
		assertNull(AbilityTargetVisitor.UNIT.accept((CDestructable) null));
		assertNull(AbilityTargetVisitor.UNIT.accept((CItem) null));
		assertNull(AbilityTargetVisitor.DESTRUCTABLE.accept((AbilityPointTarget) null));
		assertNull(AbilityTargetVisitor.DESTRUCTABLE.accept((CUnit) null));
		assertNull(AbilityTargetVisitor.DESTRUCTABLE.accept((CItem) null));
		assertNull(AbilityTargetVisitor.POINT.accept((CUnit) null));
		assertNull(AbilityTargetVisitor.POINT.accept((CDestructable) null));
		assertNull(AbilityTargetVisitor.POINT.accept((CItem) null));
		assertNull(AbilityTargetVisitor.ITEM.accept((AbilityPointTarget) null));
		assertNull(AbilityTargetVisitor.ITEM.accept((CUnit) null));
		assertNull(AbilityTargetVisitor.ITEM.accept((CDestructable) null));
	}

	@Test
	public void namedAnonVisitorsFollowTheSameSelectionContract() {
		final AbilityTargetVisitorAnon701 item = new AbilityTargetVisitorAnon701();
		final AbilityTargetVisitorAnon702 point = new AbilityTargetVisitorAnon702();
		final AbilityTargetVisitorAnon703 destructable = new AbilityTargetVisitorAnon703();
		final AbilityTargetVisitorAnon704 unit = new AbilityTargetVisitorAnon704();
		assertNull(item.accept((AbilityPointTarget) null));
		assertNull(item.accept((CUnit) null));
		assertNull(point.accept((CUnit) null));
		assertNull(destructable.accept((CItem) null));
		assertNull(unit.accept((AbilityPointTarget) null));
		assertNull(unit.accept((CDestructable) null));
		assertNull(unit.accept((CItem) null));
	}

	@Test
	public void stillAliveAndWidgetVisitorsExposeDeclaredReturns() {
		assertTrue(AbilityTargetStillAliveVisitor.INSTANCE.accept((AbilityPointTarget) null));
		assertNotNull(AbilityTargetStillAliveVisitor.INSTANCE);
		assertNull(AbilityTargetWidgetVisitor.INSTANCE.accept((AbilityPointTarget) null));
		assertNull(AbilityTargetWidgetVisitor.INSTANCE.accept((CUnit) null));
		assertNull(AbilityTargetWidgetVisitor.INSTANCE.accept((CDestructable) null));
		assertNull(AbilityTargetWidgetVisitor.INSTANCE.accept((CItem) null));
		assertNull(AbilityTargetUnitVisitor.INSTANCE.accept((AbilityPointTarget) null));
		assertNull(AbilityTargetUnitVisitor.INSTANCE.accept((CDestructable) null));
		assertNull(AbilityTargetItemVisitor.INSTANCE.accept((CUnit) null));
		assertNull(AbilityTargetItemVisitor.INSTANCE.accept((CDestructable) null));
	}

	@Test
	public void jassVisitorKeepsHandleIdAndExecutionScope() {
		final AbilityTargetVisitorJass visitor = new AbilityTargetVisitorJass(17, null);
		assertEquals(17, visitor.getHandleId());
		assertSame(visitor, visitor.reset(TriggerExecutionScope.EMPTY));
		assertSame(visitor, visitor.reset(null));
		assertEquals(17, visitor.getHandleId());
	}

	@Test
	public void pointTargetKeepsCoordinates() {
		final AbilityPointTarget target = new AbilityPointTarget(3f, 4f);
		assertEquals(3f, target.getX(), 0.0001f);
		assertEquals(4f, target.getY(), 0.0001f);
		assertTrue(AbilityTargetVisitor.UNIT instanceof AbilityTargetVisitorAnon704);
		assertTrue(AbilityTargetVisitor.POINT instanceof AbilityTargetVisitorAnon702);
	}
}
