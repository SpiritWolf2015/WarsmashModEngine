package mpq.compression;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.ByteBuffer;

import org.junit.jupiter.api.Test;

/** 职责：用固定掩码扇区验证组合解压链的交换分派与英文失败原因。 */
public class CompressionSectorChainContractTest {

	private static ByteBuffer sector(final int mask, final int payloadBytes) {
		final ByteBuffer buffer = ByteBuffer.allocate(1 + payloadBytes);
		buffer.put((byte) mask);
		for (int i = 0; i < payloadBytes; i++) {
			buffer.put((byte) 0);
		}
		buffer.flip();
		return buffer;
	}

	private static void expectFailure(final int mask, final String reasonPart) throws Exception {
		try {
			new Compression().blockDecompress(sector(mask, 8), ByteBuffer.allocate(8), false);
			fail("Expected mask " + mask + " to be rejected");
		}
		catch (final DecompressionException exception) {
			assertTrue(exception.getMessage().contains(reasonPart), exception.getMessage());
		}
	}

	@Test
	public void zlibAndPkwareMasksReportEnglishReasons() throws Exception {
		expectFailure(0x02, "failed ZLIB decompression");
		expectFailure(0x08, "failed PKWARE decompression");
	}

	@Test
	public void huffmanMaskReportsResultSizeMismatch() throws Exception {
		try {
			new Compression().blockDecompress(sector(0x01, 8), ByteBuffer.allocate(8), false);
			fail("Expected the huffman mask to report a result size mismatch");
		}
		catch (final DecompressionException exception) {
			assertTrue(exception.getMessage().contains("decompression result was smaller than expected"),
					exception.getMessage());
		}
	}

	@Test
	public void versionTwoChainReportsUnsupportedFlags() throws Exception {
		try {
			new Compression().blockDecompress2(sector(0x10, 0), 8);
			fail("Expected BZIP2 to be rejected");
		}
		catch (final DecompressionException exception) {
			assertTrue(exception.getMessage().contains("unsupported compression type: BZIP2"));
		}
	}
}
