package com.etheller.warsmash.units;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.WorldEditStrings;

public class StandardObjectData {
	private WorldEditStrings worldEditStrings;
	private DataSource source;

	public StandardObjectData(final DataSource dataSource) {
		this.source = dataSource;
		this.worldEditStrings = new WorldEditStrings(dataSource);
	}

	public WarcraftData getStandardUnits() {

		final DataTable profile = new DataTable(this.worldEditStrings);
		final DataTable unitAbilities = new DataTable(this.worldEditStrings);
		final DataTable unitBalance = new DataTable(this.worldEditStrings);
		final DataTable unitData = new DataTable(this.worldEditStrings);
		final DataTable unitUI = new DataTable(this.worldEditStrings);
		final DataTable unitWeapons = new DataTable(this.worldEditStrings);

		try {
			profile.readTXT(this.source.getResourceAsStream("Units\\CampaignUnitFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\CampaignUnitStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\HumanUnitFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\HumanUnitStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\NeutralUnitFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\NeutralUnitStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\NightElfUnitFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\NightElfUnitStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\OrcUnitFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\OrcUnitStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\UndeadUnitFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\UndeadUnitStrings.txt"), true);

			unitAbilities.readSLK(this.source.getResourceAsStream("Units\\UnitAbilities.slk"));

			unitBalance.readSLK(this.source.getResourceAsStream("Units\\UnitBalance.slk"));

			unitData.readSLK(this.source.getResourceAsStream("Units\\UnitData.slk"));

			unitUI.readSLK(this.source.getResourceAsStream("Units\\UnitUI.slk"));

			unitWeapons.readSLK(this.source.getResourceAsStream("Units\\UnitWeapons.slk"));
			final InputStream unitSkin = this.source.getResourceAsStream("Units\\UnitSkin.txt");
			if (unitSkin != null) {
				profile.readTXT(unitSkin, true);
			}
			final InputStream unitWeaponsFunc = this.source.getResourceAsStream("Units\\UnitWeaponsFunc.txt");
			if (unitWeaponsFunc != null) {
				profile.readTXT(unitWeaponsFunc, true);
			}
			final InputStream unitWeaponsSkin = this.source.getResourceAsStream("Units\\UnitWeaponsSkin.txt");
			if (unitWeaponsSkin != null) {
				profile.readTXT(unitWeaponsSkin, true);
			}
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}

		final WarcraftData units = new WarcraftData(this.worldEditStrings);

		units.add(profile, "Profile", false);
		units.add(unitAbilities, "UnitAbilities", true);
		units.add(unitBalance, "UnitBalance", true);
		units.add(unitData, "UnitData", true);
		units.add(unitUI, "UnitUI", true);
		units.add(unitWeapons, "UnitWeapons", true);

		return units;
	}

	public WarcraftData getStandardItems() {
		final DataTable profile = new DataTable(this.worldEditStrings);
		final DataTable itemData = new DataTable(this.worldEditStrings);

		try {
			profile.readTXT(this.source.getResourceAsStream("Units\\ItemFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\ItemStrings.txt"), true);
			itemData.readSLK(this.source.getResourceAsStream("Units\\ItemData.slk"));
			final InputStream itemSkin = this.source.getResourceAsStream("Units\\ItemSkin.txt");
			if (itemSkin != null) {
				profile.readTXT(itemSkin, true);
			}
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}

		final WarcraftData units = new WarcraftData(this.worldEditStrings);

		units.add(profile, "Profile", false);
		units.add(itemData, "ItemData", true);

		return units;
	}

	public WarcraftData getStandardDestructables() {
		final DataTable destructableData = new DataTable(this.worldEditStrings);

		try {
			destructableData.readSLK(this.source.getResourceAsStream("Units\\DestructableData.slk"));
			final InputStream unitSkin = this.source.getResourceAsStream("Units\\DestructableSkin.txt");
			if (unitSkin != null) {
				destructableData.readTXT(unitSkin, true);
			}
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}

		final WarcraftData units = new WarcraftData(this.worldEditStrings);

		units.add(destructableData, "DestructableData", true);

		return units;
	}

	public WarcraftData getStandardDoodads() {

		final DataTable destructableData = new DataTable(this.worldEditStrings);

		try {
			destructableData.readSLK(this.source.getResourceAsStream("Doodads\\Doodads.slk"));
			final InputStream unitSkin = this.source.getResourceAsStream("Doodads\\DoodadSkins.txt");
			if (unitSkin != null) {
				destructableData.readTXT(unitSkin, true);
			}
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}

		final WarcraftData units = new WarcraftData(this.worldEditStrings);

		units.add(destructableData, "DoodadData", true);

		return units;
	}

	public DataTable getStandardUnitMeta() {
		final DataTable unitMetaData = new DataTable(this.worldEditStrings);
		try {
			unitMetaData.readSLK(this.source.getResourceAsStream("Units\\UnitMetaData.slk"));
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}
		return unitMetaData;
	}

	public DataTable getStandardDestructableMeta() {
		final DataTable unitMetaData = new DataTable(this.worldEditStrings);
		try {
			unitMetaData.readSLK(this.source.getResourceAsStream("Units\\DestructableMetaData.slk"));
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}
		return unitMetaData;
	}

	public DataTable getStandardDoodadMeta() {
		final DataTable unitMetaData = new DataTable(this.worldEditStrings);
		try {
			unitMetaData.readSLK(this.source.getResourceAsStream("Doodads\\DoodadMetaData.slk"));
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}
		return unitMetaData;
	}

	public WarcraftData getStandardAbilities() {

		final DataTable profile = new DataTable(this.worldEditStrings);
		final DataTable abilityData = new DataTable(this.worldEditStrings);

		try {
			profile.readTXT(this.source.getResourceAsStream("Units\\CampaignAbilityFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\CampaignAbilityStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\CommonAbilityFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\CommonAbilityStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\HumanAbilityFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\HumanAbilityStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\NeutralAbilityFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\NeutralAbilityStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\NightElfAbilityFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\NightElfAbilityStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\OrcAbilityFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\OrcAbilityStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\UndeadAbilityFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\UndeadAbilityStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\ItemAbilityFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\ItemAbilityStrings.txt"), true);

			final InputStream unitSkin = this.source.getResourceAsStream("Units\\AbilitySkin.txt");
			if (unitSkin != null) {
				profile.readTXT(unitSkin, true);
			}

			abilityData.readSLK(this.source.getResourceAsStream("Units\\AbilityData.slk"));
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}

		final WarcraftData abilities = new WarcraftData(this.worldEditStrings);

		abilities.add(profile, "Profile", true);
		abilities.add(abilityData, "AbilityData", true);

		return abilities;
	}

	public WarcraftData getStandardAbilityBuffs() {
		final DataTable profile = new DataTable(this.worldEditStrings);
		final DataTable abilityData = new DataTable(this.worldEditStrings);

		try {
			profile.readTXT(this.source.getResourceAsStream("Units\\CampaignAbilityFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\CampaignAbilityStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\CommonAbilityFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\CommonAbilityStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\HumanAbilityFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\HumanAbilityStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\NeutralAbilityFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\NeutralAbilityStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\NightElfAbilityFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\NightElfAbilityStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\OrcAbilityFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\OrcAbilityStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\UndeadAbilityFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\UndeadAbilityStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\ItemAbilityFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\ItemAbilityStrings.txt"), true);

			abilityData.readSLK(this.source.getResourceAsStream("Units\\AbilityBuffData.slk"));
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}

		final WarcraftData abilities = new WarcraftData(this.worldEditStrings);

		abilities.add(profile, "Profile", false);
		abilities.add(abilityData, "AbilityData", true);

		return abilities;
	}

	public WarcraftData getStandardUpgrades() {
		final DataTable profile = new DataTable(this.worldEditStrings);
		final DataTable upgradeData = new DataTable(this.worldEditStrings);

		try {
			profile.readTXT(this.source.getResourceAsStream("Units\\CampaignUpgradeFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\CampaignUpgradeStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\HumanUpgradeFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\HumanUpgradeStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\NeutralUpgradeFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\NeutralUpgradeStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\NightElfUpgradeFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\NightElfUpgradeStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\OrcUpgradeFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\OrcUpgradeStrings.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\UndeadUpgradeFunc.txt"), true);
			profile.readTXT(this.source.getResourceAsStream("Units\\UndeadUpgradeStrings.txt"), true);

			upgradeData.readSLK(this.source.getResourceAsStream("Units\\UpgradeData.slk"));
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}

		final WarcraftData units = new WarcraftData(this.worldEditStrings);

		units.add(profile, "Profile", false);
		units.add(upgradeData, "UpgradeData", true);

		return units;
	}

	public DataTable getStandardUpgradeMeta() {
		final DataTable unitMetaData = new DataTable(this.worldEditStrings);
		try {
			unitMetaData.readSLK(this.source.getResourceAsStream("Units\\UpgradeMetaData.slk"));
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}
		return unitMetaData;
	}

	public DataTable getStandardUpgradeEffectMeta() {
		final DataTable unitMetaData = new DataTable(this.worldEditStrings);
		try {
			unitMetaData.readSLK(this.source.getResourceAsStream("Units\\UpgradeEffectMetaData.slk"));
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}
		return unitMetaData;
	}

	public DataTable getStandardAbilityMeta() {
		final DataTable unitMetaData = new DataTable(this.worldEditStrings);
		try {
			unitMetaData.readSLK(this.source.getResourceAsStream("Units\\AbilityMetaData.slk"));
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}
		return unitMetaData;
	}

	public DataTable getStandardAbilityBuffMeta() {
		final DataTable unitMetaData = new DataTable(this.worldEditStrings);
		try {
			unitMetaData.readSLK(this.source.getResourceAsStream("Units\\AbilityBuffMetaData.slk"));
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}
		return unitMetaData;
	}

	public DataTable getUnitEditorData() {
		final DataTable unitMetaData = new DataTable(this.worldEditStrings);
		try {
			unitMetaData.readTXT(this.source.getResourceAsStream("UI\\UnitEditorData.txt"), true);
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}
		return unitMetaData;
	}

	public DataTable getWorldEditData() {
		final DataTable unitMetaData = new DataTable(this.worldEditStrings);
		try {
			unitMetaData.readTXT(this.source.getResourceAsStream("UI\\WorldEditData.txt"), true);
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}
		return unitMetaData;
	}

	public WorldEditStrings getWorldEditStrings() {
		return this.worldEditStrings;
	}





	private StandardObjectData() {
	}
}
