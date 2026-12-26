package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.FixedObjectData;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util.CBuffBlackArrowMark;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackPreDamageListenerDamageModResult;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.data.CAbilityData;

import org.junit.jupiter.api.Test;

/** 职责：验证 ANbs 击杀召唤的资产字段通路、攻击附带伤害与死亡标记值对象契约。 */
public class BlackArrowSummonContractTest {

	private static CAbilityBlackArrowSummon populatedAbility() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final FixedObjectData objectData = new FixedObjectData(StringBundle.EMPTY);
		final Element element = new Element("ANbs", table);
		element.setField("levels", "3");
		element.setField("code", "ANbs");
		for (int level = 1; level <= 3; level++) {
			element.setField("Targs" + level, Arrays.asList("ground", "air"));
		}
		element.setField("DataA1", "10");
		element.setField("DataB1", "2");
		element.setField("DataC1", "80");
		element.setField("UnitID1", "ndr1");
		element.setField("BuffID1", "BNba");
		element.setField("Dur1", "2");
		objectData.put("ANbs", element);
		final CAbility ability = new CAbilityData(objectData).createAbility(War3ID.fromString("ANbs"), 4716);
		assertTrue(ability instanceof CAbilityBlackArrowSummon);
		return (CAbilityBlackArrowSummon) ability;
	}

	@Test
	public void editorFieldsDriveDamageAndSummonParameters() {
		final CAbilityBlackArrowSummon ability = populatedAbility();
		assertEquals(10f, ability.getBonusDamage());
		assertEquals(2, ability.getSummonCount());
		assertEquals(80f, ability.getSummonDuration());
		assertEquals(War3ID.fromString("ndr1"), ability.getSummonUnitId());
		assertEquals(War3ID.fromString("BNba"), ability.getMarkBuffId());
		assertEquals(War3ID.fromString("BNba"), ability.getSummonedBuffId());
		assertEquals(2f, ability.getDuration());
	}

	@Test
	public void attackListenerAddsEditorBonusDamage() {
		final CUnitAttackPreDamageListenerDamageModResult result =
				new CUnitAttackPreDamageListenerDamageModResult(100f);
		final CBlackArrowAttackListener listener = new CBlackArrowAttackListener(populatedAbility());
		listener.onAttack(null, null, null, null, null, null, result);
		assertEquals(10f, result.getBonusDamage());
		assertEquals(100f, result.computeFinalDamage());
	}

	@Test
	public void markBuffCarriesSummonParametersAndDuration() {
		final CBuffBlackArrowMark mark = new CBuffBlackArrowMark(4717, War3ID.fromString("BNba"), 2f,
				War3ID.fromString("ndr1"), 2, 80f, 3, War3ID.fromString("BNba"));
		assertEquals(War3ID.fromString("ndr1"), mark.getSummonUnitId());
		assertEquals(2, mark.getSummonCount());
		assertEquals(80f, mark.getSummonDuration());
		assertEquals(3, mark.getOwnerPlayerIndex());
		assertEquals(War3ID.fromString("BNba"), mark.getSummonedBuffId());
		assertEquals(2f, mark.getDurationMax());
	}
}
