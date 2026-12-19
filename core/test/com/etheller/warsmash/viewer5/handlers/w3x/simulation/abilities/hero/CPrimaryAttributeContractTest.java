package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.hero;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

/** 职责：验证英雄主属性字符串解析的全分派与默认值。 */
public class CPrimaryAttributeContractTest {

	@Test
	public void parsePrimaryAttributeDispatchesEveryDeclaredAbbreviation() {
		assertSame(CPrimaryAttribute.STRENGTH, CPrimaryAttribute.parsePrimaryAttribute(null));
		assertSame(CPrimaryAttribute.STRENGTH, CPrimaryAttribute.parsePrimaryAttribute("str"));
		assertSame(CPrimaryAttribute.STRENGTH, CPrimaryAttribute.parsePrimaryAttribute("STR"));
		assertSame(CPrimaryAttribute.INTELLIGENCE, CPrimaryAttribute.parsePrimaryAttribute("int"));
		assertSame(CPrimaryAttribute.INTELLIGENCE, CPrimaryAttribute.parsePrimaryAttribute("INT"));
		assertSame(CPrimaryAttribute.AGILITY, CPrimaryAttribute.parsePrimaryAttribute("agi"));
		assertSame(CPrimaryAttribute.AGILITY, CPrimaryAttribute.parsePrimaryAttribute("AgI"));
		assertSame(CPrimaryAttribute.STRENGTH, CPrimaryAttribute.parsePrimaryAttribute("unknown"));
		assertSame(CPrimaryAttribute.STRENGTH, CPrimaryAttribute.parsePrimaryAttribute(""));
		assertEquals(3, CPrimaryAttribute.values().length);
		assertSame(CPrimaryAttribute.AGILITY, CPrimaryAttribute.valueOf("AGILITY"));
	}
}
