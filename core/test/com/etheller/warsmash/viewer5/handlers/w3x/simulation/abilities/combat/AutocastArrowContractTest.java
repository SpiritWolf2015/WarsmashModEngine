package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.util.Arrays;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.FixedObjectData;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.CAbilityType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.impl.CAbilityTypeColdArrows;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.impl.CAbilityTypeColdArrowsLevelData;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.replacement.CUnitAttackReplacementEffect;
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
		assertTrue(type instanceof CAbilityTypeColdArrows);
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
				War3ID.fromString("AHca"), 4711, OrderIds.coldarrows, OrderIds.uncoldarrows,
				OrderIds.coldarrowstarg);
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
	@Test
	public void generalizedOrderIdsDriveOtherArrowCodes() {
		final CAbilityColdArrows searing = new CAbilityColdArrows(War3ID.fromString("AHfa"),
				War3ID.fromString("AHfa"), 4712, OrderIds.flamingarrows, OrderIds.unflamingarrows,
				OrderIds.flamingarrowstarg);
		assertFalse(searing.isAutoCastActive());
		assertFalse(searing.checkBeforeQueue(null, null, OrderIds.flamingarrows, null));
		assertTrue(searing.isAutoCastActive());
		assertTrue(searing.checkBeforeQueue(null, null, OrderIds.coldarrows, null));
		assertTrue(searing.isAutoCastActive());
		final CAbilityColdArrows poison = new CAbilityColdArrows(War3ID.fromString("AEpa"),
				War3ID.fromString("AEpa"), 4713, OrderIds.poisonarrows, OrderIds.unpoisonarrows,
				OrderIds.poisonarrowstarg);
		assertFalse(poison.checkBeforeQueue(null, null, OrderIds.poisonarrows, null));
		assertTrue(poison.isAutoCastActive());
		final CAbilityColdArrows black = new CAbilityColdArrows(War3ID.fromString("ANba"),
				War3ID.fromString("ANba"), 4714, OrderIds.blackarrowon, OrderIds.blackarrowoff,
				OrderIds.blackarrow);
		assertFalse(black.checkBeforeQueue(null, null, OrderIds.blackarrowon, null));
		assertTrue(black.isAutoCastActive());
		assertTrue(black.checkBeforeQueue(null, null, OrderIds.poisonarrows, null));
		assertTrue(black.isAutoCastActive());
	}
	@Test
	public void abilityFuncProjectileFieldsDriveAttackReplacement() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final FixedObjectData objectData = new FixedObjectData(StringBundle.EMPTY);
		final Element element = new Element("AHca", table);
		element.setField("levels", "3");
		element.setField("code", "AHca");
		for (int level = 1; level <= 3; level++) {
			element.setField("Targs" + level, Arrays.asList("ground", "air"));
		}
		element.setField("Missileart", "Abilities\\Weapons\\ColdArrow\\ColdArrowMissile.mdl");
		element.setField("Missilearc", "0.15");
		element.setField("Missilespeed", "1500");
		element.setField("MissileHoming", "0");
		objectData.put("AHca", element);
		final CAbilityType<?> type = new CAbilityData(objectData).getAbilityType(War3ID.fromString("AHca"));
		final CAbility ability = type.createAbility(4715);
		assertTrue(ability instanceof CAbilityColdArrows);
		final CUnitAttackReplacementEffect replacement = ((CAbilityColdArrows) ability).getAttackReplacement();
		assertEquals("Abilities\\Weapons\\ColdArrow\\ColdArrowMissile.mdl", replacement.getProjectileArt());
		assertEquals(0.15f, replacement.getProjectileArc());
		assertEquals(1500, replacement.getProjectileSpeed());
		assertFalse(replacement.isProjectileHomingEnabled());
		assertNull(replacement.getPreDamageListeners());
	}

	@Test
	public void generalizedArrowCodesResolveToTheirDefinition() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final FixedObjectData objectData = new FixedObjectData(StringBundle.EMPTY);
		for (final String code : new String[] { "AHfa", "AEpa", "ANba" }) {
			final Element element = new Element(code, table);
			element.setField("levels", "3");
			element.setField("code", code);
			for (int level = 1; level <= 3; level++) {
				element.setField("Targs" + level, Arrays.asList("ground", "air"));
			}
			element.setField("DataA1", "25");
			element.setField("Cost1", "10");
			objectData.put(code, element);
		}
		final CAbilityData data = new CAbilityData(objectData);
		assertTrue(data.getAbilityType(War3ID.fromString("AHfa")) instanceof CAbilityTypeColdArrows);
		assertTrue(data.getAbilityType(War3ID.fromString("AEpa")) instanceof CAbilityTypeColdArrows);
		assertTrue(data.getAbilityType(War3ID.fromString("ANba")) instanceof CAbilityTypeColdArrows);
	}
}
