package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.CAbilityType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import org.junit.jupiter.api.Test;

/** 职责：用内存 GameObject 批量验证 39 个能力定义空壳的创建入口、别名、代码与等级数据。 */
public class AbilityDefinitionShellsContractTest {

	private static final War3ID ALIAS = War3ID.fromString("A000");

	private static Element element() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element element = new Element("A000", table);
		element.setField("levels", "1");
		element.setField("code", "A000");
		element.setField("Targs1", Arrays.asList("ground", "air"));
		element.setField("BuffID1", "B000");
		element.setField("EfctID1", "B001");
		element.setField("UnitID1", "hfoo");
		element.setField("DataA1", "100");
		element.setField("DataB1", "200");
		element.setField("DataC1", "300");
		element.setField("Rng1", "400");
		element.setField("Area1", "500");
		element.setField("Dur1", "600");
		element.setField("HeroDur1", "700");
		element.setField("Cost1", "800");
		element.setField("Cool1", "900");
		element.setField("Cast1", "1000");
		return element;
	}

	private static void assertEmptyLevelType(final CAbilityType<?> type) {
		assertNotNull(type);
		assertEquals(ALIAS, type.getAlias());
		assertEquals(War3ID.fromString("A000"), type.getCode());
		assertEquals(1, type.getLevelCount());
	}

	private static void assertType(final CAbilityType<?> type) {
		assertEmptyLevelType(type);
		assertTrue(type.getTargetsAllowed(0).contains(CTargetType.GROUND));
		assertTrue(type.getTargetsAllowed(0).contains(CTargetType.AIR));
	}

	@Test
	public void harvestAndEconomicDefinitionsCreateAbilityTypes() {
		final Element data = element();
		assertType(new CAbilityTypeDefinitionAcolyteHarvest().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionHarvest().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionHarvestLumber().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionWispHarvest().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionBlight().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionBlightedGoldMine().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionGoldMine().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionGoldMineOverlayed().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionHumanRepair().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionRepair().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionReturnResources().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionRoot().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionInventory().createAbilityType(ALIAS, data));
	}

	@Test
	public void cargoAndItemDefinitionsCreateAbilityTypes() {
		final Element data = element();
		assertType(new CAbilityTypeDefinitionCargoHold().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionCargoHoldBurrow().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionCargoHoldEntangledMine().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionLoad().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionDrop().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionItemAttackBonus().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionItemDefenseBonus().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionItemHeal().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionItemLifeBonus().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionItemManaRegain().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionItemPermanentStatGain().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionItemStatBonus().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionNeutralBuilding().createAbilityType(ALIAS, data));
	}

	@Test
	public void spellAndShopDefinitionsCreateAbilityTypes() {
		final Element data = element();
		assertType(new CAbilityTypeDefinitionCarrionSwarmDummy().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionChannelTest().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionColdArrows().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionCoupleInstant().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionImmolation().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionInvulnerable().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionPhoenixFire().createAbilityType(ALIAS, data));
		assertEmptyLevelType(new CAbilityTypeDefinitionRally().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionShopPurchaseItem().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionShopSharing().createAbilityType(ALIAS, data));
		assertType(new CAbilityTypeDefinitionStandDown().createAbilityType(ALIAS, data));
		final CAbilityType<?> spellBase = new CAbilityTypeDefinitionSpellBase(new FixedAbilityConstructor())
				.createAbilityType(ALIAS, data);
		assertEmptyLevelType(spellBase);
	}
}
