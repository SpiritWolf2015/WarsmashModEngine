package com.etheller.warsmash.parsers.w3x.w3e;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import com.google.common.io.LittleEndianDataInputStream;
import com.google.common.io.LittleEndianDataOutputStream;

import org.junit.jupiter.api.Test;

/** 职责：用固定小端字节流验证地形角点的字段解码、写出字节数与可变标志位。 */
public class CornerContractTest {

	private static LittleEndianDataInputStream input(final ByteArrayOutputStream bytes) {
		return new LittleEndianDataInputStream(new ByteArrayInputStream(bytes.toByteArray()));
	}

	private static ByteArrayOutputStream fixedBytes() throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(bytes);
		out.writeShort((short) 9216);
		out.writeShort((short) 23808);
		out.writeByte(0xFA);
		out.writeByte(0xB1);
		out.writeByte(0x96);
		out.flush();
		return bytes;
	}

	private static Corner fixedCorner() throws Exception {
		final Corner corner = new Corner();
		corner.load(input(fixedBytes()));
		return corner;
	}

	private void assertFixedFields(final Corner corner) {
		assertEquals(2.0f, corner.getGroundHeight(), 0f);
		assertEquals(-1.5f, corner.getWaterHeight(), 0f);
		assertEquals(0x4000, corner.getMapEdge());
		assertEquals(16, corner.getRamp());
		assertTrue(corner.isRamp());
		assertEquals(32, corner.getBlight());
		assertEquals(64, corner.getWater());
		assertEquals(128, corner.getBoundary());
		assertEquals(10, corner.getGroundTexture());
		assertEquals(5, corner.getCliffVariation());
		assertEquals(17, corner.getGroundVariation());
		assertEquals(9, corner.getCliffTexture());
		assertEquals(6, corner.getLayerHeight());
		assertEquals(6.0f, corner.computeFinalGroundHeight(), 0f);
		assertEquals(-0.5f, corner.computeFinalWaterHeight(1.0f), 0f);
	}

	@Test
	public void cornerLoadsFixedLittleEndianBytes() throws Exception {
		final ByteArrayOutputStream bytes = fixedBytes();
		assertEquals(7, bytes.size());
		assertFixedFields(fixedCorner());
		assertEquals(0.0f, new Corner().getGroundHeight(), 0f);
		assertFalse(new Corner().isRamp());
	}

	@Test
	public void cornerSaveRoundTripsFlagsAndHeights() throws Exception {
		final ByteArrayOutputStream saved = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(saved);
		fixedCorner().save(out);
		out.flush();
		assertArrayEquals(new byte[] { 0, 0x24, 0, 0x5D, (byte) 0xFA, (byte) 0xB1, (byte) 0x96 },
				saved.toByteArray());
		final Corner loaded = new Corner();
		loaded.load(input(saved));
		assertFixedFields(loaded);
	}

	@Test
	public void cornerCopyConstructorAndSetters() throws Exception {
		final Corner copy = new Corner(fixedCorner());
		assertFixedFields(copy);
		assertFalse(copy.setBlight(true));
		assertTrue(copy.setBlight(false));
		assertEquals(0, copy.getBlight());
		assertTrue(copy.setBlight(true));
		assertEquals(32, copy.getBlight());
		copy.setRamp(0);
		assertFalse(copy.isRamp());
		copy.setCliffTexture(3);
		assertEquals(3, copy.getCliffTexture());
		copy.setWaterHeight(4.5f);
		assertEquals(4.5f, copy.getWaterHeight(), 0f);
		assertEquals(5.5f, copy.computeFinalWaterHeight(1.0f), 0f);
		assertEquals(6.0f, copy.computeFinalGroundHeight(), 0f);
	}
}
