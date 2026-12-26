package com.etheller.warsmash.viewer5.handlers.w3x.simulation.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Map;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.FixedObjectData;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityGenericDoNothing;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.combat.CAbilityBlackArrowSummon;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilitySpell;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.archmage.CAbilityBlizzard;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.archmage.CAbilityMassTeleport;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.archmage.CAbilitySummonWaterElemental;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.bloodmage.CAbilitySiphonMana;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.mountainking.CAbilityAvatar;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.mountainking.CAbilityThunderBolt;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.mountainking.CAbilityThunderClap;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.paladin.CAbilityDivineShield;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.paladin.CAbilityHolyLight;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.human.paladin.CAbilityResurrect;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.alchemist.CAbilityAcidBomb;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.alchemist.CAbilityHealingSpray;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.alchemist.CAbilityTransmute;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.archimonde.CAbilityFingerOfDeath;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.beastmaster.CAbilityStampede;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.brewmaster.CAbilityBreathOfFire;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.brewmaster.CAbilityDrunkenHaze;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.brewmaster.CAbilityStormEarthAndFire;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.firelord.CAbilityRainOfFire;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.firelord.CAbilitySummonLavaSpawn;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.firelord.CAbilitySummonVolcano;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.malganis.CAbilityDarkConversion;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.seawitch.CAbilityForkedLightning;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.tinker.CAbilityEngineeringUpgrade;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.nightelf.keeper.CAbilityEntanglingRoots;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.nightelf.keeper.CAbilityTranquility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.nightelf.moonpriestess.CAbilityStarfall;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.nightelf.warden.CAbilityFanOfKnives;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.nightelf.warden.CAbilitySummonSpiritOfVengeance;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.orc.blademaster.CAbilityMirrorImage;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.orc.farseer.CAbilityFarSight;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.orc.shadowhunter.CAbilityBigBadVoodoo;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.orc.shadowhunter.CAbilitySummonSerpentWard;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.undead.cryptlord.CAbilityLocustSwarm;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.undead.deathknight.CAbilityAnimateDead;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.undead.lich.CAbilityDeathAndDecay;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.undead.lich.CAbilityFrostNova;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.CAbilityType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.CAbilityTypeDefinition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import org.junit.jupiter.api.Test;

/** 职责：用内存对象数据验证人族英雄技能的能力类型注册、具名工厂构造与未注册代号对照。 */
public class CAbilityDataHeroSkillRegistrationTest {
	private static final War3ID WATER_ELEMENTAL = War3ID.fromString("AHwe");
	private static final War3ID CUSTOM_ALIAS = War3ID.fromString("A000");
	private static final int HANDLE_ID = 4711;

	private static CAbilityData abilityData(final String... ids) {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final FixedObjectData objectData = new FixedObjectData(StringBundle.EMPTY);
		for (final String id : ids) {
			final Element element = new Element(id, table);
			element.setField("levels", "3");
			element.setField("code", id);
			element.setField("Targs1", Arrays.asList("ground", "air"));
			element.setField("Targs2", Arrays.asList("ground", "air"));
			element.setField("Targs3", Arrays.asList("ground", "air"));
			element.setField("UnitID1", "hfoo");
			element.setField("DataA1", "1");
			element.setField("Area1", "100");
			element.setField("BuffID1", "B000");
			objectData.put(id, element);
		}
		return new CAbilityData(objectData);
	}

	@Test
	public void registeredHeroSkillResolvesToConstructibleAbilityType() {
		final CAbilityType<?> type = abilityData("AHwe").getAbilityType(WATER_ELEMENTAL);
		assertNotNull(type);
		assertEquals(WATER_ELEMENTAL, type.getAlias());
		assertEquals(WATER_ELEMENTAL, type.getCode());
		assertEquals(3, type.getLevelCount());
	}

	@Test
	public void registeredHeroSkillCreatesSummonWaterElementalAbility() {
		final CAbility ability = abilityData("AHwe").createAbility(WATER_ELEMENTAL, HANDLE_ID);
		assertTrue(ability instanceof CAbilitySummonWaterElemental);
		assertEquals(OrderIds.waterelemental, ((CAbilitySummonWaterElemental) ability).getBaseOrderId());
	}

	@Test
	public void namedConstructorReturnsWaterElementalSpell() {
		final CAbilitySpell spell = new CAbilityDataFactorySummonWaterElemental().create(HANDLE_ID, WATER_ELEMENTAL);
		assertTrue(spell instanceof CAbilitySummonWaterElemental);
		assertEquals(OrderIds.waterelemental, ((CAbilitySummonWaterElemental) spell).getBaseOrderId());
	}

	@Test
	public void humanHeroSkillRegistrationsResolveToConcreteAbilities() {
		final CAbilityData data = abilityData("AHhb", "AHds", "AHre", "AHbz", "AHmt", "AHtb", "AHtc", "AHav");
		assertTrue(data.createAbility(War3ID.fromString("AHhb"), HANDLE_ID) instanceof CAbilityHolyLight);
		assertTrue(data.createAbility(War3ID.fromString("AHds"), HANDLE_ID) instanceof CAbilityDivineShield);
		assertTrue(data.createAbility(War3ID.fromString("AHre"), HANDLE_ID) instanceof CAbilityResurrect);
		assertTrue(data.createAbility(War3ID.fromString("AHbz"), HANDLE_ID) instanceof CAbilityBlizzard);
		assertTrue(data.createAbility(War3ID.fromString("AHmt"), HANDLE_ID) instanceof CAbilityMassTeleport);
		assertTrue(data.createAbility(War3ID.fromString("AHtb"), HANDLE_ID) instanceof CAbilityThunderBolt);
		assertTrue(data.createAbility(War3ID.fromString("AHtc"), HANDLE_ID) instanceof CAbilityThunderClap);
		assertTrue(data.createAbility(War3ID.fromString("AHav"), HANDLE_ID) instanceof CAbilityAvatar);
	}

	@Test
	public void namedHumanHeroConstructorsReturnConcreteSpells() {
		assertTrue(new CAbilityDataFactoryHolyLight().create(HANDLE_ID, CUSTOM_ALIAS) instanceof CAbilityHolyLight);
		assertTrue(new CAbilityDataFactoryDivineShield().create(HANDLE_ID, CUSTOM_ALIAS) instanceof CAbilityDivineShield);
		assertTrue(new CAbilityDataFactoryResurrect().create(HANDLE_ID, CUSTOM_ALIAS) instanceof CAbilityResurrect);
		assertTrue(new CAbilityDataFactoryBlizzard().create(HANDLE_ID, CUSTOM_ALIAS) instanceof CAbilityBlizzard);
		assertTrue(new CAbilityDataFactoryMassTeleport().create(HANDLE_ID, CUSTOM_ALIAS) instanceof CAbilityMassTeleport);
		assertTrue(new CAbilityDataFactoryThunderClap().create(HANDLE_ID, CUSTOM_ALIAS) instanceof CAbilityThunderClap);
		assertTrue(new CAbilityDataFactoryAvatar().create(HANDLE_ID, CUSTOM_ALIAS) instanceof CAbilityAvatar);
	}

	@Test
	public void summonFamilyRegistrationsResolveToTheirAbilities() {
		final CAbilityData data = abilityData("AEsv", "ANlm", "ANvc", "AOwd");
		final CAbility vengeance = data.createAbility(War3ID.fromString("AEsv"), HANDLE_ID);
		assertTrue(vengeance instanceof CAbilitySummonSpiritOfVengeance);
		assertEquals(OrderIds.spiritofvengeance, ((CAbilitySummonSpiritOfVengeance) vengeance).getBaseOrderId());
		final CAbility lavaSpawn = data.createAbility(War3ID.fromString("ANlm"), HANDLE_ID);
		assertTrue(lavaSpawn instanceof CAbilitySummonLavaSpawn);
		assertEquals(OrderIds.lavamonster, ((CAbilitySummonLavaSpawn) lavaSpawn).getBaseOrderId());
		final CAbility volcano = data.createAbility(War3ID.fromString("ANvc"), HANDLE_ID);
		assertTrue(volcano instanceof CAbilitySummonVolcano);
		assertEquals(OrderIds.volcano, ((CAbilitySummonVolcano) volcano).getBaseOrderId());
		final CAbility serpentWard = data.createAbility(War3ID.fromString("AOwd"), HANDLE_ID);
		assertTrue(serpentWard instanceof CAbilitySummonSerpentWard);
		assertEquals(OrderIds.ward, ((CAbilitySummonSerpentWard) serpentWard).getBaseOrderId());
	}

	@Test
	public void namedSummonConstructorsReturnTheirSpells() {
		assertTrue(new CAbilityDataFactorySpiritOfVengeance().create(HANDLE_ID, CUSTOM_ALIAS)
				instanceof CAbilitySummonSpiritOfVengeance);
		assertTrue(new CAbilityDataFactoryLavaSpawn().create(HANDLE_ID, CUSTOM_ALIAS)
				instanceof CAbilitySummonLavaSpawn);
		assertTrue(new CAbilityDataFactoryVolcano().create(HANDLE_ID, CUSTOM_ALIAS)
				instanceof CAbilitySummonVolcano);
		assertTrue(new CAbilityDataFactorySerpentWard().create(HANDLE_ID, CUSTOM_ALIAS)
				instanceof CAbilitySummonSerpentWard);
	}

	@Test
	public void areaDamageRegistrationsResolveToTheirAbilities() {
		final CAbilityData data = abilityData("AUfn", "ANbf", "AEfk");
		final CAbility frostNova = data.createAbility(War3ID.fromString("AUfn"), HANDLE_ID);
		assertTrue(frostNova instanceof CAbilityFrostNova);
		assertEquals(OrderIds.frostnova, ((CAbilityFrostNova) frostNova).getBaseOrderId());
		final CAbility breathOfFire = data.createAbility(War3ID.fromString("ANbf"), HANDLE_ID);
		assertTrue(breathOfFire instanceof CAbilityBreathOfFire);
		assertEquals(OrderIds.breathoffire, ((CAbilityBreathOfFire) breathOfFire).getBaseOrderId());
		final CAbility fanOfKnives = data.createAbility(War3ID.fromString("AEfk"), HANDLE_ID);
		assertTrue(fanOfKnives instanceof CAbilityFanOfKnives);
		assertEquals(OrderIds.fanofknives, ((CAbilityFanOfKnives) fanOfKnives).getBaseOrderId());
	}

	@Test
	public void namedAreaDamageConstructorsReturnTheirSpells() {
		assertTrue(new CAbilityDataFactoryFrostNova().create(HANDLE_ID, CUSTOM_ALIAS) instanceof CAbilityFrostNova);
		assertTrue(new CAbilityDataFactoryBreathOfFire().create(HANDLE_ID, CUSTOM_ALIAS) instanceof CAbilityBreathOfFire);
		assertTrue(new CAbilityDataFactoryFanOfKnives().create(HANDLE_ID, CUSTOM_ALIAS) instanceof CAbilityFanOfKnives);
	}

	@Test
	public void portedTierAAbilitiesResolveToTheirClasses() {
		final CAbilityData data = abilityData("AEer", "ANdc", "ANtm", "AOfs");
		final CAbility roots = data.createAbility(War3ID.fromString("AEer"), HANDLE_ID);
		assertTrue(roots instanceof CAbilityEntanglingRoots);
		assertEquals(OrderIds.entanglingroots, ((CAbilityEntanglingRoots) roots).getBaseOrderId());
		final CAbility conversion = data.createAbility(War3ID.fromString("ANdc"), HANDLE_ID);
		assertTrue(conversion instanceof CAbilityDarkConversion);
		assertEquals(OrderIds.darkconversion, ((CAbilityDarkConversion) conversion).getBaseOrderId());
		final CAbility transmute = data.createAbility(War3ID.fromString("ANtm"), HANDLE_ID);
		assertTrue(transmute instanceof CAbilityTransmute);
		assertEquals(OrderIds.transmute, ((CAbilityTransmute) transmute).getBaseOrderId());
		final CAbility farSight = data.createAbility(War3ID.fromString("AOfs"), HANDLE_ID);
		assertTrue(farSight instanceof CAbilityFarSight);
		assertEquals(OrderIds.farsight, ((CAbilityFarSight) farSight).getBaseOrderId());
	}

	@Test
	public void namedTierAConstructorsReturnTheirSpells() {
		assertTrue(new CAbilityDataFactoryEntanglingRoots().create(HANDLE_ID, CUSTOM_ALIAS)
				instanceof CAbilityEntanglingRoots);
		assertTrue(new CAbilityDataFactoryDarkConversion().create(HANDLE_ID, CUSTOM_ALIAS)
				instanceof CAbilityDarkConversion);
		assertTrue(new CAbilityDataFactoryTransmute().create(HANDLE_ID, CUSTOM_ALIAS) instanceof CAbilityTransmute);
		assertTrue(new CAbilityDataFactoryFarSight().create(HANDLE_ID, CUSTOM_ALIAS) instanceof CAbilityFarSight);
	}

	@Test
	public void tierBFingerOfDeathResolvesToItsClass() {
		final CAbilityData data = abilityData("ANfd");
		final CAbility fingerOfDeath = data.createAbility(War3ID.fromString("ANfd"), HANDLE_ID);
		assertTrue(fingerOfDeath instanceof CAbilityFingerOfDeath);
		assertEquals(OrderIds.fingerofdeath, ((CAbilityFingerOfDeath) fingerOfDeath).getBaseOrderId());
		assertTrue(new CAbilityDataFactoryFingerOfDeath().create(HANDLE_ID, CUSTOM_ALIAS)
				instanceof CAbilityFingerOfDeath);
	}

	@Test
	public void tierBBigBadVoodooResolvesToItsClass() {
		final CAbilityData data = abilityData("AOvd");
		final CAbility voodoo = data.createAbility(War3ID.fromString("AOvd"), HANDLE_ID);
		assertTrue(voodoo instanceof CAbilityBigBadVoodoo);
		assertEquals(OrderIds.voodoo, ((CAbilityBigBadVoodoo) voodoo).getBaseOrderId());
		assertTrue(new CAbilityDataFactoryBigBadVoodoo().create(HANDLE_ID, CUSTOM_ALIAS)
				instanceof CAbilityBigBadVoodoo);
	}

	@Test
	public void tierBAreaGroupResolvesToTheirClasses() {
		final CAbilityData data = abilityData("AEtq", "AHdr", "ANab", "ANdh", "ANhs", "ANst");
		assertTrue(data.createAbility(War3ID.fromString("AEtq"), HANDLE_ID) instanceof CAbilityTranquility);
		assertEquals(OrderIds.tranquility,
				((CAbilityTranquility) data.createAbility(War3ID.fromString("AEtq"), HANDLE_ID)).getBaseOrderId());
		assertTrue(data.createAbility(War3ID.fromString("AHdr"), HANDLE_ID) instanceof CAbilitySiphonMana);
		assertEquals(OrderIds.drain,
				((CAbilitySiphonMana) data.createAbility(War3ID.fromString("AHdr"), HANDLE_ID)).getBaseOrderId());
		assertTrue(data.createAbility(War3ID.fromString("ANab"), HANDLE_ID) instanceof CAbilityAcidBomb);
		assertEquals(OrderIds.acidbomb,
				((CAbilityAcidBomb) data.createAbility(War3ID.fromString("ANab"), HANDLE_ID)).getBaseOrderId());
		assertTrue(data.createAbility(War3ID.fromString("ANdh"), HANDLE_ID) instanceof CAbilityDrunkenHaze);
		assertEquals(OrderIds.drunkenhaze,
				((CAbilityDrunkenHaze) data.createAbility(War3ID.fromString("ANdh"), HANDLE_ID)).getBaseOrderId());
		assertTrue(data.createAbility(War3ID.fromString("ANhs"), HANDLE_ID) instanceof CAbilityHealingSpray);
		assertEquals(OrderIds.healingspray,
				((CAbilityHealingSpray) data.createAbility(War3ID.fromString("ANhs"), HANDLE_ID)).getBaseOrderId());
		assertTrue(data.createAbility(War3ID.fromString("ANst"), HANDLE_ID) instanceof CAbilityStampede);
		assertEquals(OrderIds.stampede,
				((CAbilityStampede) data.createAbility(War3ID.fromString("ANst"), HANDLE_ID)).getBaseOrderId());
	}

	@Test
	public void tierBRemainingAbilitiesResolveToTheirClasses() {
		final CAbilityData data = abilityData("ANfl", "AUls", "ANeg", "ANef", "AOmi");
		assertTrue(data.createAbility(War3ID.fromString("ANfl"), HANDLE_ID) instanceof CAbilityForkedLightning);
		assertEquals(OrderIds.forkedlightning,
				((CAbilityForkedLightning) data.createAbility(War3ID.fromString("ANfl"), HANDLE_ID)).getBaseOrderId());
		assertTrue(data.createAbility(War3ID.fromString("AUls"), HANDLE_ID) instanceof CAbilityLocustSwarm);
		assertEquals(OrderIds.locustswarm,
				((CAbilityLocustSwarm) data.createAbility(War3ID.fromString("AUls"), HANDLE_ID)).getBaseOrderId());
		assertNotNull(data.getAbilityType(War3ID.fromString("ANeg")));
		assertTrue(data.createAbility(War3ID.fromString("ANeg"), HANDLE_ID) instanceof CAbilityEngineeringUpgrade);
		assertTrue(data.createAbility(War3ID.fromString("ANef"), HANDLE_ID) instanceof CAbilityStormEarthAndFire);
		assertEquals(OrderIds.elementalfury,
				((CAbilityStormEarthAndFire) data.createAbility(War3ID.fromString("ANef"), HANDLE_ID)).getBaseOrderId());
		assertTrue(data.createAbility(War3ID.fromString("AOmi"), HANDLE_ID) instanceof CAbilityMirrorImage);
		assertEquals(OrderIds.mirrorimage,
				((CAbilityMirrorImage) data.createAbility(War3ID.fromString("AOmi"), HANDLE_ID)).getBaseOrderId());
	}

	@Test
	public void tierCAbilitiesResolveToTheirClasses() {
		final CAbilityData data = abilityData("AEsf", "AUdd", "ANrf", "AUan");
		assertTrue(data.createAbility(War3ID.fromString("AEsf"), HANDLE_ID) instanceof CAbilityStarfall);
		assertEquals(OrderIds.starfall,
				((CAbilityStarfall) data.createAbility(War3ID.fromString("AEsf"), HANDLE_ID)).getBaseOrderId());
		assertTrue(data.createAbility(War3ID.fromString("AUdd"), HANDLE_ID) instanceof CAbilityDeathAndDecay);
		assertEquals(OrderIds.deathanddecay,
				((CAbilityDeathAndDecay) data.createAbility(War3ID.fromString("AUdd"), HANDLE_ID)).getBaseOrderId());
		assertTrue(data.createAbility(War3ID.fromString("ANrf"), HANDLE_ID) instanceof CAbilityRainOfFire);
		assertEquals(OrderIds.rainoffire,
				((CAbilityRainOfFire) data.createAbility(War3ID.fromString("ANrf"), HANDLE_ID)).getBaseOrderId());
		assertTrue(data.createAbility(War3ID.fromString("AUan"), HANDLE_ID) instanceof CAbilityAnimateDead);
		assertEquals(OrderIds.animatedead,
				((CAbilityAnimateDead) data.createAbility(War3ID.fromString("AUan"), HANDLE_ID)).getBaseOrderId());
	}

	@Test
	public void registeredCodeViewIsReadOnlyAndDispatchStaysOnCode() {
		final CAbilityData data = abilityData("AHwe");
		final Map<War3ID, CAbilityTypeDefinition> definitions = data.getRegisteredCodeDefinitions();
		assertNotNull(definitions.get(War3ID.fromString("AHwe")));
		boolean unmodifiable = false;
		try {
			definitions.clear();
		} catch (final UnsupportedOperationException expected) {
			unmodifiable = true;
		}
		assertTrue(unmodifiable);
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final FixedObjectData objectData = new FixedObjectData(StringBundle.EMPTY);
		final Element element = new Element("A001", table);
		element.setField("levels", "3");
		element.setField("code", "AHwe");
		element.setField("Targs1", Arrays.asList("ground", "air"));
		element.setField("Targs2", Arrays.asList("ground", "air"));
		element.setField("Targs3", Arrays.asList("ground", "air"));
		element.setField("UnitID1", "hfoo");
		element.setField("DataA1", "1");
		element.setField("Area1", "100");
		element.setField("BuffID1", "B000");
		objectData.put("A001", element);
		final CAbilityData aliasData = new CAbilityData(objectData);
		final CAbilityType<?> type = aliasData.getAbilityType(War3ID.fromString("A001"));
		assertNotNull(type);
		assertEquals(War3ID.fromString("A001"), type.getAlias());
		assertEquals(War3ID.fromString("AHwe"), type.getCode());
		assertTrue(aliasData.createAbility(War3ID.fromString("A001"), HANDLE_ID)
				instanceof CAbilitySummonWaterElemental);
	}

		@Test
		public void blackArrowSummonRegistrationResolvesToItsClass() {
				final CAbilityData data = abilityData("ANbs");
				assertTrue(data.createAbility(War3ID.fromString("ANbs"), HANDLE_ID)
						instanceof CAbilityBlackArrowSummon);
		}

		@Test
		public void unregisteredHeroSkillStaysEmpty() {
		final CAbilityData data = abilityData("AHwe");
		assertNull(data.getAbilityType(CUSTOM_ALIAS));
		assertTrue(data.createAbility(CUSTOM_ALIAS, HANDLE_ID) instanceof CAbilityGenericDoNothing);
	}
}
