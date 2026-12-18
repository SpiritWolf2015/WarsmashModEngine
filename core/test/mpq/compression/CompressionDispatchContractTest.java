package mpq.compression;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.ByteBuffer;

import org.junit.jupiter.api.Test;

/** 职责：用固定掩码扇区验证解压分派的严格模式、不支持掩码与结果大小失败原因。 */
public class CompressionDispatchContractTest {

	private static ByteBuffer sector(final int mask, final int payloadBytes) {
		final ByteBuffer buffer = ByteBuffer.allocate(1 + payloadBytes);
		buffer.put((byte) mask);
		for (int i = 0; i < payloadBytes; i++) {
			buffer.put((byte) 0);
		}
		buffer.flip();
		return buffer;
	}

	@Test
	public void strictModeStillHandlesUncompressedSector() throws Exception {
		final ByteBuffer block = sector(0, 3);
		final ByteBuffer extra = ByteBuffer.allocate(4);
		assertFalse(new Compression().blockDecompress(block, extra, true));
		assertFalse(new Compression().blockDecompress(sector(0, 3), ByteBuffer.allocate(4)));
		final ByteBuffer anyBlock = sector(0, 3);
		assertSame(anyBlock, new Compression().blockDecompressAny(anyBlock, ByteBuffer.allocate(4)));
	}

	@Test
	public void unsupportedMasksReportEnglishReasons() {
		final int[] masks = { 0x10, 0x20, 0x30 };
		final String[] reasons = { "BZIP2", "SPARSE", "BZIP2" };
		for (int i = 0; i < masks.length; i++) {
			try {
				new Compression().blockDecompress(sector(masks[i], 0), ByteBuffer.allocate(1));
				fail("mask " + masks[i] + " must be rejected");
			}
			catch (final DecompressionException e) {
				assertTrue(e.getMessage().contains("unsupported compression type"));
				assertTrue(e.getMessage().contains(reasons[i]));
				assertNotNull(e.getDecompressedBuffer());
			}
		}
	}

	@Test
	public void sizeMismatchReportsEnglishReason() {
		try {
			new Compression().blockDecompress(sector(0, 3), ByteBuffer.allocate(8));
			fail("size mismatch must be rejected");
		}
		catch (final DecompressionException e) {
			assertTrue(e.getMessage().contains("decompression result was smaller than expected"));
		}
	}
}
