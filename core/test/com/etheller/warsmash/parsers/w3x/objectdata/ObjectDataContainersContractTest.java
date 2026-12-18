package com.etheller.warsmash.parsers.w3x.objectdata;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;

import com.etheller.warsmash.datasources.MemoryDataSource;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.custom.WTS;
import com.etheller.warsmash.units.custom.WTSFile;
import com.etheller.warsmash.units.custom.War3ObjectDataChangeset;
import com.etheller.warsmash.units.manager.MutableObjectData;
import com.etheller.warsmash.units.manager.MutableObjectDataWorldEditorDataType;
import com.etheller.warsmash.util.StringBundle;

import org.junit.jupiter.api.Test;

/** 职责：用内存表与内存数据源验证两套对象数据容器的类型映射、访问器与 WTS 加载分支。 */
public class ObjectDataContainersContractTest {

	private static MutableObjectData mutable(final MutableObjectDataWorldEditorDataType type) {
		return new MutableObjectData(null, type, new DataTable(StringBundle.EMPTY),
				new DataTable(StringBundle.EMPTY), new War3ObjectDataChangeset());
	}

	private static DataTable table() {
		return new DataTable(StringBundle.EMPTY);
	}

	@Test
	public void mutableContainerMapsEveryEditorDataType() {
		final MutableObjectData units = mutable(MutableObjectDataWorldEditorDataType.UNITS);
		final MutableObjectData items = mutable(MutableObjectDataWorldEditorDataType.ITEM);
		final MutableObjectData destructibles = mutable(MutableObjectDataWorldEditorDataType.DESTRUCTIBLES);
		final MutableObjectData doodads = mutable(MutableObjectDataWorldEditorDataType.DOODADS);
		final MutableObjectData abilities = mutable(MutableObjectDataWorldEditorDataType.ABILITIES);
		final MutableObjectData buffs = mutable(MutableObjectDataWorldEditorDataType.BUFFS_EFFECTS);
		final MutableObjectData upgrades = mutable(MutableObjectDataWorldEditorDataType.UPGRADES);
		final DataTable meta = table();
		final Warcraft3MapObjectData container = new Warcraft3MapObjectData(units, items, destructibles,
				doodads, abilities, buffs, upgrades, meta, WTS.DO_NOTHING);
		assertEquals(7, container.getDatas().size());
		assertSame(units, container.getUnits());
		assertSame(items, container.getItems());
		assertSame(destructibles, container.getDestructibles());
		assertSame(doodads, container.getDoodads());
		assertSame(abilities, container.getAbilities());
		assertSame(buffs, container.getBuffs());
		assertSame(upgrades, container.getUpgrades());
		assertSame(meta, container.getStandardUpgradeEffectMeta());
		assertSame(WTS.DO_NOTHING, container.getWts());
		for (final MutableObjectDataWorldEditorDataType type : MutableObjectDataWorldEditorDataType.values()) {
			assertNotNull(container.getDataByType(type));
		}
	}

	@Test
	public void runtimeContainerMapsEveryEditorDataType() {
		final DataTable units = table();
		final DataTable items = table();
		final DataTable destructibles = table();
		final DataTable doodads = table();
		final DataTable abilities = table();
		final DataTable buffs = table();
		final DataTable upgrades = table();
		final DataTable meta = table();
		final Warcraft3MapRuntimeObjectData container = new Warcraft3MapRuntimeObjectData(units, items,
				destructibles, doodads, abilities, buffs, upgrades, meta, WTS.DO_NOTHING);
		assertEquals(7, container.getDatas().size());
		assertSame(units, container.getUnits());
		assertSame(items, container.getItems());
		assertSame(destructibles, container.getDestructibles());
		assertSame(doodads, container.getDoodads());
		assertSame(abilities, container.getAbilities());
		assertSame(buffs, container.getBuffs());
		assertSame(upgrades, container.getUpgrades());
		assertSame(meta, container.getStandardUpgradeEffectMeta());
		assertSame(WTS.DO_NOTHING, container.getWts());
		for (final MutableObjectDataWorldEditorDataType type : MutableObjectDataWorldEditorDataType.values()) {
			assertNotNull(container.getDataByType(type));
		}
	}

	@Test
	public void wtsLoadingUsesInMemoryDataSourcePresence() throws Exception {
		final MemoryDataSource source = new MemoryDataSource();
		assertSame(WTS.DO_NOTHING, Warcraft3MapObjectData.loadWTS(source));
		assertSame(WTS.DO_NOTHING, Warcraft3MapObjectData.loadCampaignWTS(source));
		assertSame(WTS.DO_NOTHING, Warcraft3MapRuntimeObjectData.loadWTS(source));
		assertSame(WTS.DO_NOTHING, Warcraft3MapRuntimeObjectData.loadCampaignWTS(source));
		assertTrue(source.getRequests().contains("war3map.wts"));
		assertTrue(source.getRequests().contains("war3campaign.wts"));
		final String wtsText = "STRING 1\n{\nFootman\n}\nSTRING 2\n{\nKnight\n}\n";
		source.put("war3map.wts", wtsText.getBytes(StandardCharsets.UTF_8));
		source.put("war3campaign.wts", wtsText.getBytes(StandardCharsets.UTF_8));
		final WTS mapWts = Warcraft3MapObjectData.loadWTS(source);
		final WTS campaignWts = Warcraft3MapRuntimeObjectData.loadCampaignWTS(source);
		assertTrue(mapWts instanceof WTSFile);
		assertEquals("Footman", mapWts.get(1));
		assertEquals("Knight", campaignWts.get(2));
		assertNull(mapWts.get(99));
	}
}
