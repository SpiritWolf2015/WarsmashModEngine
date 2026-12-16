package com.etheller.warsmash.parsers.w3x.w3i;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import com.etheller.warsmash.util.ParseUtils;
import com.etheller.warsmash.util.War3ID;
import com.google.common.io.LittleEndianDataInputStream;
import com.google.common.io.LittleEndianDataOutputStream;

import org.junit.jupiter.api.Test;

/** 职责：用内存小端流验证 W3I 值对象的字段往返、写出字节数、默认值与版本边界。 */
public class W3iValueObjectRoundTripTest {

	private static LittleEndianDataOutputStream output(final ByteArrayOutputStream bytes) {
		return new LittleEndianDataOutputStream(bytes);
	}

	private static LittleEndianDataInputStream input(final byte[] bytes) {
		return new LittleEndianDataInputStream(new ByteArrayInputStream(bytes));
	}

	private static void text(final LittleEndianDataOutputStream stream, final String value) throws IOException {
		stream.write(value.getBytes(StandardCharsets.UTF_8));
		stream.write(0);
	}

	@Test
	public void forceRoundTripsFieldsAndByteLength() throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = output(bytes);
		out.writeInt(0x00000011);
		out.writeInt(0x0000000F);
		text(out, "Alliance");
		final byte[] data = bytes.toByteArray();
		final Force force = new Force();
		force.load(input(data));
		assertEquals(0x11L, force.getFlags());
		assertEquals(0x0FL, force.getPlayerMasks());
		assertEquals("Alliance", force.getName());
		assertEquals(9 + "Alliance".length(), force.getByteLength());
		assertEquals(data.length, force.getByteLength());

		final ByteArrayOutputStream saved = new ByteArrayOutputStream();
		force.save(output(saved));
		assertArrayEquals(data, saved.toByteArray());
	}

	@Test
	public void playerRoundTripsAtVersionBoundaries() throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = output(bytes);
		out.writeInt(3);
		out.writeInt(1);
		out.writeInt(2);
		out.writeInt(1);
		text(out, "Player 3");
		out.writeFloat(1.5f);
		out.writeFloat(-2.25f);
		out.writeInt(0x10);
		out.writeInt(0x20);
		out.writeInt(0x30);
		out.writeInt(0x40);
		final byte[] data = bytes.toByteArray();
		final Player player = new Player();
		player.load(input(data), 31);
		assertEquals(3, player.getId());
		assertEquals(1, player.getType());
		assertEquals(2, player.getRace());
		assertEquals(1, player.getIsFixedStartPosition());
		assertEquals("Player 3", player.getName());
		assertEquals(1.5f, player.getStartLocation()[0]);
		assertEquals(-2.25f, player.getStartLocation()[1]);
		assertEquals(0x10L, player.getAllyLowPriorities());
		assertEquals(0x20L, player.getAllyHighPriorities());
		assertEquals(0x30L, player.getEnemyLowPrioritiesFlags());
		assertEquals(0x40L, player.getEnemyHighPrioritiesFlags());
		assertEquals(33 + "Player 3".length(), player.getByteLength());

		final ByteArrayOutputStream saved = new ByteArrayOutputStream();
		player.save(output(saved));
		assertEquals(player.getByteLength(), saved.size());
		final Player reloaded = new Player();
		reloaded.load(input(saved.toByteArray()), 25);
		assertEquals("Player 3", reloaded.getName());
		assertEquals(0L, reloaded.getEnemyLowPrioritiesFlags());
		assertEquals(0L, reloaded.getEnemyHighPrioritiesFlags());
	}

	@Test
	public void randomItemAndSetRoundTripCountsAndBytes() throws Exception {
		final RandomItem item = new RandomItem();
		item.setChance(25);
		item.setId(War3ID.fromString("pghe"));
		final ByteArrayOutputStream itemBytes = new ByteArrayOutputStream();
		item.save(output(itemBytes));
		assertEquals(8, itemBytes.size());
		final RandomItem itemAgain = new RandomItem();
		itemAgain.load(input(itemBytes.toByteArray()));
		assertEquals(25, itemAgain.getChance());
		assertEquals(War3ID.fromString("pghe"), itemAgain.getId());

		final RandomItemSet set = new RandomItemSet();
		set.getItems().add(item);
		set.getItems().add(itemAgain);
		assertEquals(4 + (2 * 8), set.getByteLength());
		final ByteArrayOutputStream setBytes = new ByteArrayOutputStream();
		set.save(output(setBytes));
		assertEquals(set.getByteLength(), setBytes.size());
		final RandomItemSet loadedSet = new RandomItemSet();
		loadedSet.load(input(setBytes.toByteArray()));
		assertEquals(2, loadedSet.getItems().size());
		assertEquals(25, loadedSet.getItems().get(1).getChance());
		assertEquals(War3ID.fromString("pghe"), loadedSet.getItems().get(0).getId());
	}

	@Test
	public void randomItemTableRoundTripsNestedSets() throws Exception {
		final RandomItemTable table = new RandomItemTable();
		table.setId(War3ID.fromString("itmt"));
		table.setName("Loot");
		final RandomItemSet set = new RandomItemSet();
		final RandomItem item = new RandomItem();
		item.setChance(50);
		item.setId(War3ID.fromString("pgma"));
		set.getItems().add(item);
		table.getSets().add(set);
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		table.save(output(bytes));
		assertEquals(table.getByteLength(), bytes.size());
		final RandomItemTable loaded = new RandomItemTable();
		loaded.load(input(bytes.toByteArray()));
		assertEquals(War3ID.fromString("itmt"), loaded.getId());
		assertEquals("Loot", loaded.getName());
		assertEquals(1, loaded.getSets().size());
		assertEquals(50, loaded.getSets().get(0).getItems().get(0).getChance());
		final ByteArrayOutputStream savedAgain = new ByteArrayOutputStream();
		loaded.save(output(savedAgain));
		assertArrayEquals(bytes.toByteArray(), savedAgain.toByteArray());
	}

	@Test
	public void randomUnitTableAndAvailabilityChangesRoundTripBytes() throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = output(bytes);
		out.writeInt(7);
		text(out, "Table");
		out.writeInt(2);
		out.writeInt(0);
		out.writeInt(1);
		out.writeInt(1);
		out.writeInt(10);
		ParseUtils.writeWar3ID(out, War3ID.fromString("hfoo"));
		ParseUtils.writeWar3ID(out, War3ID.fromString("hbar"));
		final RandomUnitTable table = new RandomUnitTable();
		table.load(input(bytes.toByteArray()));
		final ByteArrayOutputStream saved = new ByteArrayOutputStream();
		table.save(output(saved));
		assertEquals(table.getByteLength(), saved.size());
		assertArrayEquals(bytes.toByteArray(), saved.toByteArray());

		final ByteArrayOutputStream techBytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream techOut = output(techBytes);
		ParseUtils.writeUInt32(techOut, 0x0FL);
		ParseUtils.writeWar3ID(techOut, War3ID.fromString("Rhan"));
		final TechAvailabilityChange tech = new TechAvailabilityChange();
		tech.load(input(techBytes.toByteArray()));
		final ByteArrayOutputStream techSaved = new ByteArrayOutputStream();
		tech.save(output(techSaved));
		assertEquals(8, techSaved.size());
		assertArrayEquals(techBytes.toByteArray(), techSaved.toByteArray());

		final ByteArrayOutputStream upgradeBytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream upgradeOut = output(upgradeBytes);
		ParseUtils.writeUInt32(upgradeOut, 0xFFL);
		ParseUtils.writeWar3ID(upgradeOut, War3ID.fromString("Rhme"));
		upgradeOut.writeInt(3);
		upgradeOut.writeInt(2);
		final UpgradeAvailabilityChange upgrade = new UpgradeAvailabilityChange();
		upgrade.load(input(upgradeBytes.toByteArray()));
		final ByteArrayOutputStream upgradeSaved = new ByteArrayOutputStream();
		upgrade.save(output(upgradeSaved));
		assertEquals(16, upgradeSaved.size());
		assertArrayEquals(upgradeBytes.toByteArray(), upgradeSaved.toByteArray());
	}

	@Test
	public void flagConstantsKeepDocumentedBitValues() {
		assertEquals(0x0001, Flag.ALLIED);
		assertEquals(0x0002, Flag.ALLIED_VICTORY);
		assertEquals(0x0008, Flag.SHARE_VISION);
		assertEquals(0x0010, Flag.SHARE_UNIT_CONTROL);
		assertEquals(0x0020, Flag.SHARE_ADV_UNIT_CONTROL);
		assertEquals(0x0001, War3MapW3iFlags.HIDE_MINIMAP_IN_PREVIEW_SCREENS);
		assertEquals(0x0040, War3MapW3iFlags.USE_CUSTOM_FORCES);
		assertEquals(0x0800, War3MapW3iFlags.SHOW_WATER_WAVES_ON_CLIFF_SHORES);
		assertEquals(0x1000, War3MapW3iFlags.SHOW_WATER_WAVES_ON_ROLLING_SHORES);
	}
}
