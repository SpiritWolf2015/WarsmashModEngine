package io.nayuki.flac.encode;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import io.nayuki.flac.decode.ByteArrayFlacInput;

import org.junit.jupiter.api.Test;

// 验证位输出流的按位写出、字节对齐、CRC 与写出字节数边界。
public class BitOutputStreamContractTest {

	// 按位写出的整数拼接成固定字节序列，字节对齐补零不影响内容。
	@Test
	public void writeIntProducesFixedBytes() throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		out.writeInt(1, 1);
		out.writeInt(3, 5);
		out.writeInt(4, 3);
		out.writeInt(8, 0xA5);
		assertEquals(2, out.getByteCount());
		out.flush();
		assertArrayEquals(new byte[] { (byte) 0xD3, (byte) 0xA5 }, bytes.toByteArray());
		assertEquals(2, out.getByteCount());
	}

	// 写出非整字节后 alignToByte 补齐零位，字节数与内容均可断言。
	@Test
	public void alignToBytePadsWithZeros() throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		out.writeInt(3, 7);
		out.writeInt(9, 0x101);
		assertEquals(1, out.getByteCount());
		out.alignToByte();
		out.flush();
		assertEquals(2, out.getByteCount());
		assertArrayEquals(new byte[] { (byte) 0xF0, 0x10 }, bytes.toByteArray());
	}

	// 32 位写入与多次 flush 不会丢失或重复字节。
	@Test
	public void wideWritesAndRepeatedFlush() throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		out.writeInt(32, 0x12345678);
		out.flush();
		out.writeInt(16, 0xABCD);
		out.flush();
		out.flush();
		assertArrayEquals(new byte[] { 0x12, 0x34, 0x56, 0x78, (byte) 0xAB, (byte) 0xCD },
				bytes.toByteArray());
		assertEquals(6, out.getByteCount());
	}

	// 宽度越界给出可断言的失败原因。
	@Test
	public void invalidWidthsFail() throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		final int[] widths = { -1, 33 };
		for (int i = 0; i < widths.length; i++) {
			try {
				out.writeInt(widths[i], 0);
				fail("expected IllegalArgumentException");
			}
			catch (final IllegalArgumentException ex) {
				assertEquals(null, ex.getMessage());
			}
		}
		assertEquals(0, out.getByteCount());
	}

	// 非字节对齐时读取 CRC 或关闭给出专属英文失败原因。
	@Test
	public void unalignedCrcFails() throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		out.writeInt(3, 5);
		try {
			out.getCrc8();
			fail("expected IllegalStateException");
		}
		catch (final IllegalStateException ex) {
			assertEquals("Not at a byte boundary", ex.getMessage());
		}
		try {
			out.getCrc16();
			fail("expected IllegalStateException");
		}
		catch (final IllegalStateException ex) {
			assertEquals("Not at a byte boundary", ex.getMessage());
		}
		try {
			out.close();
			fail("expected IllegalStateException");
		}
		catch (final IllegalStateException ex) {
			assertEquals("Not at a byte boundary", ex.getMessage());
		}
	}

	// CRC-8/CRC-16 与低层输入对同批字节的计算一致，resetCrcs 后只统计新字节。
	@Test
	public void crcsMatchLowLevelInputAndReset() throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		out.writeInt(8, 1);
		out.writeInt(8, 2);
		out.writeInt(8, 3);
		final int crc8 = out.getCrc8();
		final int crc16 = out.getCrc16();
		final ByteArrayFlacInput in = new ByteArrayFlacInput(new byte[] { 1, 2, 3 });
		in.readUint(8);
		in.readUint(8);
		in.readUint(8);
		assertEquals(in.getCrc8(), crc8);
		assertEquals(in.getCrc16(), crc16);
		in.close();
		out.resetCrcs();
		assertEquals(0, out.getCrc8());
		assertEquals(0, out.getCrc16());
		out.writeInt(8, 4);
		final int singleCrc8 = out.getCrc8();
		assertEquals(4, bytes.toByteArray().length);
		final ByteArrayFlacInput one = new ByteArrayFlacInput(new byte[] { 4 });
		one.readUint(8);
		assertEquals(one.getCrc8(), singleCrc8);
		one.close();
		out.writeInt(8, 5);
		out.flush();
		assertEquals(5, bytes.toByteArray().length);
		assertEquals(5, out.getByteCount());
	}

	// close 写出缓冲位并使流失效，重复关闭不抛异常。
	@Test
	public void closeFlushesAndIsIdempotent() throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		out.writeInt(16, 0xBEEF);
		out.close();
		out.close();
		assertArrayEquals(new byte[] { (byte) 0xBE, (byte) 0xEF }, bytes.toByteArray());
		assertEquals(2, out.getByteCount());
	}
}
