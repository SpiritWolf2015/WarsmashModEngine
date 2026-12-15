package com.etheller.warsmash.parsers.w3x.objectdata;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.custom.WTS;
import com.etheller.warsmash.units.manager.MutableObjectDataWorldEditorDataType;
import com.etheller.warsmash.util.StringBundle;

import org.junit.jupiter.api.Test;

/** 职责：验证运行时对象数据容器在空输入下的集合初值、类型映射与访问器。 */
public class Warcraft3MapRuntimeObjectDataTest {

	@Test
	public void nullInputsKeepEmptyDataLists() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Warcraft3MapRuntimeObjectData data = new Warcraft3MapRuntimeObjectData(null, null, null, null, null,
				null, null, table, WTS.DO_NOTHING);
		assertNotNull(data.getDatas());
		assertEquals(7, data.getDatas().size());
		assertNull(data.getUnits());
		assertNull(data.getItems());
		assertNull(data.getDestructibles());
		assertNull(data.getDoodads());
		assertNull(data.getAbilities());
		assertNull(data.getBuffs());
		assertNull(data.getUpgrades());
		assertSame(table, data.getStandardUpgradeEffectMeta());
		assertSame(WTS.DO_NOTHING, data.getWts());
	}

	@Test
	public void typeLookupMatchesAccessorForEveryEnumValue() {
		final Warcraft3MapRuntimeObjectData data = new Warcraft3MapRuntimeObjectData(null, null, null, null, null,
				null, null, null, null);
		assertNull(data.getDataByType(MutableObjectDataWorldEditorDataType.UNITS));
		assertNull(data.getDataByType(MutableObjectDataWorldEditorDataType.ITEM));
		assertNull(data.getDataByType(MutableObjectDataWorldEditorDataType.DESTRUCTIBLES));
		assertNull(data.getDataByType(MutableObjectDataWorldEditorDataType.DOODADS));
		assertNull(data.getDataByType(MutableObjectDataWorldEditorDataType.ABILITIES));
		assertNull(data.getDataByType(MutableObjectDataWorldEditorDataType.BUFFS_EFFECTS));
		assertNull(data.getDataByType(MutableObjectDataWorldEditorDataType.UPGRADES));
		assertEquals(7, MutableObjectDataWorldEditorDataType.values().length);
	}
}
