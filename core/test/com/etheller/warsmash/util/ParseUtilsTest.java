package com.etheller.warsmash.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import com.google.common.io.LittleEndianDataInputStream;
import com.google.common.io.LittleEndianDataOutputStream;

import org.junit.jupiter.api.Test;

/** 职责：验证小端读写工具的无符号边界、定长数组往返与字符串终止约定。 */
public class ParseUtilsTest {

	private static LittleEndianDataInputStream input(final ByteArrayOutputStream bytes) throws Exception {
		return new LittleEndianDataInputStream(new ByteArrayInputStream(bytes.toByteArray()));
	}

	@Test
	public void unsignedIntegersKeepFullRange() throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(bytes);
		ParseUtils.writeUInt32(out, 0L);
		ParseUtils.writeUInt32(out, 0xFFFFFFFFL);
		ParseUtils.writeUInt16(out, 0);
		ParseUtils.writeUInt16(out, 0xFFFF);
		ParseUtils.writeUInt8(out, (short) 0);
		ParseUtils.writeUInt8(out, (short) 0xFF);
		out.flush();

		final LittleEndianDataInputStream in = input(bytes);
		assertEquals(0L, ParseUtils.readUInt32(in));
		assertEquals(0xFFFFFFFFL, ParseUtils.readUInt32(in));
		assertEquals(0, ParseUtils.readUInt16(in));
		assertEquals(0xFFFF, ParseUtils.readUInt16(in));
		assertEquals((short) 0, ParseUtils.readUInt8(in));
		assertEquals((short) 255, ParseUtils.readUInt8(in));
	}

	@Test
	public void fixedArraysRoundTrip() throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(bytes);
		final float[] floats = new float[] { -1.5f, 0f, 3.25f };
		final long[] uint32s = new long[] { 0L, 1L, 0xFFFFFFFFL };
		final int[] int32s = new int[] { Integer.MIN_VALUE, 0, Integer.MAX_VALUE };
		final int[] uint16s = new int[] { 0, 1, 0xFFFF };
		final short[] uint8s = new short[] { 0, 1, 255 };
		ParseUtils.writeFloatArray(out, floats);
		ParseUtils.writeUInt32Array(out, uint32s);
		ParseUtils.writeInt32Array(out, int32s);
		ParseUtils.writeUInt16Array(out, uint16s);
		ParseUtils.writeUInt8Array(out, uint8s);
		out.flush();

		final LittleEndianDataInputStream in = input(bytes);
		assertArrayEquals(floats, ParseUtils.readFloatArray(in, floats.length), 0f);
		assertArrayEquals(uint32s, ParseUtils.readUInt32Array(in, uint32s.length));
		assertArrayEquals(int32s, ParseUtils.readInt32Array(in, int32s.length));
		assertArrayEquals(uint16s, ParseUtils.readUInt16Array(in, uint16s.length));
		assertArrayEquals(uint8s, ParseUtils.readUInt8Array(in, uint8s.length));
	}

	@Test
	public void callerSuppliedArraysAreFilledInPlace() throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(bytes);
		ParseUtils.writeFloatArray(out, new float[] { 1f, 2f });
		ParseUtils.writeUInt32Array(out, new long[] { 7L, 8L });
		ParseUtils.writeInt32Array(out, new int[] { -3, 4 });
		ParseUtils.writeUInt16Array(out, new int[] { 5, 6 });
		ParseUtils.writeUInt8Array(out, new short[] { 9, 10 });
		out.flush();

		final LittleEndianDataInputStream in = input(bytes);
		final float[] floats = new float[2];
		final long[] uint32s = new long[2];
		final int[] int32s = new int[2];
		final int[] uint16s = new int[2];
		final short[] uint8s = new short[2];
		ParseUtils.readFloatArray(in, floats);
		ParseUtils.readUInt32Array(in, uint32s);
		ParseUtils.readInt32Array(in, int32s);
		ParseUtils.readUInt16Array(in, uint16s);
		ParseUtils.readUInt8Array(in, uint8s);
		assertArrayEquals(new float[] { 1f, 2f }, floats, 0f);
		assertArrayEquals(new long[] { 7L, 8L }, uint32s);
		assertArrayEquals(new int[] { -3, 4 }, int32s);
		assertArrayEquals(new int[] { 5, 6 }, uint16s);
		assertArrayEquals(new short[] { 9, 10 }, uint8s);
	}

	@Test
	public void war3IdAndNullTerminatedStringRoundTrip() throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(bytes);
		final War3ID id = War3ID.fromString("hfoo");
		ParseUtils.writeWar3ID(out, id);
		ParseUtils.writeWithNullTerminator(out, "Footman");
		out.flush();

		final LittleEndianDataInputStream in = input(bytes);
		assertEquals(id, ParseUtils.readWar3ID(in));
		assertEquals("Footman", ParseUtils.readUntilNull(in));
	}

	@Test
	public void readStringStopsAtFirstNull() throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(bytes);
		out.write(new byte[] { 'A', 'B', 0, 'C' });
		out.flush();

		final LittleEndianDataInputStream in = input(bytes);
		assertEquals("AB", ParseUtils.readString(in, new byte[4]));
		assertEquals("", ParseUtils.readUntilNull(new LittleEndianDataInputStream(
				new ByteArrayInputStream(new byte[] { 0, 'x' }))));
	}

	@Test
	public void flippedRgbIsEquivalentToInPlaceFlip() {
		final float[] color = new float[] { 0.1f, 0.2f, 0.3f };
		final float[] flipped = ParseUtils.newFlippedRGB(color);
		assertArrayEquals(new float[] { 0.3f, 0.2f, 0.1f }, flipped, 0f);
		assertSame(color, ParseUtils.flipRGB(color));
		assertArrayEquals(flipped, color, 0f);
	}
}
