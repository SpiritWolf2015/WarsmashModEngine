package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CDefenseType;

import org.junit.jupiter.api.Test;

/** 职责：用内存 Misc 表验证游戏玩法常量的字段解析、伤害比率与访问器。 */
public class CGameplayConstantsContractTest {

	private static CGameplayConstants constants() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element misc = new Element("Misc", table);
		misc.setField("AttackHalfAngle", "0.5");
		misc.setField("MaxCollisionRadius", "16");
		misc.setField("DecayTime", "10");
		misc.setField("BoneDecayTime", "4");
		misc.setField("Dawn", "6");
		misc.setField("Dusk", "18");
		misc.setField("DamageBonusNormal", "1.0,1.5,2.0");
		misc.setField("HeroFactorXP", "1,2,3");
		misc.setField("NeedHeroXP", "1,2,3");
		misc.setField("GrantHeroXP", "1,2,3");
		misc.setField("GrantNormalXP", "1,2,3");
		table.put("Misc", misc);
		return new CGameplayConstants(table);
	}

	@Test
	public void miscFieldsAreParsedIntoGetters() {
		final CGameplayConstants constants = constants();
		assertEquals(28.6479f, constants.getAttackHalfAngle(), 0.0001f);
		assertEquals(16f, constants.getMaxCollisionRadius(), 0.0001f);
		assertEquals(10f, constants.getDecayTime(), 0.0001f);
		assertEquals(4f, constants.getBoneDecayTime(), 0.0001f);
		assertEquals(6f, constants.getDawnTimeGameHours(), 0.0001f);
		assertEquals(18f, constants.getDuskTimeGameHours(), 0.0001f);
	}

	@Test
	public void damageBonusTableUsesFixedDefaultsAndOverrides() {
		final CGameplayConstants constants = constants();
		assertEquals(1.0f, constants.getDamageRatioAgainst(CAttackType.NORMAL, CDefenseType.SMALL), 0.0001f);
		assertEquals(1.5f, constants.getDamageRatioAgainst(CAttackType.NORMAL, CDefenseType.MEDIUM), 0.0001f);
		assertEquals(2.0f, constants.getDamageRatioAgainst(CAttackType.NORMAL, CDefenseType.LARGE), 0.0001f);
		assertEquals(1.0f, constants.getDamageRatioAgainst(CAttackType.NORMAL, CDefenseType.FORT), 0.0001f);
		assertEquals(1.0f, constants.getDamageRatioAgainst(CAttackType.PIERCE, CDefenseType.SMALL), 0.0001f);
	}
}
