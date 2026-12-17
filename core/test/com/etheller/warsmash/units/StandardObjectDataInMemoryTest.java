package com.etheller.warsmash.units;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.datasources.MemoryDataSource;
import com.etheller.warsmash.util.WorldEditStrings;

import org.junit.jupiter.api.Test;

/** 职责：用内存数据源与固定 TXT/SLK 载荷验证标准对象数据的装配、本地化字符串与对象字段往返。 */
public class StandardObjectDataInMemoryTest {

	private static final String SLK = "ID;PWXL;N;E\n" + "P;PGeneral\n" + "F;P0;DG0G8\n" + "B;Y3;X2;\n"
			+ "C;Y1;X1;K\"unitID\"\n" + "C;Y1;X2;K\"Name\"\n" + "C;Y2;X1;K\"hfoo\"\n"
			+ "C;Y2;X2;K\"Footman\"\n" + "E\n";

	private static final String TXT = "[hfoo]\nName=Footman\n";

	private static byte[] bytes(final String text) {
		return text.getBytes(StandardCharsets.UTF_8);
	}

	private static MemoryDataSource source() {
		final MemoryDataSource source = new MemoryDataSource();
		source.put("UI\\WorldEditGameStrings.txt", bytes("WESTRING_FOOTMAN=Footman\n"));
		source.put("UI\\WorldEditStrings.txt", bytes("WESTRING_FOOTMAN=Footman\n"));
		final List<String> unitTxt = new ArrayList<>();
		unitTxt.add("Units\\CampaignUnitFunc.txt");
		unitTxt.add("Units\\CampaignUnitStrings.txt");
		unitTxt.add("Units\\HumanUnitFunc.txt");
		unitTxt.add("Units\\HumanUnitStrings.txt");
		unitTxt.add("Units\\NeutralUnitFunc.txt");
		unitTxt.add("Units\\NeutralUnitStrings.txt");
		unitTxt.add("Units\\NightElfUnitFunc.txt");
		unitTxt.add("Units\\NightElfUnitStrings.txt");
		unitTxt.add("Units\\OrcUnitFunc.txt");
		unitTxt.add("Units\\OrcUnitStrings.txt");
		unitTxt.add("Units\\UndeadUnitFunc.txt");
		unitTxt.add("Units\\UndeadUnitStrings.txt");
		unitTxt.add("Units\\UnitSkin.txt");
		unitTxt.add("Units\\UnitWeaponsFunc.txt");
		unitTxt.add("Units\\UnitWeaponsSkin.txt");
		for (final String path : unitTxt) {
			source.put(path, bytes(TXT));
		}
		final List<String> unitSlk = new ArrayList<>();
		unitSlk.add("Units\\UnitAbilities.slk");
		unitSlk.add("Units\\UnitBalance.slk");
		unitSlk.add("Units\\UnitData.slk");
		unitSlk.add("Units\\UnitUI.slk");
		unitSlk.add("Units\\UnitWeapons.slk");
		for (final String path : unitSlk) {
			source.put(path, bytes(SLK));
		}
		source.put("Units\\ItemFunc.txt", bytes(TXT));
		source.put("Units\\ItemStrings.txt", bytes(TXT));
		source.put("Units\\ItemSkin.txt", bytes(TXT));
		source.put("Units\\ItemData.slk", bytes(SLK));
		source.put("Units\\DestructableData.slk", bytes(SLK));
		source.put("Units\\DestructableSkin.txt", bytes(TXT));
		source.put("Doodads\\Doodads.slk", bytes(SLK));
		source.put("Doodads\\DoodadSkins.txt", bytes(TXT));
		source.put("Units\\UnitMetaData.slk", bytes(SLK));
		source.put("Units\\DestructableMetaData.slk", bytes(SLK));
		source.put("Doodads\\DoodadMetaData.slk", bytes(SLK));
		return source;
	}

	@Test
	public void worldEditStringsResolveKeysAndCaseSensitiveFallback() {
		final WorldEditStrings strings = new WorldEditStrings(source());
		assertEquals("Footman", strings.getString("WESTRING_FOOTMAN"));
		assertEquals("Footman", strings.getStringCaseSensitive("WESTRING_FOOTMAN"));
		assertEquals("UNKNOWN", strings.getString("UNKNOWN"));
	}

	@Test
	public void standardUnitsAssembleTablesAndObjectFields() {
		final StandardObjectData data = new StandardObjectData(source());
		final WarcraftData units = data.getStandardUnits();
		assertEquals(6, units.getTables().size());
		assertNotNull(units.getTable("Profile"));
		assertNotNull(units.getTable("UnitData"));
		assertEquals("Footman", units.get("hfoo").getField("Name"));
		assertTrue(units.keySet().contains("hfoo"));
		assertEquals("Footman", units.getLocalizedString("WESTRING_FOOTMAN"));
	}

	@Test
	public void otherStandardDataVariantsAssembleTables() {
		final StandardObjectData data = new StandardObjectData(source());
		assertEquals(2, data.getStandardItems().getTables().size());
		assertEquals(1, data.getStandardDestructables().getTables().size());
		assertEquals(1, data.getStandardDoodads().getTables().size());
		assertEquals("Footman", data.getStandardUnitMeta().get("hfoo").getField("Name"));
		assertEquals("Footman", data.getStandardDestructableMeta().get("hfoo").getField("Name"));
		assertEquals("Footman", data.getStandardDoodadMeta().get("hfoo").getField("Name"));
	}

	@Test
	public void warcraftObjectFieldWritesReachNamedTable() {
		final WarcraftData units = new StandardObjectData(source()).getStandardUnits();
		final WarcraftObject object = new WarcraftObject("hfoo", units);
		assertEquals("Footman", object.getField("Name"));
		object.setField("Name", "Peasant");
		assertEquals("Peasant", object.getField("Name"));
		object.setField("UnitBalance", "Goldcost", "135", -1);
		assertEquals("135", object.getField("Goldcost"));
		object.setField("Goldcost", "200", 0);
		assertEquals("200", object.getField("Goldcost"));
		assertEquals(200, object.getFieldValue("Goldcost"));
	}
}
