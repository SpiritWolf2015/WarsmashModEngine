package mpq.compression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.zip.Deflater;

import org.junit.jupiter.api.Test;

/** 职责：用内存字节缓冲验证 MPQ 解压规范 1/2 的掩码分派、失败原因与 block 级分派。 */
public class CompressionRemainingContractTest {

	private byte[] deflate(final byte[] payload) {
		final Deflater deflater = new Deflater();
		deflater.setInput(payload);
		deflater.finish();
		final byte[] compressed = new byte[512];
		final int count = deflater.deflate(compressed);
		deflater.end();
		final byte[] result = new byte[count];
		System.arraycopy(compressed, 0, result, 0, count);
		return result;
	}

	private ByteBuffer sector(final int mask, final byte[] compressed) {
		final ByteBuffer buffer = ByteBuffer.allocate(1 + compressed.length);
		buffer.put((byte) mask);
		buffer.put(compressed);
		buffer.flip();
		return buffer;
	}

	@Test
	public void blockDecompress2DispatchesKnownAndUnsupportedMasks() throws Exception {
		final Compression compression = new Compression();
		final ByteBuffer empty = sector(0x00, new byte[] { 1, 2, 3 });
		assertSame(empty, compression.blockDecompress2(empty, 0));
		try {
			compression.blockDecompress2(sector(0x10, new byte[0]), 0);
			fail("Expected DecompressionException for BZIP2");
		}
		catch (final DecompressionException expected) {
			assertEquals("unsupported compression type: BZIP2", expected.getMessage());
		}
		final ByteBuffer sparse = sector(0x20, new byte[] { 4, 5 });
		assertSame(sparse, compression.blockDecompress2(sparse, 0));
		final byte[] payload = "sector payload for type two".getBytes(StandardCharsets.US_ASCII);
		final ByteBuffer out = compression.blockDecompress2(sector(0x02, deflate(payload)), 0);
		assertEquals(payload.length, out.limit());
		final byte[] result = new byte[out.limit()];
		out.get(result);
		assertEquals(new String(payload, StandardCharsets.US_ASCII),
				new String(result, StandardCharsets.US_ASCII));
	}

	@Test
	public void blockDecompress1AndBlockExplodeReportFailures() throws Exception {
		final Compression compression = new Compression();
		try {
			compression.blockDecompress1(sector(0x00, new byte[0]), 0);
			fail("Expected DecompressionException for invalid explode payload");
		}
		catch (final DecompressionException expected) {
			assertEquals("sector explode exception", expected.getMessage());
		}
		final ByteBuffer block = ByteBuffer.allocate(2);
		final ByteBuffer extra = ByteBuffer.allocate(2);
		compression.blockExplode(block, extra);
		assertEquals(0, block.position());
		assertEquals(0, extra.position());
	}

	@Test
	public void blockDecompressAnyReturnsExtraForCompressedSector() throws Exception {
		final Compression compression = new Compression();
		final byte[] payload = "any sector payload".getBytes(StandardCharsets.US_ASCII);
		final ByteBuffer block = sector(0x02, deflate(payload));
		final ByteBuffer extra = ByteBuffer.allocate(payload.length);
		assertTrue(compression.blockDecompress(block, extra));
		final ByteBuffer anyBlock = sector(0x02, deflate(payload));
		final ByteBuffer result = compression.blockDecompressAny(anyBlock,
				ByteBuffer.allocate(payload.length));
		assertEquals(payload.length, result.limit());
	}
}
