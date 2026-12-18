package com.hiveworkshop.rms.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import org.junit.jupiter.api.Test;

/** 职责：用固定小端字节缓冲验证 BinaryReader 的定位、字符串、标量与数组读取分支。 */
public class BinaryReaderContractTest {

	private static ByteBuffer flipped(final ByteBuffer buffer) {
		buffer.flip();
		return buffer;
	}

	@Test
	public void positionAndMoveExposeBufferState() {
		final ByteBuffer buffer = flipped(ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN)
				.put(new byte[] { 1, 2, 3, 4, 5, 6, 7, 8 }));
		final BinaryReader reader = new BinaryReader(buffer);
		assertEquals(8, reader.remaining());
		assertEquals(0, reader.position());
		reader.move(3);
		assertEquals(3, reader.position());
		assertEquals(5, reader.remaining());
		reader.position(6);
		assertEquals(6, reader.position());
		assertEquals(2, reader.remaining());
	}

	@Test
	public void stringReadsKeepOrSkipNullBytes() {
		final ByteBuffer buffer = flipped(ByteBuffer.allocate(16)
				.put(new byte[] { 'A', 0, 'B', 'C', 0, 'D', 'E', 'F', 0 }));
		final BinaryReader reader = new BinaryReader(buffer);
		assertEquals("ABC", reader.read(4));
		assertEquals(4, reader.position());
		reader.position(0);
		assertEquals("A\0BC", reader.readBytes(4));
		reader.position(0);
		assertEquals("A", reader.readUntilNull());
		assertEquals(2, reader.position());
		reader.position(5);
		assertEquals("DEF", reader.readUntilNull());
	}

	@Test
	public void scalarReadsInterpretLittleEndianValues() {
		final ByteBuffer buffer = ByteBuffer.allocate(64).order(ByteOrder.LITTLE_ENDIAN);
		buffer.put((byte) 0xFF);
		buffer.putShort((short) 0xFEFE);
		buffer.putInt(0x11223344);
		buffer.putLong(0x0102030405060708L);
		buffer.putFloat(1.5f);
		buffer.putDouble(-2.25d);
		final BinaryReader reader = new BinaryReader(flipped(buffer));
		assertEquals((byte) 0xFF, reader.readInt8());
		assertEquals((short) 0xFEFE, reader.readInt16());
		assertEquals(0x11223344, reader.readInt32());
		assertEquals(0x0102030405060708L, reader.readInt64());
		assertEquals(1.5f, reader.readFloat32(), 0.0001f);
		assertEquals(-2.25d, reader.readFloat64(), 0.0001d);
		assertEquals(27, reader.position());
	}

	@Test
	public void unsignedReadsWidenWithoutSignExtension() {
		final ByteBuffer buffer = ByteBuffer.allocate(32).order(ByteOrder.LITTLE_ENDIAN);
		buffer.put((byte) 0xFF);
		buffer.putShort((short) 0xFFFF);
		buffer.putInt(0xFFFFFFFF);
		final BinaryReader reader = new BinaryReader(flipped(buffer));
		assertEquals(255, reader.readUInt8());
		assertEquals(65535, reader.readUInt16());
		assertEquals(4294967295L, reader.readUInt32());
	}

	@Test
	public void integralArrayReadsFillProvidedAndAllocatedArrays() {
		final ByteBuffer buffer = ByteBuffer.allocate(64).order(ByteOrder.LITTLE_ENDIAN);
		buffer.put(new byte[] { 1, 2, 3, 4 });
		buffer.putShort((short) 0x0605);
		buffer.putShort((short) 0x0807);
		buffer.putInt(0x0C0B0A09);
		buffer.putInt(0x100F0E0D);
		buffer.putLong(0x1817161514131211L);
		buffer.putLong(0x201F1E1D1C1B1A19L);
		final BinaryReader reader = new BinaryReader(flipped(buffer));
		assertArrayEquals(new byte[] { 1, 2, 3, 4 }, reader.readInt8Array(4));
		final short[] shorts = new short[2];
		assertArrayEquals(new short[] { 0x0605, 0x0807 }, reader.readInt16Array(shorts));
		assertArrayEquals(new int[] { 0x0C0B0A09, 0x100F0E0D }, reader.readInt32Array(2));
		assertArrayEquals(new long[] { 0x1817161514131211L, 0x201F1E1D1C1B1A19L },
				reader.readInt64Array(2));
		reader.position(0);
		assertArrayEquals(new short[] { 1, 2 }, reader.readUInt8Array(2));
		reader.position(4);
		assertArrayEquals(new int[] { 0x0605, 0x0807 }, reader.readUInt16Array(2));
		reader.position(8);
		assertArrayEquals(new long[] { 0x0C0B0A09L, 0x100F0E0DL }, reader.readUInt32Array(2));
	}

	@Test
	public void floatingPointArrayReadsUseProvidedAndAllocatedArrays() {
		final ByteBuffer buffer = ByteBuffer.allocate(64).order(ByteOrder.LITTLE_ENDIAN);
		buffer.putFloat(1.5f);
		buffer.putFloat(-2.25f);
		buffer.putDouble(3.125d);
		buffer.putDouble(-4.5d);
		flipped(buffer);
		final float[] floats = new float[2];
		new BinaryReader(buffer).readFloat32Array(floats);
		assertArrayEquals(new float[] { 1.5f, -2.25f }, floats, 0.0001f);
		assertArrayEquals(new float[] { 1.5f, -2.25f }, new BinaryReader(buffer).readFloat32Array(2), 0.0001f);
		final double[] doubles = new double[2];
		final BinaryReader reader = new BinaryReader(buffer);
		reader.position(8);
		reader.readFloat64Array(doubles);
		assertArrayEquals(new double[] { 3.125d, -4.5d }, doubles, 0.0001d);
		final BinaryReader allocated = new BinaryReader(buffer);
		allocated.position(8);
		assertArrayEquals(new double[] { 3.125d, -4.5d }, allocated.readFloat64Array(2), 0.0001d);
	}

	@Test
	public void readTagReversesFourBytes() {
		final ByteBuffer buffer = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN);
		buffer.putInt(0x44332211);
		final BinaryReader reader = new BinaryReader(flipped(buffer));
		assertEquals(0x11223344, reader.readTag());
	}
}
