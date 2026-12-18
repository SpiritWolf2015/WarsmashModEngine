package com.etheller.warsmash.parsers.w3x;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import com.etheller.warsmash.parsers.w3x.w3e.Corner;
import com.etheller.warsmash.parsers.w3x.w3e.War3MapW3e;
import com.etheller.warsmash.parsers.w3x.w3r.Region;
import com.etheller.warsmash.parsers.w3x.w3r.War3MapW3r;
import com.etheller.warsmash.parsers.w3x.wpm.War3MapWpm;
import com.etheller.warsmash.util.ParseUtils;
import com.etheller.warsmash.util.War3ID;
import com.google.common.io.LittleEndianDataInputStream;
import com.google.common.io.LittleEndianDataOutputStream;

import org.junit.jupiter.api.Test;

/** 职责：用内存小端流验证 w3r / wpm / w3e 小格式文件的加载、写出与默认值分派。 */
public class W3xSmallFormatRoundTripTest {

	@Test
	public void regionsRoundTripThroughLittleEndianStream() throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(bytes);
		out.writeInt(5);
		out.writeInt(2);
		writeRegion(out, 1f, 2f, 3f, 4f, "First", 7, "RAIN", "AmbientA", new short[] { 1, 2, 3, 4 });
		writeRegion(out, -1f, -2f, -3f, -4f, "Second", 9, "SNOW", "AmbientB", new short[] { 5, 6, 7, 8 });
		out.flush();
		final War3MapW3r loaded = new War3MapW3r(input(bytes));
		assertEquals(5, loaded.getVersion());
		assertEquals(2, loaded.getRegions().size());
		final Region first = loaded.getRegions().get(0);
		assertEquals(1f, first.getLeft(), 0.0001f);
		assertEquals(2f, first.getBottom(), 0.0001f);
		assertEquals(3f, first.getRight(), 0.0001f);
		assertEquals(4f, first.getTop(), 0.0001f);
		assertEquals("First", first.getName());
		assertEquals(7, first.getCreationNumber());
		assertEquals(War3ID.fromString("RAIN"), first.getWeatherId());
		assertEquals("AmbientA", first.getAmbientId());
		assertArrayEquals(new short[] { 1, 2, 3, 4 }, first.getColor());
		assertEquals(-4f, loaded.getRegions().get(1).getTop(), 0.0001f);
		first.setLeft(10f);
		first.setBottom(11f);
		first.setRight(12f);
		first.setTop(13f);
		first.setName("Renamed");
		first.setCreationNumber(14);
		first.setWeatherId(War3ID.fromString("WIND"));
		first.setAmbientId("AmbientC");
		final ByteArrayOutputStream saved = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream saveOut = new LittleEndianDataOutputStream(saved);
		loaded.setVersion(6);
		loaded.save(saveOut);
		saveOut.flush();
		final War3MapW3r reloaded = new War3MapW3r(input(saved));
		assertEquals(6, reloaded.getVersion());
		assertEquals("Renamed", reloaded.getRegions().get(0).getName());
		assertEquals(10f, reloaded.getRegions().get(0).getLeft(), 0.0001f);
		assertEquals("AmbientC", reloaded.getRegions().get(0).getAmbientId());
		assertTrue(new War3MapW3r(null).getRegions().isEmpty());
	}

	@Test
	public void pathingMapLoadsMagicAndRoundTrips() throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(bytes);
		ParseUtils.writeWar3ID(out, War3ID.fromString("MP3W"));
		out.writeInt(1);
		ParseUtils.writeInt32Array(out, new int[] { 2, 2 });
		ParseUtils.writeUInt8Array(out, new short[] { 0, 1, 2, 3 });
		out.flush();
		final War3MapWpm loaded = new War3MapWpm(input(bytes));
		assertEquals(1, loaded.getVersion());
		assertArrayEquals(new int[] { 2, 2 }, loaded.getSize());
		assertArrayEquals(new short[] { 0, 1, 2, 3 }, loaded.getPathing());
		final ByteArrayOutputStream saved = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream saveOut = new LittleEndianDataOutputStream(saved);
		loaded.setVersion(2);
		loaded.setPathing(new short[] { 4, 5, 6, 7 });
		loaded.save(saveOut, null);
		saveOut.flush();
		final War3MapWpm reloaded = new War3MapWpm(input(saved));
		assertEquals(2, reloaded.getVersion());
		assertArrayEquals(new short[] { 4, 5, 6, 7 }, reloaded.getPathing());
		final ByteArrayOutputStream wrong = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream wrongOut = new LittleEndianDataOutputStream(wrong);
		ParseUtils.writeWar3ID(wrongOut, War3ID.fromString("XXXX"));
		wrongOut.flush();
		final War3MapWpm rejected = new War3MapWpm(input(wrong));
		assertEquals(0, rejected.getVersion());
		assertNull(rejected.getPathing());
		assertTrue(new War3MapWpm(null).getSize().length == 2);
	}

	@Test
	public void environmentLoadsTilesetsAndCorners() throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(bytes);
		ParseUtils.writeWar3ID(out, War3ID.fromString("W3E!"));
		out.writeInt(11);
		out.write('L');
		out.writeInt(1);
		ParseUtils.writeUInt32(out, 1);
		ParseUtils.writeWar3ID(out, War3ID.fromString("Ldrt"));
		ParseUtils.writeUInt32(out, 1);
		ParseUtils.writeWar3ID(out, War3ID.fromString("CLDI"));
		ParseUtils.writeInt32Array(out, new int[] { 2, 1 });
		ParseUtils.writeFloatArray(out, new float[] { 1.5f, 2.5f });
		writeCorner(out, 1f, 2f, 0x10, 0x20, 0x40, 0x80, 3, 5, 7, 9, 2);
		writeCorner(out, -1f, -2f, 0, 0, 0, 0, 1, 0, 0, 0, 0);
		out.flush();
		final War3MapW3e loaded = new War3MapW3e(input(bytes));
		assertEquals(11, loaded.getVersion());
		assertEquals('L', loaded.getTileset());
		assertEquals(1, loaded.getHasCustomTileset());
		assertEquals(War3ID.fromString("Ldrt"), loaded.getGroundTiles().get(0));
		assertEquals(War3ID.fromString("CLDI"), loaded.getCliffTiles().get(0));
		assertArrayEquals(new int[] { 2, 1 }, loaded.getMapSize());
		assertEquals(1.5f, loaded.getCenterOffset()[0], 0.0001f);
		assertEquals(2.5f, loaded.getCenterOffset()[1], 0.0001f);
		assertEquals(2, loaded.getCorners()[0].length);
		final Corner corner = loaded.getCorners()[0][0];
		assertEquals(1f, corner.getGroundHeight(), 0.0001f);
		assertEquals(2f, corner.getWaterHeight(), 0.0001f);
		assertEquals(16, corner.getRamp());
		assertEquals(32, corner.getBlight());
		assertEquals(64, corner.getWater());
		assertEquals(128, corner.getBoundary());
		assertEquals(3, corner.getGroundTexture());
		assertEquals(5, corner.getCliffVariation());
		assertEquals(7, corner.getGroundVariation());
		assertEquals(9, corner.getCliffTexture());
		assertEquals(2, corner.getLayerHeight());
		assertTrue(corner.isRamp());
		assertTrue(corner.setBlight(false));
		assertTrue(!corner.setBlight(false));
		corner.setRamp(0);
		corner.setCliffTexture(4);
		corner.setWaterHeight(3f);
		assertEquals(1f, corner.computeFinalGroundHeight(), 0.0001f);
		assertEquals(4f, corner.computeFinalWaterHeight(1f), 0.0001f);
		final Corner copied = new Corner(corner);
		assertEquals(copied.getGroundHeight(), corner.getGroundHeight(), 0.0001f);
		assertNotNull(new Corner());
		assertEquals(37 + 4 + 4 + 14, loaded.getByteLength());
		final ByteArrayOutputStream saved = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream saveOut = new LittleEndianDataOutputStream(saved);
		loaded.save(saveOut);
		saveOut.flush();
		final War3MapW3e reloaded = new War3MapW3e(input(saved));
		assertEquals(11, reloaded.getVersion());
		assertEquals(0, reloaded.getCorners()[0][0].getRamp());
		assertEquals(3f, reloaded.getCorners()[0][0].getWaterHeight(), 0.0001f);
		assertNull(new War3MapW3e(null).getCorners());
	}

	private static LittleEndianDataInputStream input(final ByteArrayOutputStream bytes) {
		return new LittleEndianDataInputStream(new ByteArrayInputStream(bytes.toByteArray()));
	}

	private static void writeRegion(final LittleEndianDataOutputStream out, final float left, final float bottom,
			final float right, final float top, final String name, final int creationNumber, final String weatherId,
			final String ambientId, final short[] color) throws Exception {
		out.writeFloat(left);
		out.writeFloat(bottom);
		out.writeFloat(right);
		out.writeFloat(top);
		ParseUtils.writeWithNullTerminator(out, name);
		out.writeInt(creationNumber);
		ParseUtils.writeWar3ID(out, War3ID.fromString(weatherId));
		ParseUtils.writeWithNullTerminator(out, ambientId);
		ParseUtils.writeUInt8Array(out, color);
	}

	private static void writeCorner(final LittleEndianDataOutputStream out, final float groundHeight,
			final float waterHeight, final int ramp, final int blight, final int water, final int boundary,
			final int groundTexture, final int cliffVariation, final int groundVariation, final int cliffTexture,
			final int layerHeight) throws Exception {
		out.writeShort((short) ((groundHeight * 512f) + 8192f));
		out.writeShort((short) ((int) ((waterHeight * 512f) + 8192f)));
		ParseUtils.writeUInt8(out, (short) (ramp | blight | water | boundary | groundTexture));
		ParseUtils.writeUInt8(out, (short) ((cliffVariation << 5) | groundVariation));
		ParseUtils.writeUInt8(out, (short) ((cliffTexture << 4) + layerHeight));
	}
}
