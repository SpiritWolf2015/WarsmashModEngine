package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.CAbilityAbilityBuilderActiveFlexTargetSimple;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.CAbilityAbilityBuilderActiveNoTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.CAbilityAbilityBuilderActiveNoTargetSimple;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.CAbilityAbilityBuilderActivePointTargetSimple;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.CAbilityAbilityBuilderActiveToggle;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.CAbilityAbilityBuilderActiveUnitTargetSimple;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABLocalStoreKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.AbilityBuilderGsonBuilder;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.types.impl.CAbilityTypeAbilityBuilderLevelData;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIdUtils;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

/** 职责：验证 castId 取值来自 OrderIds 权威字段名集合，且构造器允许缺省。 */
public class AbilityBuilderCastIdContractTest {

	private static final Gson GSON = AbilityBuilderGsonBuilder.create();

	private static final String EVIDENCE_PAIRS = "Adtn,detonate,Advm,devourmagic,AOeq,earthquake,Alsh,lightningshield,"
			+ "ANmo,monsoon,Apos,possession,ANrc,rainofchaos,Aclf,cloudoffog,Apsh,phaseshift,Auhf,unholyfrenzy,"
			+ "AIan,animatedead,AIrs,resurrection,ANdo,doom,ANin,inferno,AUin,inferno,ANpa,parasite,"
			+ "ANsl,soulpreservation,ANwm,wateryminion,Abtl,battlestations,AUfa,frostarmor,ANso,soulburn,"
			+ "AIre,itemrestore,AIha,itemhealaoe,AImr,itemmanarestoreaoe,AIra,itemrestoreaoe,AIpm,itemplacemine,"
			+ "AImo,itemmonsterlure,ANcr,chemicalrage,Aply,polymorph,AOhx,hex,AIwb,itemweb,Afla,flare,"
			+ "AIdi,itemdispelaoe,Auco,unstableconcoction,Acri,cripple,ANmr,mindrot,Aesn,sentinel,Acyc,cyclone,"
			+ "Aatk,attack,Aawa,awaken,Amov,move,Arev,revive,Arng,revenge,Afrz,freezingbreath,Ashs,shadowsight,"
			+ "AAns,neutralspell,AIdm,itemdamageaoe,AIri,itemrandomitem,AIrv,itemrevealmap,AItp,itemtownportal,"
			+ "ANdp,darkportal,Agra,grabtree,Amec,mechanicalcritter,AIrt,itemrecall,ANpr,preservation,"
			+ "AUds,darksummoning,Acmg,controlmagic,Adev,devour,Aspl,spiritlink,Asps,spellsteal,Atau,taunt,"
			+ "Auns,unsummon,AOhw,healingwave,Ahwd,healingward,ANto,tornado,Asta,stasistrap,Aprg,purge,"
			+ "Aens,ensnare,Aweb,web";

	private static final String NULL_GUARDED_FILES = "CAbilityAbilityBuilderGenericActive.java,"
			+ "CAbilityAbilityBuilderActiveFlexTargetSimple.java,"
			+ "CAbilityAbilityBuilderActiveNoTargetSimple.java,"
			+ "CAbilityAbilityBuilderActivePointTargetSimple.java,"
			+ "CAbilityAbilityBuilderActiveUnitTargetSimple.java";

	private static Set<String> orderIdFieldNames() {
		final Set<String> names = new HashSet<>();
		for (final Field field : OrderIds.class.getDeclaredFields()) {
			try {
				if (field.get(null) instanceof Integer) {
					names.add(field.getName());
				}
			}
			catch (final IllegalAccessException e) {
				throw new IllegalStateException(e);
			}
		}
		return names;
	}

	private static Map<String, String> configuredCastIds() throws Exception {
		final Path root = Path.of("assets", "abilityBehaviors");
		final List<Path> configs = new ArrayList<>();
		try (var directory = Files.newDirectoryStream(root)) {
			for (final Path config : directory) {
				configs.add(config);
			}
		}
		configs.sort(null);
		final Map<String, String> castIds = new HashMap<>();
		final Set<String> activeIds = new HashSet<>();
		for (final Path config : configs) {
			final AbilityBuilderFile file = GSON.fromJson(Files.readString(config), AbilityBuilderFile.class);
			assertNotNull(file.getAbilityList(), "configuration file must parse");
			for (final AbilityBuilderParser parser : file.getAbilityList()) {
				if (!parser.getType().name().startsWith("NORMAL_")) {
					continue;
				}
				for (final AbilityBuilderDupe dupe : parser.getIds()) {
					assertTrue(activeIds.add(dupe.getId()), "no code may be declared twice");
					if (dupe.getCastId() != null) {
						castIds.put(dupe.getId(), dupe.getCastId());
					}
				}
			}
		}
		assertEquals(217, activeIds.size(), "the active id count must be reproducible");
		return castIds;
	}

	@Test
	public void everyCastIdBelongsToTheAuthoritativeOrderNames() throws Exception {
		final Set<String> names = orderIdFieldNames();
		final Map<String, String> castIds = configuredCastIds();
		assertEquals(715, names.size(), "the order id name set must be reproducible");
		assertEquals(119, castIds.size(), "the configured cast id count must be reproducible");
		assertEquals(98, 217 - castIds.size(), "the missing cast id count must be reproducible");
		for (final Map.Entry<String, String> entry : castIds.entrySet()) {
			assertTrue(names.contains(entry.getValue()), "cast id must come from OrderIds for code "
					+ entry.getKey());
		}
	}

	@Test
	public void evidenceBasedCastIdsMatchTheAssetAnchors() throws Exception {
		final Map<String, String> castIds = configuredCastIds();
		final String[] pairs = EVIDENCE_PAIRS.split(",");
		assertEquals(69, pairs.length / 2, "the evidence based pair count must be reproducible");
		for (int i = 0; i < pairs.length; i += 2) {
			assertEquals(pairs[i + 1], castIds.get(pairs[i]), "cast id must match the asset anchor for code "
					+ pairs[i]);
			assertTrue(!pairs[i + 1].startsWith("_"), "evidence based cast id must be a lowercase order name");
		}
	}

	@Test
	public void constructorsGuardMissingCastIds() throws Exception {
		final Path directory = Path.of("src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/ability");
		for (final String name : NULL_GUARDED_FILES.split(",")) {
			final Path source = directory.resolve(name);
			assertTrue(Files.isRegularFile(source), "constructor source must exist: " + name);
			assertTrue(Files.readString(source).contains("if (config.getCastId() != null) {"),
					name + " must guard a missing cast id");
		}
		final Path toggle = directory.resolve("CAbilityAbilityBuilderActiveToggle.java");
		assertTrue(Files.isRegularFile(toggle), "toggle source must exist");
		assertTrue(Files.readString(toggle).contains("if (config.getUncastId() != null) {"),
				toggle + " must guard a missing uncast id");
	}

	private static AbilityBuilderConfiguration configuration(final String castId, final String uncastId) {
		final AbilityBuilderParser parser = new AbilityBuilderParser();
		final AbilityBuilderDupe dupe = new AbilityBuilderDupe();
		dupe.setId("Axxx");
		dupe.setCastId(castId);
		dupe.setUncastId(uncastId);
		return new AbilityBuilderConfiguration(parser, dupe);
	}

	private static Map<String, Object> localStore() {
		final Map<String, Object> localStore = new HashMap<>();
		localStore.put(ABLocalStoreKeys.ABILITYEDITORDATA, new Element("Axxx", new DataTable(null)));
		return localStore;
	}

	private static List<CAbilityTypeAbilityBuilderLevelData> levelData() {
		final List<CAbilityTypeAbilityBuilderLevelData> levelData = new ArrayList<>();
		levelData.add(new CAbilityTypeAbilityBuilderLevelData(EnumSet.noneOf(CTargetType.class), 0, 0, 0, 0, 0, 0,
				List.of(), List.of(), 0, List.of(), null, List.of()));
		return levelData;
	}

	@Test
	public void constructorsResolveMissingAndPresentCastIds() {
		final War3ID alias = War3ID.fromString("Axxx");
		final AbilityBuilderConfiguration missing = configuration(null, null);
		final AbilityBuilderConfiguration present = configuration("flamestrike", "unbearform");
		assertEquals(0, new CAbilityAbilityBuilderActiveNoTarget(0, alias, alias, List.of(), missing,
				localStore()).getBaseOrderId());
		assertEquals(OrderIds.flamestrike, new CAbilityAbilityBuilderActiveNoTarget(0, alias, alias, List.of(),
				present, localStore()).getBaseOrderId());
		assertEquals(0, new CAbilityAbilityBuilderActiveNoTargetSimple(0, alias, List.of(), missing,
				localStore()).getBaseOrderId());
		assertEquals(OrderIds.flamestrike, new CAbilityAbilityBuilderActiveNoTargetSimple(0, alias, List.of(),
				present, localStore()).getBaseOrderId());
		assertEquals(0, new CAbilityAbilityBuilderActiveFlexTargetSimple(0, alias, List.of(), missing,
				localStore()).getBaseOrderId());
		assertEquals(OrderIds.flamestrike, new CAbilityAbilityBuilderActiveFlexTargetSimple(0, alias, List.of(),
				present, localStore()).getBaseOrderId());
		assertEquals(0, new CAbilityAbilityBuilderActivePointTargetSimple(0, alias, List.of(), missing,
				localStore()).getBaseOrderId());
		assertEquals(OrderIds.flamestrike, new CAbilityAbilityBuilderActivePointTargetSimple(0, alias, List.of(),
				present, localStore()).getBaseOrderId());
		assertEquals(0, new CAbilityAbilityBuilderActiveUnitTargetSimple(0, alias, List.of(), missing,
				localStore()).getBaseOrderId());
		assertEquals(OrderIds.flamestrike, new CAbilityAbilityBuilderActiveUnitTargetSimple(0, alias, List.of(),
				present, localStore()).getBaseOrderId());
		assertEquals(0, new CAbilityAbilityBuilderActiveToggle(0, alias, alias, levelData(), missing,
				localStore()).getOffOrderId());
		assertEquals(OrderIds.unbearform, new CAbilityAbilityBuilderActiveToggle(0, alias, alias, levelData(),
				present, localStore()).getOffOrderId());
	}

	@Test
	public void unknownOrderNameResolvesToZero() {
		assertEquals(0, OrderIdUtils.getOrderId("notanorder"), "unknown order names resolve to zero");
	}
}
