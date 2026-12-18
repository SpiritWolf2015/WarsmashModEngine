package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 职责：验证命令按钮值对象的字段往返、默认无限充能、类型枚举与原始码查找器单例。 */
public class COrderButtonContractTest {

	@Test
	public void constructorSetsOrderIdAndInfiniteCharges() {
		final COrderButton button = new COrderButton(851971);
		assertEquals(851971, button.getOrderId());
		assertEquals(-1, button.getCharges());
		assertFalse(button.isDisabled());
		assertFalse(button.isAutoCastActive());
	}

	@Test
	public void allSettersRoundTripTheirFields() {
		final COrderButton button = new COrderButton(1);
		button.setOrderId(2);
		button.setAutoCastOrderId(3);
		button.setAutoCastUnOrderId(4);
		button.setContainerMenuOrderId(5);
		button.setDisabled(true);
		button.setManaCost(6);
		button.setGoldCost(7);
		button.setLumberCost(8);
		button.setCharges(9);
		button.setFoodCost(10);
		button.setType(JassOrderButtonType.UNIT_TARGET);
		button.setAutoCastActive(true);
		assertEquals(2, button.getOrderId());
		assertEquals(3, button.getAutoCastOrderId());
		assertEquals(4, button.getAutoCastUnOrderId());
		assertEquals(5, button.getContainerMenuOrderId());
		assertTrue(button.isDisabled());
		assertEquals(6, button.getManaCost());
		assertEquals(7, button.getGoldCost());
		assertEquals(8, button.getLumberCost());
		assertEquals(9, button.getCharges());
		assertEquals(10, button.getFoodCost());
		assertSame(JassOrderButtonType.UNIT_TARGET, button.getType());
		assertTrue(button.isAutoCastActive());
	}

	@Test
	public void buttonTypeEnumAndVisitorSingletonAreStable() {
		assertEquals(JassOrderButtonType.values().length, JassOrderButtonType.VALUES.length);
		assertEquals(7, JassOrderButtonType.VALUES.length);
		assertSame(GetAbilityByRawcodeVisitor.getInstance(), GetAbilityByRawcodeVisitor.getInstance());
		assertSame(GetAbilityByRawcodeVisitor.getInstance(),
				GetAbilityByRawcodeVisitor.getInstance().reset(com.etheller.warsmash.util.War3ID.fromString("A000")));
	}
}
