package com.etheller.warsmash.parsers.w3x.w3i;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import com.etheller.warsmash.util.ParseUtils;
import com.etheller.warsmash.util.War3ID;
import com.google.common.io.LittleEndianDataInputStream;
import com.google.common.io.LittleEndianDataOutputStream;

import org.junit.jupiter.api.Test;

/** 职责：用内存小端流装配完整 W3I 地图信息，断言版本分支字段往返、写出字节数与标志位判定。 */
public class War3MapW3iRoundTripTest {

	private static LittleEndianDataOutputStream output(final ByteArrayOutputStream bytes) {
		return new LittleEndianDataOutputStream(bytes);
	}

	private static LittleEndianDataInputStream input(final byte[] bytes) {
		return new LittleEndianDataInputStream(new ByteArrayInputStream(bytes));
	}

	private static void text(final LittleEndianDataOutputStream out, final String value) throws IOException {
		out.write(value.getBytes(StandardCharsets.UTF_8));
		out.write(0);
	}

	private static void writeHeader(final LittleEndianDataOutputStream out, final int version) throws IOException {
		out.writeInt(version);
		out.writeInt(3);
		out.writeInt(6050);
		if (version > 27) {
			out.writeInt(1);
			out.writeInt(27);
			out.writeInt(0);
			out.writeInt(6050);
		}
		text(out, "Map");
		text(out, "Author");
		text(out, "Description");
		text(out, "1-4");
		for (int index = 0; index < 8; index++) {
			out.writeFloat(index + 0.5f);
		}
		for (int index = 0; index < 4; index++) {
			out.writeInt(index + 1);
		}
		out.writeInt(64);
		out.writeInt(96);
		ParseUtils.writeUInt32(out, 0x45L);
		out.write('A');
		out.writeInt(0);
		if (version > 24) {
			text(out, "");
		}
		text(out, "Loading");
		text(out, "Title");
		text(out, "Subtitle");
		out.writeInt(0);
		if (version > 24) {
			text(out, "");
		}
		text(out, "Prologue");
		text(out, "PTitle");
		text(out, "PSubtitle");
		if (version > 24) {
			out.writeInt(1);
			out.writeFloat(100f);
			out.writeFloat(200f);
			out.writeFloat(0.5f);
			out.write(new byte[] { 0x11, 0x22, 0x33, 0x44 });
			out.writeInt(7);
			text(out, "");
			out.write('L');
			out.write(new byte[] { 1, 2, 3, 4 });
		}
		if (version > 27) {
			out.write(new byte[] { 5, 6, 7, 8 });
		}
		if (version > 30) {
			ParseUtils.writeUInt32(out, 3L);
			ParseUtils.writeUInt32(out, 99L);
		}
	}

	private static void writeEmptyTail(final LittleEndianDataOutputStream out, final int version) throws IOException {
		out.writeInt(0);
		out.writeInt(0);
		out.writeInt(0);
		out.writeInt(0);
		out.writeInt(0);
		if (version > 24) {
			out.writeInt(0);
		}
	}

	@Test
	public void version25RoundTripsAllHeaderFieldsAndRecords() throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = output(bytes);
		writeHeader(out, 25);
		out.writeInt(1);
		out.writeInt(4);
		out.writeInt(1);
		out.writeInt(2);
		out.writeInt(1);
		text(out, "Player 4");
		out.writeFloat(1f);
		out.writeFloat(2f);
		ParseUtils.writeUInt32(out, 1L);
		ParseUtils.writeUInt32(out, 2L);
		out.writeInt(1);
		ParseUtils.writeUInt32(out, 0x0FL);
		ParseUtils.writeUInt32(out, 0x03L);
		text(out, "Force");
		out.writeInt(1);
		ParseUtils.writeUInt32(out, 7L);
		ParseUtils.writeWar3ID(out, War3ID.fromString("Rhme"));
		out.writeInt(2);
		out.writeInt(1);
		out.writeInt(1);
		ParseUtils.writeUInt32(out, 8L);
		ParseUtils.writeWar3ID(out, War3ID.fromString("Rhan"));
		out.writeInt(1);
		out.writeInt(9);
		text(out, "Units");
		out.writeInt(1);
		out.writeInt(0);
		ParseUtils.writeUInt32(out, 1L);
		out.writeInt(25);
		ParseUtils.writeWar3ID(out, War3ID.fromString("hfoo"));
		out.writeInt(1);
		ParseUtils.writeWar3ID(out, War3ID.fromString("itmt"));
		text(out, "Loot");
		ParseUtils.writeUInt32(out, 0L);
		final byte[] data = bytes.toByteArray();
		final War3MapW3i info = new War3MapW3i(input(data));

		assertEquals(25, info.getVersion());
		assertEquals(3, info.getSaves());
		assertEquals(6050, info.getEditorVersion());
		assertEquals(0, info.getGameVersionMajor());
		assertEquals("Map", info.getName());
		assertEquals("Author", info.getAuthor());
		assertEquals("Description", info.getDescription());
		assertEquals("1-4", info.getRecommendedPlayers());
		assertEquals(0.5f, info.getCameraBounds()[0]);
		assertEquals(7.5f, info.getCameraBounds()[7]);
		assertEquals(4, info.getCameraBoundsComplements()[3]);
		assertEquals(64, info.getPlayableSize()[0]);
		assertEquals(96, info.getPlayableSize()[1]);
		assertEquals(0x45L, info.getFlags());
		assertTrue(info.hasFlag(War3MapW3iFlags.HIDE_MINIMAP_IN_PREVIEW_SCREENS));
		assertTrue(info.hasFlag(War3MapW3iFlags.MELEE_MAP));
		assertTrue(info.hasFlag(War3MapW3iFlags.USE_CUSTOM_FORCES));
		assertFalse(info.hasFlag(War3MapW3iFlags.MODIFY_ALLY_PRIORITIES));
		assertEquals('A', info.getTileset());
		assertEquals(0, info.getCampaignBackground());
		assertEquals("", info.getLoadingScreenModel());
		assertEquals("Loading", info.getLoadingScreenText());
		assertEquals("Title", info.getLoadingScreenTitle());
		assertEquals("Subtitle", info.getLoadingScreenSubtitle());
		assertEquals(0, info.getGameDataSet());
		assertEquals("", info.getPrologueScreenModel());
		assertEquals("Prologue", info.getPrologueScreenText());
		assertEquals("PTitle", info.getPrologueScreenTitle());
		assertEquals("PSubtitle", info.getPrologueScreenSubtitle());
		assertEquals(1, info.getUseTerrainFog());
		assertEquals(100f, info.getFogHeight()[0]);
		assertEquals(200f, info.getFogHeight()[1]);
		assertEquals(0.5f, info.getFogDensity());
		assertEquals(0x11, info.getFogColor()[0]);
		assertEquals(0x44, info.getFogColor()[3]);
		assertEquals(7, info.getGlobalWeather());
		assertEquals("", info.getSoundEnvironment());
		assertEquals('L', info.getLightEnvironmentTileset());
		assertEquals(4, info.getWaterVertexColor()[3]);
		assertEquals(0, info.getUnknown2()[0]);
		assertEquals(0L, info.getSupportedModes());
		assertEquals(-1L, info.getGameDataVersion());
		assertEquals(1, info.getPlayers().size());
		assertEquals("Player 4", info.getPlayers().get(0).getName());
		assertEquals(1, info.getForces().size());
		assertEquals("Force", info.getForces().get(0).getName());
		assertEquals(0x0FL, info.getForces().get(0).getFlags());
		assertEquals(1, info.getUpgradeAvailabilityChanges().size());
		assertEquals(1, info.getTechAvailabilityChanges().size());
		assertEquals(1, info.getRandomUnitTables().size());
		assertEquals(1, info.getRandomItemTables().size());
		assertEquals("Loot", info.getRandomItemTables().get(0).getName());
		assertEquals(data.length, info.getByteLength());

		info.setGameDataSet(9);
		info.setSupportedModes(5);
		info.setGameDataVersion(6);
		assertEquals(9, info.getGameDataSet());
		assertEquals(5L, info.getSupportedModes());
		assertEquals(6L, info.getGameDataVersion());
		final ByteArrayOutputStream saved = new ByteArrayOutputStream();
		info.save(output(saved));
		assertEquals(data.length, saved.size());
		final War3MapW3i reloaded = new War3MapW3i(input(saved.toByteArray()));
		assertEquals("Map", reloaded.getName());
		assertEquals(9, reloaded.getGameDataSet());
		assertEquals(1, reloaded.getPlayers().size());
		assertEquals(1, reloaded.getRandomItemTables().size());
	}

	@Test
	public void version31HeaderBranchesRoundTrip() throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = output(bytes);
		writeHeader(out, 31);
		writeEmptyTail(out, 31);
		final byte[] data = bytes.toByteArray();
		final War3MapW3i info = new War3MapW3i(input(data));
		assertEquals(31, info.getVersion());
		assertEquals(1, info.getGameVersionMajor());
		assertEquals(27, info.getGameVersionMinor());
		assertEquals(0, info.getCampaignBackground());
		assertEquals(5, info.getUnknown2()[0]);
		assertEquals(8, info.getUnknown2()[3]);
		assertEquals(3L, info.getSupportedModes());
		assertEquals(99L, info.getGameDataVersion());
		assertTrue(info.getPlayers().isEmpty());
		assertTrue(info.getForces().isEmpty());
		assertEquals(213, info.getByteLength());
		assertEquals(241, data.length);

		final ByteArrayOutputStream saved = new ByteArrayOutputStream();
		info.save(output(saved));
		assertEquals(data.length, saved.size());
		final War3MapW3i reloaded = new War3MapW3i(input(saved.toByteArray()));
		assertEquals(1, reloaded.getGameVersionMajor());
		assertEquals(8, reloaded.getUnknown2()[3]);
		assertEquals(99L, reloaded.getGameDataVersion());
	}

	@Test
	public void nullStreamKeepsDocumentedDefaults() throws Exception {
		final War3MapW3i info = new War3MapW3i(null);
		assertEquals(0, info.getVersion());
		assertEquals('A', info.getTileset());
		assertEquals(0L, info.getSupportedModes());
		assertEquals(0L, info.getGameDataVersion());
		assertTrue(info.getPlayers().isEmpty());
		assertFalse(info.hasFlag(War3MapW3iFlags.MELEE_MAP));
	}
}
