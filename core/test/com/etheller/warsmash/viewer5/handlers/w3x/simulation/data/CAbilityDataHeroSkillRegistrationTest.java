package com.etheller.warsmash.viewer5.handlers.w3x.simulation.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.FixedObjectData;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityGenericDoNothing;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilitySpell;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.archmage.CAbilitySummonWaterElemental;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.CAbilityType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import org.junit.jupiter.api.Test;

/** 职责：用内存对象数据验证大法师水元素技能的能力类型注册、具名工厂构造与未注册代号对照。 */
public class CAbilityDataHeroSkillRegistrationTest {
	private static final War3ID WATER_ELEMENTAL = War3ID.fromString("AHwe");
	private static final War3ID BLIZZARD = War3ID.fromString("AHbz");
	private static final int HANDLE_ID = 4711;

	private static CAbilityData abilityData() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element element = new Element("AHwe", table);
		element.setField("levels", "3");
		element.setField("code", "AHwe");
		element.setField("Targs1", Arrays.asList("ground", "air"));
		element.setField("UnitID1", "hfoo");
		element.setField("DataA1", "1");
		element.setField("Area1", "100");
		element.setField("BuffID1", "B000");
		final FixedObjectData objectData = new FixedObjectData(StringBundle.EMPTY);
		objectData.put("AHwe", element);
		return new CAbilityData(objectData);
	}

	@Test
	public void registeredHeroSkillResolvesToConstructibleAbilityType() {
		final CAbilityType<?> type = abilityData().getAbilityType(WATER_ELEMENTAL);
		assertNotNull(type);
		assertEquals(WATER_ELEMENTAL, type.getAlias());
		assertEquals(WATER_ELEMENTAL, type.getCode());
		assertEquals(3, type.getLevelCount());
	}

	@Test
	public void registeredHeroSkillCreatesSummonWaterElementalAbility() {
		final CAbility ability = abilityData().createAbility(WATER_ELEMENTAL, HANDLE_ID);
		assertTrue(ability instanceof CAbilitySummonWaterElemental);
		assertEquals(OrderIds.waterelemental, ((CAbilitySummonWaterElemental) ability).getBaseOrderId());
	}

	@Test
	public void namedConstructorReturnsWaterElementalSpell() {
		final CAbilitySpell spell = new CAbilityDataFactorySummonWaterElemental().create(HANDLE_ID, WATER_ELEMENTAL);
		assertTrue(spell instanceof CAbilitySummonWaterElemental);
		assertEquals(OrderIds.waterelemental, ((CAbilitySummonWaterElemental) spell).getBaseOrderId());
	}

	@Test
	public void unregisteredHeroSkillStaysEmpty() {
		final CAbilityData data = abilityData();
		assertNull(data.getAbilityType(BLIZZARD));
		assertTrue(data.createAbility(BLIZZARD, HANDLE_ID) instanceof CAbilityGenericDoNothing);
	}
}
