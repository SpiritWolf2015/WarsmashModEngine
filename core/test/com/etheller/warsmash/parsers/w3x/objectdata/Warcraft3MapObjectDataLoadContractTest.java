package com.etheller.warsmash.parsers.w3x.objectdata;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.datasources.MemoryDataSource;
import com.etheller.warsmash.units.custom.WTS;

import org.junit.jupiter.api.Test;

/** 职责：用内存数据源与固定 TXT/SYLK 载荷验证对象数据容器两个 load 入口的完整装配与请求路径。 */
public class Warcraft3MapObjectDataLoadContractTest {

	private static final String SLK = "ID;PWXL;N;E\n" + "P;PGeneral\n" + "F;P0;DG0G8\n" + "B;Y3;X2;\n"
			+ "C;Y1;X1;K\"unitID\"\n" + "C;Y1;X2;K\"Name\"\n" + "C;Y2;X1;K\"hfoo\"\n"
			+ "C;Y2;X2;K\"Footman\"\n" + "E\n";

	private static final String TXT = "[hfoo]\nName=Footman\n";

	private static byte[] bytes(final String text) {
		return text.getBytes(StandardCharsets.UTF_8);
	}

	private static void add(final MemoryDataSource source, final List<String> txt, final List<String> slk) {
		for (final String path : txt) {
			source.put(path, bytes(TXT));
		}
		for (final String path : slk) {
			source.put(path, bytes(SLK));
		}
	}

	private static MemoryDataSource source() {
		final MemoryDataSource source = new MemoryDataSource();
		source.put("UI\\WorldEditGameStrings.txt", bytes("WESTRING_FOOTMAN=Footman\n"));
		source.put("war3map.wts", bytes("STRING 1\n{\nHello\n}\n"));
		source.put("war3campaign.wts", bytes("STRING 2\n{\nCampaign\n}\n"));
		final List<String> txt = new ArrayList<>();
		final List<String> groups = new ArrayList<>();
		groups.add("CampaignUnit");
		groups.add("HumanUnit");
		groups.add("NeutralUnit");
		groups.add("NightElfUnit");
		groups.add("OrcUnit");
		groups.add("UndeadUnit");
		groups.add("CampaignAbility");
		groups.add("CommonAbility");
		groups.add("HumanAbility");
		groups.add("NeutralAbility");
		groups.add("NightElfAbility");
		groups.add("OrcAbility");
		groups.add("UndeadAbility");
		groups.add("ItemAbility");
		groups.add("CampaignUpgrade");
		groups.add("HumanUpgrade");
		groups.add("NeutralUpgrade");
		groups.add("NightElfUpgrade");
		groups.add("OrcUpgrade");
		groups.add("UndeadUpgrade");
		for (final String group : groups) {
			txt.add("Units\\" + group + "Func.txt");
			txt.add("Units\\" + group + "Strings.txt");
		}
		txt.add("Units\\UnitSkin.txt");
		txt.add("Units\\UnitWeaponsFunc.txt");
		txt.add("Units\\UnitWeaponsSkin.txt");
		txt.add("Units\\AbilitySkin.txt");
		txt.add("Units\\ItemFunc.txt");
		txt.add("Units\\ItemStrings.txt");
		txt.add("Units\\ItemSkin.txt");
		txt.add("Units\\DestructableSkin.txt");
		txt.add("Doodads\\DoodadSkins.txt");
		txt.add("UI\\UnitEditorData.txt");
		txt.add("UI\\WorldEditData.txt");
		final List<String> slk = new ArrayList<>();
		slk.add("Units\\UnitAbilities.slk");
		slk.add("Units\\UnitBalance.slk");
		slk.add("Units\\UnitData.slk");
		slk.add("Units\\UnitUI.slk");
		slk.add("Units\\UnitWeapons.slk");
		slk.add("Units\\ItemData.slk");
		slk.add("Units\\DestructableData.slk");
		slk.add("Doodads\\Doodads.slk");
		slk.add("Units\\UnitMetaData.slk");
		slk.add("Units\\DestructableMetaData.slk");
		slk.add("Doodads\\DoodadMetaData.slk");
		slk.add("Units\\AbilityData.slk");
		slk.add("Units\\AbilityBuffData.slk");
		slk.add("Units\\UpgradeData.slk");
		slk.add("Units\\UpgradeMetaData.slk");
		slk.add("Units\\UpgradeEffectMetaData.slk");
		slk.add("Units\\AbilityMetaData.slk");
		slk.add("Units\\AbilityBuffMetaData.slk");
		add(source, txt, slk);
		return source;
	}

	@Test
	public void objectDataLoadAssemblesSevenMutableDataTables() throws Exception {
		final MemoryDataSource source = source();
		final Warcraft3MapObjectData objectData = Warcraft3MapObjectData.load(source, false);
		assertEquals(7, objectData.getDatas().size());
		assertNotNull(objectData.getUnits());
		assertNotNull(objectData.getItems());
		assertNotNull(objectData.getDestructibles());
		assertNotNull(objectData.getDoodads());
		assertNotNull(objectData.getAbilities());
		assertNotNull(objectData.getBuffs());
		assertNotNull(objectData.getUpgrades());
		assertNotNull(objectData.getStandardUpgradeEffectMeta());
		assertEquals("Hello", objectData.getWts().get(1));
		assertTrue(source.getRequests().contains("Units\\UnitData.slk"));
	}

	@Test
	public void runtimeObjectDataLoadAssemblesSevenDataTables() throws Exception {
		final MemoryDataSource source = source();
		final Warcraft3MapRuntimeObjectData runtime = Warcraft3MapRuntimeObjectData.load(source, false);
		assertEquals(7, runtime.getDatas().size());
		assertNotNull(runtime.getUnits());
		assertNotNull(runtime.getUpgrades());
		assertEquals("Hello", runtime.getWts().get(1));
		assertEquals(WTS.DO_NOTHING, Warcraft3MapObjectData.loadCampaignWTS(new MemoryDataSource()));
	}
}
