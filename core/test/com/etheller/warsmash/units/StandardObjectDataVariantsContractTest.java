package com.etheller.warsmash.units;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.datasources.MemoryDataSource;

import org.junit.jupiter.api.Test;

/** 职责：用内存数据源与固定 TXT/SYLK 载荷验证标准对象数据的剩余变体与元数据装配。 */
public class StandardObjectDataVariantsContractTest {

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
		final List<String> txtPaths = new ArrayList<>();
		txtPaths.add("Units\\CampaignAbilityFunc.txt");
		txtPaths.add("Units\\CampaignAbilityStrings.txt");
		txtPaths.add("Units\\CommonAbilityFunc.txt");
		txtPaths.add("Units\\CommonAbilityStrings.txt");
		txtPaths.add("Units\\HumanAbilityFunc.txt");
		txtPaths.add("Units\\HumanAbilityStrings.txt");
		txtPaths.add("Units\\NeutralAbilityFunc.txt");
		txtPaths.add("Units\\NeutralAbilityStrings.txt");
		txtPaths.add("Units\\NightElfAbilityFunc.txt");
		txtPaths.add("Units\\NightElfAbilityStrings.txt");
		txtPaths.add("Units\\OrcAbilityFunc.txt");
		txtPaths.add("Units\\OrcAbilityStrings.txt");
		txtPaths.add("Units\\UndeadAbilityFunc.txt");
		txtPaths.add("Units\\UndeadAbilityStrings.txt");
		txtPaths.add("Units\\ItemAbilityFunc.txt");
		txtPaths.add("Units\\ItemAbilityStrings.txt");
		txtPaths.add("Units\\AbilitySkin.txt");
		txtPaths.add("Units\\CampaignUpgradeFunc.txt");
		txtPaths.add("Units\\CampaignUpgradeStrings.txt");
		txtPaths.add("Units\\HumanUpgradeFunc.txt");
		txtPaths.add("Units\\HumanUpgradeStrings.txt");
		txtPaths.add("Units\\NeutralUpgradeFunc.txt");
		txtPaths.add("Units\\NeutralUpgradeStrings.txt");
		txtPaths.add("Units\\NightElfUpgradeFunc.txt");
		txtPaths.add("Units\\NightElfUpgradeStrings.txt");
		txtPaths.add("Units\\OrcUpgradeFunc.txt");
		txtPaths.add("Units\\OrcUpgradeStrings.txt");
		txtPaths.add("Units\\UndeadUpgradeFunc.txt");
		txtPaths.add("Units\\UndeadUpgradeStrings.txt");
		txtPaths.add("UI\\UnitEditorData.txt");
		txtPaths.add("UI\\WorldEditData.txt");
		for (final String path : txtPaths) {
			source.put(path, bytes(TXT));
		}
		final List<String> slkPaths = new ArrayList<>();
		slkPaths.add("Units\\AbilityData.slk");
		slkPaths.add("Units\\AbilityBuffData.slk");
		slkPaths.add("Units\\UpgradeData.slk");
		slkPaths.add("Units\\UpgradeMetaData.slk");
		slkPaths.add("Units\\UpgradeEffectMetaData.slk");
		slkPaths.add("Units\\AbilityMetaData.slk");
		slkPaths.add("Units\\AbilityBuffMetaData.slk");
		for (final String path : slkPaths) {
			source.put(path, bytes(SLK));
		}
		return source;
	}

	@Test
	public void abilityAndUpgradeVariantsAssembleTables() {
		final StandardObjectData data = new StandardObjectData(source());
		assertEquals(2, data.getStandardAbilities().getTables().size());
		assertEquals(2, data.getStandardAbilityBuffs().getTables().size());
		assertEquals(2, data.getStandardUpgrades().getTables().size());
		assertEquals("Footman", data.getStandardAbilities().get("hfoo").getField("Name"));
	}

	@Test
	public void metadataVariantsParseInMemorySlkPayloads() {
		final StandardObjectData data = new StandardObjectData(source());
		assertEquals("Footman", data.getStandardUpgradeMeta().get("hfoo").getField("Name"));
		assertEquals("Footman", data.getStandardUpgradeEffectMeta().get("hfoo").getField("Name"));
		assertEquals("Footman", data.getStandardAbilityMeta().get("hfoo").getField("Name"));
		assertEquals("Footman", data.getStandardAbilityBuffMeta().get("hfoo").getField("Name"));
		assertEquals("Footman", data.getUnitEditorData().get("hfoo").getField("Name"));
		assertEquals("Footman", data.getWorldEditData().get("hfoo").getField("Name"));
		assertNotNull(data.getWorldEditStrings());
		assertEquals("Footman", data.getWorldEditStrings().getString("WESTRING_FOOTMAN"));
	}

	@Test
	public void dataSourceRequestsCoverEveryVariantPath() {
		final MemoryDataSource source = source();
		final StandardObjectData data = new StandardObjectData(source);
		data.getStandardAbilities();
		data.getStandardAbilityBuffs();
		data.getStandardUpgrades();
		assertTrue(source.getRequests().contains("Units\\AbilityData.slk"));
		assertTrue(source.getRequests().contains("Units\\AbilityBuffData.slk"));
		assertTrue(source.getRequests().contains("Units\\UpgradeData.slk"));
		assertTrue(source.getRequests().size() >= 20);
	}
}
