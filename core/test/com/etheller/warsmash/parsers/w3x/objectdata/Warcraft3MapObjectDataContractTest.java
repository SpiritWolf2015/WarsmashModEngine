package com.etheller.warsmash.parsers.w3x.objectdata;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.nio.charset.StandardCharsets;

import com.etheller.warsmash.datasources.MemoryDataSource;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.ObjectData;
import com.etheller.warsmash.units.custom.WTS;
import com.etheller.warsmash.units.manager.MutableObjectData;
import com.etheller.warsmash.units.manager.MutableObjectDataWorldEditorDataType;
import com.etheller.warsmash.util.StringBundle;

import org.junit.jupiter.api.Test;

/** 职责：用内存数据源验证对象数据容器的类型映射与 WTS 载入分派。 */
public class Warcraft3MapObjectDataContractTest {

	private static MutableObjectData data(final MutableObjectDataWorldEditorDataType type) {
		return new MutableObjectData(null, type, new DataTable(StringBundle.EMPTY),
				new DataTable(StringBundle.EMPTY), null);
	}

	private static MemoryDataSource source() {
		final MemoryDataSource source = new MemoryDataSource();
		source.put("war3map.wts", "STRING 1\n{\nHello\n}\n".getBytes(StandardCharsets.UTF_8));
		source.put("war3campaign.wts", "STRING 2\n{\nCampaign\n}\n".getBytes(StandardCharsets.UTF_8));
		return source;
	}

	@Test
	public void constructorMapsEveryEditorTypeToItsOwnData() {
		final MutableObjectData[] all = new MutableObjectData[7];
		final MutableObjectDataWorldEditorDataType[] types = MutableObjectDataWorldEditorDataType.VALUES;
		for (int index = 0; index < types.length; index++) {
			all[index] = data(types[index]);
		}
		final Warcraft3MapObjectData objectData = new Warcraft3MapObjectData(all[0], all[1], all[2], all[3],
				all[4], all[5], all[6], null, WTS.DO_NOTHING);
		assertEquals(7, objectData.getDatas().size());
		for (int index = 0; index < types.length; index++) {
			assertSame(all[index], objectData.getDataByType(types[index]));
		}
		assertSame(all[0], objectData.getUnits());
		assertSame(all[1], objectData.getItems());
		assertSame(all[2], objectData.getDestructibles());
		assertSame(all[3], objectData.getDoodads());
		assertSame(all[4], objectData.getAbilities());
		assertSame(all[5], objectData.getBuffs());
		assertSame(all[6], objectData.getUpgrades());
		assertSame(WTS.DO_NOTHING, objectData.getWts());
	}

	@Test
	public void wtsLoadersDispatchOnPresentFiles() throws Exception {
		final MemoryDataSource present = source();
		final WTS mapWts = Warcraft3MapObjectData.loadWTS(present);
		assertNotNull(mapWts);
		assertEquals("Hello", mapWts.get(1));
		final WTS campaignWts = Warcraft3MapObjectData.loadCampaignWTS(present);
		assertEquals("Campaign", campaignWts.get(2));
		assertEquals("war3map.wts", present.getRequests().get(0));

		final MemoryDataSource absent = new MemoryDataSource();
		assertSame(WTS.DO_NOTHING, Warcraft3MapObjectData.loadWTS(absent));
		assertSame(WTS.DO_NOTHING, Warcraft3MapObjectData.loadCampaignWTS(absent));
		assertSame(WTS.DO_NOTHING, Warcraft3MapRuntimeObjectData.loadWTS(absent));
		assertSame(WTS.DO_NOTHING, Warcraft3MapRuntimeObjectData.loadCampaignWTS(absent));
		assertEquals("Hello", Warcraft3MapRuntimeObjectData.loadWTS(source()).get(1));
		assertEquals("Campaign", Warcraft3MapRuntimeObjectData.loadCampaignWTS(source()).get(2));
	}

	@Test
	public void runtimeConstructorMapsNonNullObjectDataByType() {
		final ObjectData[] all = new ObjectData[7];
		final MutableObjectDataWorldEditorDataType[] types = MutableObjectDataWorldEditorDataType.VALUES;
		for (int index = 0; index < types.length; index++) {
			all[index] = new DataTable(StringBundle.EMPTY);
		}
		final DataTable meta = new DataTable(StringBundle.EMPTY);
		final Warcraft3MapRuntimeObjectData runtime = new Warcraft3MapRuntimeObjectData(all[0], all[1], all[2],
				all[3], all[4], all[5], all[6], meta, WTS.DO_NOTHING);
		assertEquals(7, runtime.getDatas().size());
		for (int index = 0; index < types.length; index++) {
			assertSame(all[index], runtime.getDataByType(types[index]));
		}
		assertSame(all[0], runtime.getUnits());
		assertSame(all[6], runtime.getUpgrades());
		assertSame(meta, runtime.getStandardUpgradeEffectMeta());
		assertSame(WTS.DO_NOTHING, runtime.getWts());
	}
}
