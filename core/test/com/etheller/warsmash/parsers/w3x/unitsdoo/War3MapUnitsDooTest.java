package com.etheller.warsmash.parsers.w3x.unitsdoo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import com.etheller.warsmash.parsers.w3x.w3i.War3MapW3i;
import com.etheller.warsmash.util.War3ID;
import com.google.common.io.LittleEndianDataInputStream;
import com.google.common.io.LittleEndianDataOutputStream;

import org.junit.jupiter.api.Test;

/** 职责：验证预置单位文件在空流下的默认值、集合初值与内存字节数组的读写往返。 */
public class War3MapUnitsDooTest {

	private static LittleEndianDataInputStream input(final ByteArrayOutputStream bytes) {
		return new LittleEndianDataInputStream(new ByteArrayInputStream(bytes.toByteArray()));
	}

	@Test
	public void nullStreamKeepsDefaults() throws Exception {
		final War3MapUnitsDoo doo = new War3MapUnitsDoo(null, new War3MapW3i(null));
		assertEquals(8, doo.getVersion());
		assertNotNull(doo.getUnits());
		assertTrue(doo.getUnits().isEmpty());
		assertEquals(16, doo.getByteLength());
	}

	@Test
	public void emptyUnitsRoundTrip() throws Exception {
		final War3MapW3i information = new War3MapW3i(null);
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(bytes);
		new War3MapUnitsDoo(null, information).save(out, information);
		out.flush();
		assertEquals(16, bytes.size());
		assertEquals('W', bytes.toByteArray()[0]);
		assertEquals('3', bytes.toByteArray()[1]);
		assertEquals('d', bytes.toByteArray()[2]);
		assertEquals('o', bytes.toByteArray()[3]);

		final War3MapUnitsDoo loaded = new War3MapUnitsDoo(input(bytes), information);
		assertEquals(8, loaded.getVersion());
		assertTrue(loaded.getUnits().isEmpty());
		assertEquals(16, loaded.getByteLength());
	}

	@Test
	public void unitSettersRoundTrip() {
		final Unit unit = new Unit();
		unit.setId(War3ID.fromString("hfoo"));
		unit.setVariation(2);
		unit.setAngle(1.5f);
		unit.setFlags((short) 3);
		unit.setPlayer(4);
		unit.setUnknown(5);
		unit.setHitpoints(100);
		unit.setMana(50);
		unit.setDroppedItemTable(6);
		unit.setGoldAmount(500);
		unit.setTargetAcquisition(300f);
		unit.setHeroLevel(10);
		unit.setHeroStrength(20);
		unit.setHeroAgility(21);
		unit.setHeroIntelligence(22);
		unit.setRandomFlag(0);
		unit.setItemClass((short) 7);
		unit.setUnitGroup(8L);
		unit.setPositionInGroup(9L);
		unit.setCustomTeamColor(10);
		unit.setWaygate(11);
		unit.setCreationNumber(12);
		assertEquals(War3ID.fromString("hfoo"), unit.getId());
		assertEquals(2, unit.getVariation());
		assertEquals(1.5f, unit.getAngle(), 0f);
		assertEquals((short) 3, unit.getFlags());
		assertEquals(4, unit.getPlayer());
		assertEquals(5, unit.getUnknown());
		assertEquals(100, unit.getHitpoints());
		assertEquals(50, unit.getMana());
		assertEquals(6, unit.getDroppedItemTable());
		assertEquals(500, unit.getGoldAmount());
		assertEquals(300f, unit.getTargetAcquisition(), 0f);
		assertEquals(10, unit.getHeroLevel());
		assertEquals(20, unit.getHeroStrength());
		assertEquals(21, unit.getHeroAgility());
		assertEquals(22, unit.getHeroIntelligence());
		assertEquals(0, unit.getRandomFlag());
		assertEquals((short) 7, unit.getItemClass());
		assertEquals(8L, unit.getUnitGroup());
		assertEquals(9L, unit.getPositionInGroup());
		assertEquals(10, unit.getCustomTeamColor());
		assertEquals(11, unit.getWaygate());
		assertEquals(12, unit.getCreationNumber());
		assertNotNull(unit.getLocation());
		assertNotNull(unit.getScale());
		assertNotNull(unit.getLevel());
		assertTrue(unit.getDroppedItemSets().isEmpty());
		assertTrue(unit.getItemsInInventory().isEmpty());
		assertTrue(unit.getModifiedAbilities().isEmpty());
		assertTrue(unit.getRandomUnitTables().isEmpty());
	}

	@Test
	public void unitSaveAndLoadRoundTrip() throws Exception {
		final War3MapW3i information = new War3MapW3i(null);
		final Unit source = new Unit();
		source.setId(War3ID.fromString("hfoo"));
		source.setVariation(2);
		source.setAngle(1.5f);
		source.setPlayer(4);
		source.setHitpoints(100);
		source.setMana(50);
		source.setGoldAmount(500);
		source.setHeroLevel(10);
		source.setCustomTeamColor(6);
		source.setWaygate(7);
		source.setCreationNumber(8);
		source.getLocation()[0] = 10f;
		source.getScale()[1] = 2f;

		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(bytes);
		source.save(out, 8, information);
		out.flush();
		assertEquals(source.getByteLength(8), bytes.size());

		final Unit loaded = new Unit();
		loaded.load(input(bytes), 8, information);
		assertEquals(source.getId(), loaded.getId());
		assertEquals(source.getVariation(), loaded.getVariation());
		assertEquals(source.getAngle(), loaded.getAngle(), 0f);
		assertEquals(10f, loaded.getLocation()[0], 0f);
		assertEquals(2f, loaded.getScale()[1], 0f);
		assertEquals(source.getPlayer(), loaded.getPlayer());
		assertEquals(source.getHitpoints(), loaded.getHitpoints());
		assertEquals(source.getMana(), loaded.getMana());
		assertEquals(source.getGoldAmount(), loaded.getGoldAmount());
		assertEquals(source.getHeroLevel(), loaded.getHeroLevel());
		assertEquals(source.getCustomTeamColor(), loaded.getCustomTeamColor());
		assertEquals(source.getWaygate(), loaded.getWaygate());
		assertEquals(source.getCreationNumber(), loaded.getCreationNumber());
	}
}
