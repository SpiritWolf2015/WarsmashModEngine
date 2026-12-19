package com.etheller.warsmash.parsers.w3x.objectdata;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.datasources.MemoryDataSource;
import com.etheller.warsmash.units.custom.WTS;
import com.etheller.warsmash.units.custom.War3ObjectDataChangeset;
import com.google.common.io.LittleEndianDataOutputStream;

import org.junit.jupiter.api.Test;

/** 职责：用内存数据源与空变更集验证两个对象数据 load 入口的全部地图变更文件分支。 */
public class Warcraft3MapObjectDataVariantsContractTest {

	private static final String SLK = "ID;PWXL;N;E\n" + "P;PGeneral\n" + "F;P0;DG0G8\n" + "B;Y3;X2;\n"
			+ "C;Y1;X1;K\"unitID\"\n" + "C;Y1;X2;K\"Name\"\n" + "C;Y2;X1;K\"hfoo\"\n"
			+ "C;Y2;X2;K\"Footman\"\n" + "E\n";

	private static final String TXT = "[hfoo]\nName=Footman\n";

	private static final String[] W3_PATHS = paths();

	private static String[] paths() {
		final List<String> list = new ArrayList<>();
		list.add("war3map.w3u");
		list.add("war3mapSkin.w3u");
		list.add("war3campaign.w3u");
		list.add("war3mod.w3u");
		list.add("war3map.w3t");
		list.add("war3mapSkin.w3t");
		list.add("war3campaign.w3t");
		list.add("war3map.w3d");
		list.add("war3campaign.w3d");
		list.add("war3map.w3b");
		list.add("war3mapSkin.w3b");
		list.add("war3campaign.w3b");
		list.add("war3map.w3a");
		list.add("war3mapSkin.w3a");
		list.add("war3campaign.w3a");
		list.add("war3map.w3h");
		list.add("war3mapSkin.w3h");
		list.add("war3campaign.w3h");
		list.add("war3map.w3q");
		list.add("war3mapSkin.w3q");
		list.add("war3campaign.w3q");
		return list.toArray(new String[list.size()]);
	}

	private static byte[] bytes(final String text) {
		return text.getBytes(StandardCharsets.UTF_8);
	}

	private static byte[] changeset(final char kind) throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(bytes);
		new War3ObjectDataChangeset(kind).save(out, false);
		out.flush();
		return bytes.toByteArray();
	}

	private static char kind(final String path) {
		return path.charAt(path.length() - 1);
	}

	private static MemoryDataSource source() throws Exception {
		final MemoryDataSource source = new MemoryDataSource();
		source.put("UI\\WorldEditGameStrings.txt", bytes("WESTRING_FOOTMAN=Footman\n"));
		source.put("war3map.wts", bytes("STRING 1\n{\nHello\n}\n"));
		source.put("war3campaign.wts", bytes("STRING 2\n{\nCampaign\n}\n"));
		final List<String> txt = new ArrayList<>();
		final List<String> slk = new ArrayList<>();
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
		groups.add("OrcUpgrade");
		groups.add("UndeadUpgrade");
		for (int i = 0; i < groups.size(); i++) {
			txt.add("Units\\" + groups.get(i) + "Func.txt");
			txt.add("Units\\" + groups.get(i) + "Strings.txt");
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
		for (int i = 0; i < txt.size(); i++) {
			source.put(txt.get(i), bytes(TXT));
		}
		for (int i = 0; i < slk.size(); i++) {
			source.put(slk.get(i), bytes(SLK));
		}
		for (int i = 0; i < W3_PATHS.length; i++) {
			source.put(W3_PATHS[i], changeset(kind(W3_PATHS[i])));
		}
		return source;
	}

	@Test
	public void objectDataLoadConsumesEveryMapChangesetFile() throws Exception {
		final MemoryDataSource source = source();
		final Warcraft3MapObjectData objectData = Warcraft3MapObjectData.load(source, false);
		assertNotNull(objectData);
		assertEquals(7, objectData.getDatas().size());
		for (int i = 0; i < W3_PATHS.length; i++) {
			assertTrue(source.getRequests().contains(W3_PATHS[i]), W3_PATHS[i]);
		}
	}

	@Test
	public void runtimeObjectDataLoadConsumesEveryMapChangesetFile() throws Exception {
		final MemoryDataSource source = source();
		final Warcraft3MapRuntimeObjectData runtime = Warcraft3MapRuntimeObjectData.load(source, false);
		assertNotNull(runtime);
		assertEquals(7, runtime.getDatas().size());
		assertEquals(WTS.DO_NOTHING, Warcraft3MapObjectData.loadCampaignWTS(new MemoryDataSource()));
	}
}
