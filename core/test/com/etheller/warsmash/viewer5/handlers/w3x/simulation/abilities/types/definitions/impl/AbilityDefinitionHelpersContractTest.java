package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;

import org.junit.jupiter.api.Test;

/** 职责：用内存 GameObject 验证技能定义静态辅助方法的 ID 解析与目标集合分派。 */
public class AbilityDefinitionHelpersContractTest {

	private static Element data() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element element = new Element("A000", table);
		element.setField("BuffID1", "B000");
		element.setField("EfctID1", "B001");
		element.setField("LightningEffect", "B002");
		element.setField("Targs1", Arrays.asList("air", "ground"));
		element.setField("levels", "1");
		return element;
	}

	@Test
	public void buffEffectAndLightningIdsAreParsedOrFallBackToNone() {
		final Element element = data();
		assertEquals(War3ID.fromString("B000"), AbstractCAbilityTypeDefinition.getBuffId(element, 1));
		assertEquals(War3ID.fromString("B001"), AbstractCAbilityTypeDefinition.getEffectId(element, 1));
		assertEquals(War3ID.fromString("B002"), AbstractCAbilityTypeDefinition.getLightningId(element, 1));
		assertEquals(War3ID.NONE, AbstractCAbilityTypeDefinition.getBuffId(element, 2));
		assertEquals(War3ID.fromString("B000"), AbstractCAbilityTypeDefinition.getBuffId(element, 1, 3));
		assertEquals(War3ID.fromString("B002"), AbstractCAbilityTypeDefinition.getLightningId(element, 1, 4));
	}

	@Test
	public void targetsAllowedParsesListField() {
		final Element element = data();
		assertEquals(2, AbstractCAbilityTypeDefinition.getTargetsAllowed(element, 1).size());
		assertTrue(AbstractCAbilityTypeDefinition.getTargetsAllowed(element, 1).contains(CTargetType.AIR));
		assertTrue(AbstractCAbilityTypeDefinition.getTargetsAllowed(element, 1).contains(CTargetType.GROUND));
	}

	@Test
	public void abilityFieldsKeepDeclaredKeys() {
		assertEquals("code", AbilityFields.CODE);
		assertEquals("DataA", AbilityFields.DATA_A);
		assertEquals("UnitID", AbilityFields.UNIT_ID);
		assertEquals("levels", AbilityFields.LEVELS);
		assertEquals("BuffID", AbilityFields.BUFF);
		assertEquals("EfctID", AbilityFields.EFFECT);
		assertEquals("LightningEffect", AbilityFields.LIGHTNING);
		assertEquals("Rng", AbilityFields.CAST_RANGE);
	}
}
