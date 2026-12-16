package com.hiveworkshop.blizzard.casc.storage;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.EOFException;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

import com.hiveworkshop.blizzard.casc.Key;
import com.hiveworkshop.blizzard.casc.nio.MalformedCASCStructureException;

import org.junit.jupiter.api.Test;

/** 职责：用内存缓冲验证存储容器字段、BLTE 块流的解码结果、迭代次数与失败原因。 */
public class StorageContainerAndBankStreamTest {

	private static final int CONTAINER_SIZE = 30;
	private static final int BLTE_HEADER_SIZE = 36;
	private static final int FULL_SIZE = 70;

	private static ByteBuffer containerHeader(final int size, final short flags) {
		final ByteBuffer buffer = ByteBuffer.allocate(CONTAINER_SIZE);
		buffer.order(ByteOrder.LITTLE_ENDIAN);
		for (int index = 0; index < 16; index++) {
			buffer.put((byte) index);
		}
		buffer.putInt(size);
		buffer.putShort(flags);
		buffer.putInt(99);
		buffer.putInt(77);
		buffer.flip();
		return buffer;
	}

	private static ByteBuffer fullBuffer(final int compressedSize, final int decompressedSize, final byte mode,
			final byte[] payload) {
		final ByteBuffer buffer = ByteBuffer.allocate(FULL_SIZE);
		buffer.put(containerHeader(FULL_SIZE, (short) 3).array());
		buffer.put("BLTE".getBytes(StandardCharsets.US_ASCII));
		buffer.putInt(BLTE_HEADER_SIZE);
		buffer.put((byte) 0x0F);
		buffer.put(new byte[] { 0, 0, 1 });
		buffer.putInt(compressedSize);
		buffer.putInt(decompressedSize);
		for (int index = 0; index < 16; index++) {
			buffer.put((byte) index);
		}
		buffer.put(mode);
		buffer.put(payload);
		buffer.flip();
		return buffer;
	}

	private static Key containerKey() {
		return new Key(new byte[] { 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1, 0 });
	}

	private static void assertReason(final ByteBuffer buffer, final Key key, final String reason) {
		try {
			new BankStream(buffer, key);
			fail("MalformedCASCStructureException expected");
		}
		catch (final MalformedCASCStructureException error) {
			assertEquals(reason, error.getMessage());
		}
		catch (final Exception error) {
			fail("Unexpected exception: " + error.getClass().getName());
		}
	}

	@Test
	public void storageContainerReadsReversedKeySizeAndFlags() throws Exception {
		final ByteBuffer buffer = containerHeader(70, (short) 5);
		final StorageContainer container = new StorageContainer(buffer);
		assertEquals(70L, container.getSize());
		assertEquals(5, container.getFlags());
		assertEquals("0F0E0D0C0B0A09080706050403020100", container.getKey().toString());
		assertEquals(CONTAINER_SIZE, buffer.position());
		assertTrue(container.toString().contains("size=70"));
		assertTrue(container.toString().contains("flags=101"));
		final ByteBuffer shortBuffer = ByteBuffer.allocate(CONTAINER_SIZE);
		shortBuffer.limit(20);
		try {
			new StorageContainer(shortBuffer);
			fail("MalformedCASCStructureException expected");
		}
		catch (final MalformedCASCStructureException error) {
			assertEquals("storage buffer too small", error.getMessage());
		}
	}

	@Test
	public void bankStreamDecodesUncompressedBankAndConsumesInput() throws Exception {
		final ByteBuffer buffer = fullBuffer(4, 3, (byte) 'N', new byte[] { 7, 8, 9 });
		final BankStream stream = new BankStream(buffer, containerKey());
		assertEquals(FULL_SIZE, buffer.position());
		assertTrue(stream.hasNextBank());
		assertEquals(3L, stream.getNextBankLength());
		final ByteBuffer bank = stream.getBank(null);
		assertEquals(3, bank.position());
		bank.flip();
		final byte[] payload = new byte[3];
		bank.get(payload);
		assertArrayEquals(new byte[] { 7, 8, 9 }, payload);
		assertFalse(stream.hasNextBank());
		try {
			stream.getNextBankLength();
			fail("EOFException expected");
		}
		catch (final EOFException error) {
			assertEquals("no more banks to decode", error.getMessage());
		}
		try {
			stream.getBank(ByteBuffer.allocate(3));
			fail("EOFException expected");
		}
		catch (final EOFException error) {
			assertEquals("no more banks to decode", error.getMessage());
		}
	}

	@Test
	public void bankStreamReportsContractViolations() {
		final ByteBuffer mismatch = fullBuffer(4, 3, (byte) 'N', new byte[] { 7, 8, 9 });
		assertReason(mismatch, new Key(new byte[] { 1 }), "container encoding key mismatch");
		final ByteBuffer tooSmall = fullBuffer(4, 3, (byte) 'N', new byte[] { 7, 8, 9 });
		ByteBuffer.wrap(tooSmall.array()).order(ByteOrder.LITTLE_ENDIAN).putInt(16, 100);
		assertReason(tooSmall, null, "container buffer smaller than container");
		final ByteBuffer sizeMismatch = fullBuffer(4, 3, (byte) 'N', new byte[] { 7, 8, 9 });
		ByteBuffer.wrap(sizeMismatch.array()).order(ByteOrder.LITTLE_ENDIAN).putInt(16, 69);
		assertReason(sizeMismatch, containerKey(), "container buffer size mismatch");
	}

	@Test
	public void getBankRejectsBadBuffersAndEncodingModes() throws Exception {
		final ByteBuffer smallBank = fullBuffer(4, 3, (byte) 'N', new byte[] { 7, 8, 9 });
		final BankStream first = new BankStream(smallBank, null);
		try {
			first.getBank(ByteBuffer.allocate(2));
			fail("BufferOverflowException expected");
		}
		catch (final BufferOverflowException expected) {
			assertEquals(3L, first.getNextBankLength());
		}
		final ByteBuffer badMode = fullBuffer(4, 3, (byte) 'X', new byte[] { 7, 8, 9 });
		final BankStream second = new BankStream(badMode, null);
		try {
			second.getBank(null);
			fail("UnsupportedEncodingException expected");
		}
		catch (final Exception error) {
			assertEquals("unsupported encoding mode: X", error.getMessage());
		}
		final ByteBuffer tooLarge = fullBuffer(100, 3, (byte) 'N', new byte[] { 7, 8, 9 });
		final BankStream third = new BankStream(tooLarge, null);
		try {
			third.getBank(null);
			fail("MalformedCASCStructureException expected");
		}
		catch (final MalformedCASCStructureException error) {
			assertEquals("encoded data beyond end of file", error.getMessage());
		}
	}

	@Test
	public void zeroHeaderSizeReturnsEmptyBank() throws Exception {
		final ByteBuffer buffer = fullBuffer(4, 3, (byte) 'N', new byte[] { 7, 8, 9 });
		buffer.putInt(34, 0);
		final BankStream stream = new BankStream(buffer, null);
		assertTrue(stream.hasNextBank());
		assertEquals(32L, stream.getNextBankLength());
		final ByteBuffer bank = stream.getBank(null);
		assertEquals(32, bank.position());
		assertFalse(stream.hasNextBank());
	}
}
