package com.hiveworkshop.rms.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import org.junit.jupiter.api.Test;

/** 职责：用固定容量小端缓冲验证 BinaryWriter 的定位、标量、数组、字符串与标签写出分支。 */
public class BinaryWriterContractTest {

	private static byte[] written(final BinaryWriter writer, final int length) {
		final ByteBuffer buffer = writer.buffer;
		final int end = buffer.position();
		buffer.position(0);
		final byte[] bytes = new byte[length];
		buffer.get(bytes, 0, length);
		buffer.position(end);
		return bytes;
	}

	@Test
	public void positionAndMoveExposeBufferState() {
		final BinaryWriter writer = new BinaryWriter(16);
		assertEquals(16, writer.remaining());
		assertEquals(0, writer.position());
		writer.writeInt32(1);
		assertEquals(4, writer.position());
		assertEquals(12, writer.remaining());
		writer.move(2);
		assertEquals(6, writer.position());
		writer.position(8);
		assertEquals(8, writer.position());
		assertEquals(8, writer.remaining());
	}

	@Test
	public void scalarWritesUseLittleEndianOrder() {
		final BinaryWriter writer = new BinaryWriter(64);
		writer.writeInt8((byte) 0x12);
		writer.writeInt16((short) 0x3456);
		writer.writeInt32(0x789ABCDE);
		writer.writeInt64(0x0102030405060708L);
		writer.writeUInt8((short) 254);
		writer.writeUInt16(65535);
		writer.writeUInt32(4294967295L);
		assertArrayEquals(new byte[] { 0x12, 0x56, 0x34, (byte) 0xDE, (byte) 0xBC, (byte) 0x9A, 0x78,
				0x08, 0x07, 0x06, 0x05, 0x04, 0x03, 0x02, 0x01, (byte) 0xFE, (byte) 0xFF, (byte) 0xFF,
				(byte) 0xFF, (byte) 0xFF, (byte) 0xFF }, written(writer, 21));
		final BinaryWriter floats = new BinaryWriter(16);
		floats.writeFloat32(1.5f);
		floats.writeFloat64(-2.25d);
		final ByteBuffer readBack = ByteBuffer.wrap(written(floats, 12)).order(ByteOrder.LITTLE_ENDIAN);
		assertEquals(1.5f, readBack.getFloat(), 0.0001f);
		assertEquals(-2.25d, readBack.getDouble(), 0.0001d);
	}

	@Test
	public void arrayWritesFillTheBufferInOrder() {
		final BinaryWriter ints = new BinaryWriter(64);
		ints.writeInt8Array(new byte[] { 1, 2 });
		ints.writeInt16Array(new short[] { 0x0403, 0x0605 });
		ints.writeInt32Array(new int[] { 0x0A090807, 0x0E0D0C0B });
		ints.writeInt64Array(new long[] { 0x161514131211100FL });
		assertArrayEquals(new byte[] { 1, 2, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0A,
				0x0B, 0x0C, 0x0D, 0x0E, 0x0F, 0x10, 0x11, 0x12, 0x13, 0x14, 0x15, 0x16 },
				written(ints, 22));
		final BinaryWriter unsigned = new BinaryWriter(64);
		unsigned.writeUInt8Array(new short[] { 250, 251 });
		unsigned.writeUInt16Array(new int[] { 0xFFFE, 0xFFFD });
		unsigned.writeUInt32Array(new long[] { 0xFFFFFFFCL });
		assertArrayEquals(new byte[] { (byte) 250, (byte) 251, (byte) 0xFE, (byte) 0xFF, (byte) 0xFD,
				(byte) 0xFF, (byte) 0xFC, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF }, written(unsigned, 10));
		final BinaryWriter floatArrays = new BinaryWriter(48);
		floatArrays.writeFloat32Array(new float[] { 1.5f, -2.25f });
		floatArrays.writeFloat64Array(new double[] { 3.125d });
		final ByteBuffer readBack = ByteBuffer.wrap(written(floatArrays, 16)).order(ByteOrder.LITTLE_ENDIAN);
		assertEquals(1.5f, readBack.getFloat(), 0.0001f);
		assertEquals(-2.25f, readBack.getFloat(), 0.0001f);
		assertEquals(3.125d, readBack.getDouble(), 0.0001d);
	}

	@Test
	public void stringWritesPadWithNullsOnlyWhenShorter() {
		final BinaryWriter plain = new BinaryWriter(16);
		plain.write("ABC");
		assertArrayEquals(new byte[] { 'A', 'B', 'C' }, written(plain, 3));
		final BinaryWriter padded = new BinaryWriter(16);
		padded.writeWithNulls("AB", 5);
		assertEquals(5, padded.position());
		assertArrayEquals(new byte[] { 'A', 'B', 0, 0, 0 }, written(padded, 5));
		final BinaryWriter exact = new BinaryWriter(16);
		exact.writeWithNulls("ABCD", 4);
		assertEquals(4, exact.position());
		assertArrayEquals(new byte[] { 'A', 'B', 'C', 'D' }, written(exact, 4));
		final BinaryWriter longer = new BinaryWriter(16);
		longer.writeWithNulls("ABCDEF", 2);
		assertEquals(6, longer.position());
		assertArrayEquals(new byte[] { 'A', 'B', 'C', 'D', 'E', 'F' }, written(longer, 6));
	}

	@Test
	public void writeTagKeepsOriginalBigEndianByteOrder() {
		final BinaryWriter writer = new BinaryWriter(8);
		writer.writeTag(0x41424344);
		assertEquals(4, writer.position());
		assertArrayEquals(new byte[] { 'A', 'B', 'C', 'D' }, written(writer, 4));
	}
}
