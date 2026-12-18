package mpq.compression;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.util.Arrays;

import mpq.compression.adpcm.ADPCM;
import mpq.compression.huffman.Huffman;
import mpq.compression.pkware.PKException;
import mpq.compression.pkware.PKExploder;

import org.junit.jupiter.api.Test;

/** 职责：用固定字节流验证 Huffman、ADPCM 与 PKExploder 的分派、解码结果与英文失败原因。 */
public class CompressionAlgorithmsRemainingContractTest {

	@Test
	public void huffmanDecompressIsDeterministicForFixedBitStreams() {
		final byte[] zeros = new byte[64];
		final byte[] first = huffmanDecode(0, zeros);
		final byte[] second = huffmanDecode(0, zeros);
		assertArrayEquals(first, second);
		assertTrue(first.length > 0);
		final byte[] fixed = huffmanDecode(1, zeros);
		assertArrayEquals(fixed, huffmanDecode(1, zeros));
		assertTrue(fixed.length > 0);
		try {
			new Huffman().Decompress(ByteBuffer.wrap(new byte[] { 9, 0, 0, 0 }), ByteBuffer.allocate(64));
			fail("Expected ArrayIndexOutOfBoundsException for invalid Huffman table type");
		}
		catch (final ArrayIndexOutOfBoundsException expected) {
			assertTrue(expected.getMessage().contains("9"));
		}
	}

	@Test
	public void adpcmDecompressKeepsChannelValuesAndOpDispatch() {
		final byte[] monoInput = { 0, 2, 16, 0, 0x00, 0x40, (byte) 0x80, (byte) 0x81, (byte) 0x82, (byte) 0x83,
				0x7F, 0x3F };
		final short[] mono = adpcmDecode(1, monoInput, 32);
		assertEquals(6, mono.length);
		assertArrayEquals(new short[] { 16, 139, 27, 27, (short) -793, 971 }, mono);
		final byte[] stereoInput = { 0, 2, 16, 0, 16, 0, 0x00, 0x40, (byte) 0x80, (byte) 0x81, (byte) 0x82,
				(byte) 0x83, 0x7F, 0x3F };
		final short[] stereo = adpcmDecode(2, stereoInput, 64);
		assertEquals(7, stereo.length);
		assertArrayEquals(new short[] { 16, 16, 139, (short) -107, 139, (short) -279, 2027 }, stereo);
	}

	@Test
	public void pkExploderReportsEnglishFailureReasonsAndDecodesLiterals() throws Exception {
		try {
			new PKExploder().explode(ByteBuffer.wrap(new byte[] { 0, 4, 0 }), ByteBuffer.allocate(16));
			fail("Expected PKException for short input");
		}
		catch (final PKException expected) {
			assertEquals("received bad data", expected.getMessage());
		}
		try {
			new PKExploder().explode(ByteBuffer.wrap(new byte[] { 0, 3, 0, 0, 0 }), ByteBuffer.allocate(16));
			fail("Expected PKException for invalid dictionary size");
		}
		catch (final PKException expected) {
			assertEquals("invalid dictionary size", expected.getMessage());
		}
		try {
			new PKExploder().explode(ByteBuffer.wrap(new byte[] { 2, 4, 0, 0, 0 }), ByteBuffer.allocate(16));
			fail("Expected PKException for invalid compression mode");
		}
		catch (final PKException expected) {
			assertEquals("invalid compression mode", expected.getMessage());
		}
		final ByteBuffer asciiOut = ByteBuffer.allocate(16);
		new PKExploder().explode(ByteBuffer.wrap(new byte[] { 1, 4, 0, 0, 0 }), asciiOut);
		assertEquals(0, asciiOut.position());

		final ByteBuffer literalOut = ByteBuffer.allocate(16);
		try {
			new PKExploder().explode(ByteBuffer.wrap(new byte[] { 0, 4, (byte) 0x82, 0x08, 0x19, 0x02 }), literalOut);
			fail("Expected PKException for unexpected end of data");
		}
		catch (final PKException expected) {
			assertEquals("unexpected end of data", expected.getMessage());
		}
		assertEquals(2, literalOut.position());
		assertEquals(65, literalOut.get(0));
		assertEquals(66, literalOut.get(1));

		try {
			new PKExploder().explode(ByteBuffer.wrap(new byte[] { 0, 4, 0x11, 0x6F, 0x00 }), ByteBuffer.allocate(16));
			fail("Expected PKException for distance before output");
		}
		catch (final PKException expected) {
			assertEquals("distance pointing before output", expected.getMessage());
		}
	}

	private static byte[] huffmanDecode(final int type, final byte[] payload) {
		final byte[] input = new byte[payload.length + 1];
		input[0] = (byte) type;
		System.arraycopy(payload, 0, input, 1, payload.length);
		final ByteBuffer out = ByteBuffer.allocate(512);
		try {
			new Huffman().Decompress(ByteBuffer.wrap(input), out);
		}
		catch (final BufferUnderflowException expected) {
			// 固定长度的位流用尽后按契约以缓冲下溢结束。
		}
		return Arrays.copyOf(out.array(), out.position());
	}

	private static short[] adpcmDecode(final int channels, final byte[] input, final int capacity) {
		final ByteBuffer out = ByteBuffer.allocate(capacity);
		new ADPCM(channels).decompress(ByteBuffer.wrap(input), out, channels);
		final short[] result = new short[out.position() / 2];
		for (int i = 0; i < result.length; i++) {
			result[i] = out.getShort(i * 2);
		}
		return result;
	}
}
