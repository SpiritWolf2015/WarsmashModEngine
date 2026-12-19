package com.hiveworkshop.blizzard.casc.storage;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.EOFException;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.zip.Deflater;

import com.hiveworkshop.blizzard.casc.Key;
import org.junit.jupiter.api.Test;

/** 职责：用固定存储容器头、BLTE 头与内存压缩块验证 BankStream 的读取与英文失败原因。 */
public class BankStreamContractTest {

	private static byte[] concat(final byte[]... parts) {
		int length = 0;
		for (final byte[] part : parts) {
			length += part.length;
		}
		final byte[] result = new byte[length];
		int offset = 0;
		for (final byte[] part : parts) {
			System.arraycopy(part, 0, result, offset, part.length);
			offset += part.length;
		}
		return result;
	}

	private static byte[] keyBytes() {
		final byte[] key = new byte[16];
		for (int i = 0; i < key.length; i++) {
			key[i] = (byte) i;
		}
		return key;
	}

	private static Key containerKey() {
		final byte[] key = new byte[16];
		for (int i = 0; i < key.length; i++) {
			key[i] = (byte) (15 - i);
		}
		return new Key(key);
	}

	private static byte[] blteHeader(final int headerSize, final int entryCount, final int compressedSize,
			final int decompressedSize) {
		final ByteBuffer buffer = ByteBuffer.allocate(headerSize).order(ByteOrder.BIG_ENDIAN);
		buffer.put(new byte[] { 'B', 'L', 'T', 'E' });
		buffer.putInt(headerSize);
		buffer.put((byte) 0xF);
		buffer.put((byte) 0);
		buffer.put((byte) 0);
		buffer.put((byte) entryCount);
		buffer.putInt(compressedSize);
		buffer.putInt(decompressedSize);
		buffer.put(new byte[16]);
		return buffer.array();
	}

	private static ByteBuffer container(final int size, final byte[] body) {
		final ByteBuffer buffer = ByteBuffer.allocate(30 + body.length).order(ByteOrder.LITTLE_ENDIAN);
		buffer.put(keyBytes());
		buffer.putInt(size);
		buffer.putShort((short) 0);
		buffer.putInt(0);
		buffer.putInt(0);
		buffer.put(body);
		buffer.flip();
		return buffer;
	}

	private static byte[] bank(final char mode, final byte[] content) {
		return concat(new byte[] { (byte) mode }, content);
	}

	private static byte[] zlib(final byte[] content) {
		final Deflater deflater = new Deflater();
		deflater.setInput(content);
		deflater.finish();
		final byte[] out = new byte[64];
		final int size = deflater.deflate(out);
		deflater.end();
		final byte[] result = new byte[size];
		System.arraycopy(out, 0, result, 0, size);
		return result;
	}

	private static byte[] blteBody(final int compressedSize, final int decompressedSize, final byte[] bankData) {
		return concat(blteHeader(36, 1, compressedSize, decompressedSize), bankData);
	}

	@Test
	public void uncompressedBankIsDecodedAndPositioned() throws IOException {
		final byte[] body = blteBody(4, 3, bank('N', new byte[] { 'A', 'B', 'C' }));
		final ByteBuffer source = container(30 + body.length, body);
		final BankStream stream = new BankStream(source, containerKey());
		assertTrue(stream.hasNextBank());
		assertEquals(3L, stream.getNextBankLength());
		final ByteBuffer bankBuffer = stream.getBank(null);
		assertEquals(3, bankBuffer.position());
		bankBuffer.flip();
		assertArrayEquals(new byte[] { 'A', 'B', 'C' },
				new byte[] { bankBuffer.get(), bankBuffer.get(), bankBuffer.get() });
		assertFalse(stream.hasNextBank());
		assertEquals(30 + body.length, source.position());
		try {
			stream.getNextBankLength();
			fail("no more banks must be rejected");
		}
		catch (final EOFException e) {
			assertEquals("no more banks to decode", e.getMessage());
		}
	}

	@Test
	public void zlibBankIsInflatedIntoProvidedBuffer() throws IOException {
		final byte[] compressed = zlib(new byte[] { 1, 2, 3, 4 });
		final byte[] body = blteBody(compressed.length + 1, 4, bank('Z', compressed));
		final BankStream stream = new BankStream(container(30 + body.length, body), null);
		assertEquals(4L, stream.getNextBankLength());
		final ByteBuffer provided = ByteBuffer.allocate(6);
		final ByteBuffer result = stream.getBank(provided);
		assertTrue(result == provided);
		assertEquals(4, provided.position());
		assertArrayEquals(new byte[] { 1, 2, 3, 4, 0, 0 }, provided.array());
		assertFalse(stream.hasNextBank());
	}

	@Test
	public void zeroHeaderSizeFallsBackToRawBank() throws IOException {
		final byte[] body = concat(new byte[] { 'B', 'L', 'T', 'E', 0, 0, 0, 0 },
				new byte[] { 9, 8, 7, 6 });
		final BankStream stream = new BankStream(container(30 + body.length, body), null);
		assertEquals(4L, stream.getNextBankLength());
		final ByteBuffer result = stream.getBank(null);
		result.flip();
		assertEquals(9, result.get());
		assertEquals(8, result.get());
		assertEquals(7, result.get());
		assertEquals(6, result.get());
		assertFalse(stream.hasNextBank());
	}

	@Test
	public void unsupportedEncodingModeReportsEnglishReason() throws IOException {
		final byte[] body = blteBody(2, 1, bank('X', new byte[] { 5 }));
		final BankStream stream = new BankStream(container(30 + body.length, body), null);
		try {
			stream.getBank(null);
			fail("unsupported mode must be rejected");
		}
		catch (final UnsupportedEncodingException e) {
			assertEquals("unsupported encoding mode: X", e.getMessage());
		}
	}

	@Test
	public void shortUncompressedBankReportsEnglishReason() throws IOException {
		final byte[] body = blteBody(3, 4, bank('N', new byte[] { 'A', 'B' }));
		final BankStream stream = new BankStream(container(30 + body.length, body), null);
		try {
			stream.getBank(null);
			fail("short uncompressed bank must be rejected");
		}
		catch (final IOException e) {
			assertEquals("not enough uncompressed bytes", e.getMessage());
		}
	}

	@Test
	public void smallProvidedBankBufferThrowsBufferOverflow() throws IOException {
		final byte[] body = blteBody(4, 3, bank('N', new byte[] { 'A', 'B', 'C' }));
		final BankStream stream = new BankStream(container(30 + body.length, body), null);
		try {
			stream.getBank(ByteBuffer.allocate(2));
			fail("small bank buffer must be rejected");
		}
		catch (final BufferOverflowException e) {
			assertTrue(stream.hasNextBank());
		}
	}

	@Test
	public void encodedDataBeyondEndOfFileReportsEnglishReason() throws IOException {
		final byte[] body = blteBody(9, 3, bank('N', new byte[] { 'A', 'B', 'C' }));
		final BankStream stream = new BankStream(container(30 + body.length, body), null);
		try {
			stream.getBank(null);
			fail("encoded data beyond end of file must be rejected");
		}
		catch (final IOException e) {
			assertEquals("encoded data beyond end of file", e.getMessage());
		}
	}

	@Test
	public void missingBtleIdentifierReportsEnglishReason() throws IOException {
		final byte[] body = new byte[] { 'N', 'O', 'P', 'E', 0, 0, 0, 36, 0, 0, 0, 0 };
		try {
			new BankStream(container(30 + body.length, body), null);
			fail("missing BLTE identifier must be rejected");
		}
		catch (final IOException e) {
			assertEquals("missing BLTE identifier", e.getMessage());
		}
	}

	@Test
	public void mismatchedEncodingKeyReportsEnglishReason() {
		final byte[] body = blteBody(4, 3, bank('N', new byte[] { 'A', 'B', 'C' }));
		final ByteBuffer source = container(30 + body.length, body);
		try {
			new BankStream(source, new Key("FFFFFFFF"));
			fail("mismatched key must be rejected");
		}
		catch (final IOException e) {
			assertEquals("container encoding key mismatch", e.getMessage());
		}
	}

	@Test
	public void containerSmallerThanDeclaredSizeReportsEnglishReason() {
		final byte[] body = blteBody(4, 3, bank('N', new byte[] { 'A', 'B', 'C' }));
		final ByteBuffer source = container(30 + body.length + 10, body);
		try {
			new BankStream(source, null);
			fail("container smaller than declared size must be rejected");
		}
		catch (final IOException e) {
			assertEquals("container buffer smaller than container", e.getMessage());
		}
	}

	@Test
	public void keyCheckedContainerSizeMismatchReportsEnglishReason() {
		final byte[] body = blteBody(4, 3, bank('N', new byte[] { 'A', 'B', 'C' }));
		final ByteBuffer source = container(30 + body.length - 1, body);
		try {
			new BankStream(source, containerKey());
			fail("container size mismatch must be rejected");
		}
		catch (final IOException e) {
			assertEquals("container buffer size mismatch", e.getMessage());
		}
	}
}
