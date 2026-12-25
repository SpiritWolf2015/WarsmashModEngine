package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.util.Arrays;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.FixedObjectData;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.CAbilityType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.impl.CAbilityTypeColdArrowsLevelData;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.data.CAbilityData;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;

import org.junit.jupiter.api.Test;

/** 职责：验证自动施法箭的等级数据读取、数值往返与命令卡开关切换契约。 */
public class AutocastArrowContractTest {

	@Test
	public void levelDataReadsDamageAndManaCostFromEditorFields() throws Exception {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final FixedObjectData objectData = new FixedObjectData(StringBundle.EMPTY);
		final Element element = new Element("AHca", table);
		element.setField("levels", "3");
		element.setField("code", "AHca");
		for (int level = 1; level <= 3; level++) {
			element.setField("Targs" + level, Arrays.asList("ground", "air"));
		}
		element.setField("DataA1", "25");
		element.setField("Cost1", "10");
		objectData.put("AHca", element);
		final CAbilityType<?> type = new CAbilityData(objectData).getAbilityType(War3ID.fromString("AHca"));
		assertTrue(type instanceof com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.impl.CAbilityTypeColdArrows);
		assertEquals(War3ID.fromString("AHca"), type.getAlias());
		assertEquals(3, type.getLevelCount());
		final Method accessor = CAbilityType.class.getDeclaredMethod("getLevelData", int.class);
		accessor.setAccessible(true);
		final CAbilityTypeColdArrowsLevelData first = (CAbilityTypeColdArrowsLevelData) accessor.invoke(type, 0);
		assertEquals(25f, first.getDamage());
		assertEquals(10, first.getManaCost());
	}

	@Test
	public void arrowDataRoundTripsAndAutocastToggles() {
		final CAbilityColdArrows ability = new CAbilityColdArrows(War3ID.fromString("AHca"),
				War3ID.fromString("AHca"), 4711);
		assertEquals(0f, ability.getArrowDamage());
		assertEquals(0, ability.getArrowManaCost());
		ability.setArrowData(25f, 10);
		assertEquals(25f, ability.getArrowDamage());
		assertEquals(10, ability.getArrowManaCost());
		assertFalse(ability.isAutoCastActive());
		assertFalse(ability.checkBeforeQueue(null, null, OrderIds.coldarrows, null));
		assertTrue(ability.isAutoCastActive());
		ability.checkBeforeQueue(null, null, OrderIds.uncoldarrows, null);
		assertFalse(ability.isAutoCastActive());
		assertTrue(ability.checkBeforeQueue(null, null, OrderIds.coldarrowstarg, null));
	}
}
