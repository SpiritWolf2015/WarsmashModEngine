package mpq.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

/** 职责：用固定字节缓冲验证 MPQ 加密表哈希、密钥派生与加解密往返的确定结果。 */
public class CryptionContractTest {

	private static ByteBuffer buffer(final byte[] contents) {
		return ByteBuffer.wrap(contents).order(ByteOrder.LITTLE_ENDIAN);
	}

	@Test
	public void knownStormHashKeysAreStable() {
		assertEquals(0xC3AF3770, Cryption.KEY_HASH_TABLE);
		assertEquals(0xEC83B3A3, Cryption.KEY_BLOCK_TABLE);
		assertEquals(0xC3AF3770, Cryption.HashString("(hash table)", Cryption.MPQ_HASH_FILE_KEY));
		assertEquals(0xEC83B3A3, Cryption.HashString("(block table)", Cryption.MPQ_HASH_FILE_KEY));
		assertEquals(0x7FED7FED, Cryption.HashString("", Cryption.MPQ_HASH_NAME_A));
		assertEquals(0xE2696749, Cryption.HashString("A", Cryption.MPQ_HASH_FILE_KEY));
		assertEquals(0x4E203978, Cryption.HashString("ABC", Cryption.MPQ_HASH_FILE_KEY));
	}

	@Test
	public void hashOverloadsAndCaseFoldingAgree() {
		final byte[] hashable = Cryption.stringToHashable("AbC");
		assertArrayEquals("ABC".getBytes(StandardCharsets.UTF_8), hashable);
		assertEquals(Cryption.HashString(hashable, Cryption.MPQ_HASH_NAME_A),
				Cryption.HashString("ABC", Cryption.MPQ_HASH_NAME_A));
		assertEquals(Cryption.HashString("(hash table)", 0), 0xF5C5EFE2);
		assertEquals(Cryption.HashString("(hash table)", 1), 0x58BEDBFC);
		assertEquals(Cryption.HashString("(hash table)", 2), 0x538990CE);
		assertEquals(0, Cryption.MPQ_HASH_TABLE_OFFSET);
		assertEquals(3, Cryption.MPQ_HASH_FILE_KEY);
		assertEquals((0x11223344 + 16) ^ 512, Cryption.adjustFileDecryptKey(0x11223344, 16, 512));
	}

	@Test
	public void lengthLimitedEncryptDecryptRoundTrip() {
		final byte[] payload = { 1, 2, 3, 4, 5, 6, 7, 8 };
		final ByteBuffer encrypted = ByteBuffer.allocate(payload.length).order(ByteOrder.LITTLE_ENDIAN);
		final ByteBuffer decrypted = ByteBuffer.allocate(payload.length).order(ByteOrder.LITTLE_ENDIAN);
		Cryption.encryptData(buffer(payload), encrypted, payload.length, 0x12345678);
		assertEquals(0, encrypted.position());
		assertNotEquals(payload[0], encrypted.get(0));
		Cryption.decryptData(buffer(encrypted.array()), decrypted, payload.length, 0x12345678);
		assertArrayEquals(payload, decrypted.array());
	}

	@Test
	public void bufferLimitedEncryptDecryptRoundTrip() {
		final byte[] payload = { 9, 8, 7, 6, 5, 4, 3, 2, 1 };
		final ByteBuffer encrypted = ByteBuffer.allocate(payload.length).order(ByteOrder.LITTLE_ENDIAN);
		final ByteBuffer decrypted = ByteBuffer.allocate(payload.length).order(ByteOrder.LITTLE_ENDIAN);
		Cryption.cryptData(buffer(payload), encrypted, 0x0A0B0C0D, false);
		Cryption.cryptData(buffer(encrypted.array()), decrypted, 0x0A0B0C0D, true);
		assertArrayEquals(new byte[] { 9, 8, 7, 6, 5, 4, 3, 2 },
				java.util.Arrays.copyOf(decrypted.array(), 8));
		assertEquals(0, decrypted.get(8));
	}

	@Test
	public void helperOverloadsDelegateToCryptData() {
		final byte[] payload = { 11, 22, 33, 44 };
		final ByteBuffer direct = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN);
		final ByteBuffer wrapped = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN);
		Cryption.cryptData(buffer(payload), direct, 4, 0x01020304, false);
		Cryption.encryptData(buffer(payload), wrapped, 4, 0x01020304);
		assertArrayEquals(direct.array(), wrapped.array());
		final ByteBuffer restored = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN);
		Cryption.decryptData(buffer(wrapped.array()), restored, 4, 0x01020304);
		assertArrayEquals(payload, restored.array());
	}
}
