package com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.replacement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

/** 职责：验证攻击替换优先级枚举的声明顺序与可变优先级字段。 */
public class CUnitAttackReplacementPriorityContractTest {

	@Test
	public void prioritiesKeepDeclaredOrder() {
		assertEquals(5, CUnitAttackReplacementPriority.values().length);
		assertEquals(0, CUnitAttackReplacementPriority.AUTOCAST.getPriority());
		assertEquals(1, CUnitAttackReplacementPriority.HIGHPRI.getPriority());
		assertEquals(4, CUnitAttackReplacementPriority.NOPRIORITY.getPriority());
		assertSame(CUnitAttackReplacementPriority.INVENTORY,
				CUnitAttackReplacementPriority.valueOf("INVENTORY"));
	}

	@Test
	public void priorityCanBeOverridden() {
		final CUnitAttackReplacementPriority type = CUnitAttackReplacementPriority.LOWPRIORITY;
		assertEquals(3, type.getPriority());
		type.setPriority(9);
		assertEquals(9, type.getPriority());
		type.setPriority(3);
		assertEquals(3, type.getPriority());
	}
}
