package com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.etheller.warsmash.util.War3ID;

import org.junit.jupiter.api.Test;

/** 职责：验证单位状态增益值对象、类型枚举与句柄序号的固定结果。 */
public class UnitValueObjectsContractTest {

	@Test
	public void nonStackingStatBuffRoundTripsFields() {
		final NonStackingStatBuff buff = new NonStackingStatBuff(NonStackingStatBuffType.ATKSPD, "STACK", 1.5f);
		assertSame(NonStackingStatBuffType.ATKSPD, buff.getBuffType());
		assertEquals("STACK", buff.getStackingKey());
		assertEquals(1.5f, buff.getValue(), 0.0001f);
		assertEquals(0, buff.getHandleId());
		buff.setBuffType(NonStackingStatBuffType.MAXHP);
		buff.setStackingKey("custom");
		buff.setValue(3f);
		assertSame(NonStackingStatBuffType.MAXHP, buff.getBuffType());
		assertEquals("custom", buff.getStackingKey());
		assertEquals(3f, buff.getValue(), 0.0001f);
		assertEquals("STACK", NonStackingStatBuff.ALLOW_STACKING_KEY);
	}

	@Test
	public void stateModBuffAndFxRoundTripFields() {
		final StateModBuff buff = new StateModBuff(StateModBuffType.ETHEREAL, 42L);
		assertSame(StateModBuffType.ETHEREAL, buff.getBuffType());
		assertEquals(42L, buff.getValue());
		buff.setBuffType(StateModBuffType.STUN);
		buff.setValue(7L);
		assertSame(StateModBuffType.STUN, buff.getBuffType());
		assertEquals(7L, buff.getValue());
		final NonStackingFx fx = new NonStackingFx("key", War3ID.fromString("hfoo"));
		assertEquals("key", fx.getStackingKey());
		assertEquals(War3ID.fromString("hfoo"), fx.getId());
		assertNull(fx.getArt());
		fx.setStackingKey("other");
		fx.setId(War3ID.fromString("hpea"));
		assertEquals("other", fx.getStackingKey());
		assertEquals(War3ID.fromString("hpea"), fx.getId());
	}

	@Test
	public void unitEnumsExposeValuesAndHandleIds() {
		assertEquals(CUnitTypeJass.values().length, CUnitTypeJass.VALUES.length);
		assertEquals(NonStackingStatBuffType.values().length, NonStackingStatBuffType.VALUES.length);
		assertEquals(StateModBuffType.values().length, StateModBuffType.VALUES.length);
		assertEquals(CUnitTypeJass.HERO.ordinal(), CUnitTypeJass.HERO.getHandleId());
		assertEquals(NonStackingStatBuffType.ALLATKPCT.ordinal(), NonStackingStatBuffType.ALLATKPCT.getHandleId());
		assertEquals(StateModBuffType.STUN.ordinal(), StateModBuffType.STUN.getHandleId());
	}
}
