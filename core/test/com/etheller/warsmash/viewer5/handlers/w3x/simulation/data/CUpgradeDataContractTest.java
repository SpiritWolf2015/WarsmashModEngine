package com.etheller.warsmash.viewer5.handlers.w3x.simulation.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUpgradeType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CUpgradeClass;

import org.junit.jupiter.api.Test;

/** 职责：用内存升级表验证升级类型装配、效果分派、等级数据与缓存复用。 */
public class CUpgradeDataContractTest {

	private static CUpgradeData data(final DataTable table) {
		return new CUpgradeData(null, table, new DataTable(StringBundle.EMPTY));
	}

	private static Element upgrade(final DataTable table) {
		final Element element = new Element("R000", table);
		element.setField("effect1", "ratd");
		element.setField("base1", "1");
		element.setField("mod1", "2");
		element.setField("effect2", "rhpx");
		element.setField("base2", "10");
		element.setField("mod2", "20");
		element.setField("effect3", "rlev");
		element.setField("base3", "1");
		element.setField("mod3", "2");
		element.setField("code3", "A000");
		element.setField("effect4", "unknown");
		element.setField("class", "armor");
		element.setField("maxlevel", "1");
		element.setField("goldbase", "100");
		element.setField("goldmod", "50");
		element.setField("lumberbase", "20");
		element.setField("lumbermod", "10");
		element.setField("timebase", "5");
		element.setField("timemod", "2");
		element.setField("race", "human");
		element.setField("global", "1");
		element.setField("inherit", "1");
		element.setField("Name", "Iron Plating");
		element.setField("Requires", "");
		table.put("R000", element);
		return element;
	}

	@Test
	public void missingUpgradeReturnsNull() {
		assertNull(data(new DataTable(StringBundle.EMPTY)).getType(War3ID.fromString("R000")));
	}

	@Test
	public void upgradeEffectsAndFieldsAreAssembledFromTable() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		upgrade(table);
		final CUpgradeType type = data(table).getType(War3ID.fromString("R000"));
		assertNotNull(type);
		assertEquals(War3ID.fromString("R000"), type.getTypeId());
		assertEquals(3, type.getUpgradeEffects().size());
		assertSame(CUpgradeClass.ARMOR, type.getUpgradeClass());
		assertEquals(100, type.getGoldBase());
		assertEquals(50, type.getGoldIncrement());
		assertEquals(20, type.getLumberBase());
		assertEquals(10, type.getLumberIncrement());
		assertEquals(1, type.getLevelCount());
		assertSame(CUnitRace.HUMAN, type.getUnitRace());
		assertEquals(true, type.isAppliesToAllUnits());
		assertEquals(true, type.isTransferWithUnitOwnership());
		assertNotNull(type.getLevel(0));
	}

	@Test
	public void upgradeTypeInstanceIsCached() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		upgrade(table);
		final CUpgradeData data = data(table);
		assertSame(data.getType(War3ID.fromString("R000")), data.getType(War3ID.fromString("R000")));
	}

	@Test
	public void raceParsingFallsBackToOther() {
		assertSame(CUnitRace.ORC, CUnitRace.parseRace("orc"));
		assertSame(CUnitRace.OTHER, CUnitRace.parseRace("notARace"));
		assertEquals(9, CUnitRace.values().length);
	}
}
