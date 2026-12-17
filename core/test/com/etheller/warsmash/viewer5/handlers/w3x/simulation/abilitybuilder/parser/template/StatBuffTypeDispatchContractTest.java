package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.template;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.NonStackingStatBuffType;

import org.junit.jupiter.api.Test;

/** 职责：用固定枚举与布尔组合验证增益类型到不可叠加类型的分派结果与失败原因。 */
public class StatBuffTypeDispatchContractTest {

	@Test
	public void toNonStackingStatBuffTypeDispatchesEveryEnumValue() {
		assertEquals(NonStackingStatBuffType.DEFPCT, StatBuffType.DEF.toNonStackingStatBuffType(true));
		assertEquals(NonStackingStatBuffType.DEF, StatBuffType.DEF.toNonStackingStatBuffType(false));
		assertEquals(NonStackingStatBuffType.HPGENPCT, StatBuffType.HPGEN.toNonStackingStatBuffType(true));
		assertEquals(NonStackingStatBuffType.HPGEN, StatBuffType.HPGEN.toNonStackingStatBuffType(false));
		assertEquals(NonStackingStatBuffType.MAXHPGENPCT, StatBuffType.MAXHPGEN.toNonStackingStatBuffType(true));
		assertEquals(NonStackingStatBuffType.HPGEN, StatBuffType.MAXHPGEN.toNonStackingStatBuffType(false));
		assertEquals(NonStackingStatBuffType.MAXMPGENPCT, StatBuffType.MAXMPGEN.toNonStackingStatBuffType(true));
		assertEquals(NonStackingStatBuffType.MPGEN, StatBuffType.MAXMPGEN.toNonStackingStatBuffType(false));
		assertEquals(NonStackingStatBuffType.MPGENPCT, StatBuffType.MPGEN.toNonStackingStatBuffType(true));
		assertEquals(NonStackingStatBuffType.MPGEN, StatBuffType.MPGEN.toNonStackingStatBuffType(false));
		assertEquals(NonStackingStatBuffType.MAXHPPCT, StatBuffType.MAXHP.toNonStackingStatBuffType(true));
		assertEquals(NonStackingStatBuffType.MAXHP, StatBuffType.MAXHP.toNonStackingStatBuffType(false));
		assertEquals(NonStackingStatBuffType.MAXMPPCT, StatBuffType.MAXMP.toNonStackingStatBuffType(true));
		assertEquals(NonStackingStatBuffType.MAXMP, StatBuffType.MAXMP.toNonStackingStatBuffType(false));
		assertEquals(NonStackingStatBuffType.MVSPDPCT, StatBuffType.MVSPD.toNonStackingStatBuffType(true));
		assertEquals(NonStackingStatBuffType.MVSPD, StatBuffType.MVSPD.toNonStackingStatBuffType(false));
		assertEquals(NonStackingStatBuffType.THORNSPCT, StatBuffType.THORNS.toNonStackingStatBuffType(true));
		assertEquals(NonStackingStatBuffType.THORNS, StatBuffType.THORNS.toNonStackingStatBuffType(false));
		assertEquals(NonStackingStatBuffType.ATKSPD, StatBuffType.ATKSPD.toNonStackingStatBuffType(true));
		assertEquals(NonStackingStatBuffType.ATKSPD, StatBuffType.ATKSPD.toNonStackingStatBuffType(false));
		assertEquals(NonStackingStatBuffType.HPSTEAL, StatBuffType.HPSTEAL.toNonStackingStatBuffType(true));
		assertEquals(NonStackingStatBuffType.HPSTEAL, StatBuffType.HPSTEAL.toNonStackingStatBuffType(false));
		assertNull(StatBuffType.ATK.toNonStackingStatBuffType(true));
		assertNull(StatBuffType.ATK.toNonStackingStatBuffType(false));
	}

	@Test
	public void toAtkNonStackingStatBuffTypeDispatchesFlagCombinations() {
		assertEquals(NonStackingStatBuffType.ALLATKPCT,
				StatBuffType.ATK.toAtkNonStackingStatBuffType(true, true, true));
		assertEquals(NonStackingStatBuffType.MELEEATKPCT,
				StatBuffType.ATK.toAtkNonStackingStatBuffType(true, true, false));
		assertEquals(NonStackingStatBuffType.RNGDATKPCT,
				StatBuffType.ATK.toAtkNonStackingStatBuffType(true, false, true));
		assertNull(StatBuffType.ATK.toAtkNonStackingStatBuffType(true, false, false));
		assertEquals(NonStackingStatBuffType.ALLATK,
				StatBuffType.ATK.toAtkNonStackingStatBuffType(false, true, true));
		assertEquals(NonStackingStatBuffType.MELEEATK,
				StatBuffType.ATK.toAtkNonStackingStatBuffType(false, true, false));
		assertEquals(NonStackingStatBuffType.RNGDATK,
				StatBuffType.ATK.toAtkNonStackingStatBuffType(false, false, true));
		assertNull(StatBuffType.ATK.toAtkNonStackingStatBuffType(false, false, false));
		assertNull(StatBuffType.DEF.toAtkNonStackingStatBuffType(false, true, true));
	}
}
