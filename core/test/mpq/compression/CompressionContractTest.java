package mpq.compression;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.zip.Deflater;

import mpq.compression.huffman.Node;

import org.junit.jupiter.api.Test;

/** 职责：用内存字节缓冲验证 MPQ 压缩掩码分派、解压往返、失败原因与哈夫曼链表操作。 */
public class CompressionContractTest {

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
	public void blockDecompress3InflatesDeflateSector() throws Exception {
		final byte[] payload = "MPQ sector payload 1234567890".getBytes(StandardCharsets.US_ASCII);
		final ByteBuffer sector = sector(0x02, deflate(payload));
		final ByteBuffer out = new Compression().blockDecompress3(sector, 0);
		assertEquals(payload.length, out.limit());
		final byte[] result = new byte[out.limit()];
		out.get(result);
		assertArrayEquals(payload, result);
		assertEquals(payload.length, out.position());
	}

	@Test
	public void blockDecompress3RejectsUnsupportedMasks() {
		final int[] masks = { 0x10, 0x20, 0x12, 0x22, 0x30, 0x01 };
		final String reasons = "unsupported compression type: BZIP2|unsupported compression type: SPARSE|"
				+ "unsupported compression type: LZMA|unsupported compression type: SPARSE|"
				+ "unsupported compression type: SPARSE|sector has unknown compression";
		final String[] reasonList = reasons.split("\\|");
		final Compression compression = new Compression();
		for (int i = 0; i < masks.length; i++) {
			final ByteBuffer sector = sector(masks[i], new byte[0]);
			try {
				compression.blockDecompress3(sector, 0);
				fail("DecompressionException expected for mask " + masks[i]);
			}
			catch (final DecompressionException error) {
				assertEquals(reasonList[i], error.getMessage());
				assertEquals(sector.capacity(), error.getDecompressedBuffer().limit());
			}
		}
	}

	@Test
	public void blockDecompressAndAnyHandleUncompressedSector() throws Exception {
		final Compression compression = new Compression();
		final ByteBuffer block = sector(0x00, new byte[] { 1, 2, 3 });
		final ByteBuffer extra = ByteBuffer.allocate(4);
		assertFalse(compression.blockDecompress(block, extra));
		assertFalse(compression.blockDecompress(sector(0x00, new byte[] { 7 }),
				ByteBuffer.allocate(2), true));

		final ByteBuffer anyBlock = sector(0x00, new byte[] { 4, 5, 6 });
		assertSame(anyBlock, compression.blockDecompressAny(anyBlock, ByteBuffer.allocate(4)));
	}

	@Test
	public void blockDecompressRejectsUnsupportedMasksWithReason() {
		final Compression compression = new Compression();
		final int[] masks = { 0x10, 0x20 };
		final String[] reasons = { "unsupported compression type: BZIP2", "unsupported compression type: SPARSE" };
		for (int i = 0; i < masks.length; i++) {
			final ByteBuffer block = sector(masks[i], new byte[0]);
			try {
				compression.blockDecompress(block, ByteBuffer.allocate(4));
				fail("DecompressionException expected");
			}
			catch (final DecompressionException error) {
				assertEquals(reasons[i], error.getMessage());
			}
		}
	}

	@Test
	public void huffmanNodeMaintainsTreeAndListLinks() {
		final Node parent = new Node();
		final Node left = new Node();
		final Node right = new Node();
		left.parent = parent;
		right.parent = parent;
		parent.child[0] = left;
		parent.child[1] = right;
		left.value = 1;
		right.value = 2;
		left.treeSwap(right);
		assertSame(right, parent.child[0]);
		assertSame(left, parent.child[1]);
		assertSame(parent, left.parent);
		assertSame(parent, right.parent);
		assertTrue(parent.child[0] != parent.child[1]);

		final Node head = new Node();
		final Node middle = new Node();
		final Node tail = new Node();
		head.newList();
		middle.insertAfter(head);
		tail.insertAfter(middle);
		assertSame(head, middle.prev);
		assertSame(head, tail.next);
		assertSame(middle, head.next);
		assertSame(tail, middle.next);
		assertSame(tail, middle.removeFromList());
		assertSame(tail, head.next);
		assertSame(head, tail.prev);

		final Node otherHead = new Node();
		otherHead.newList();
		head.joinList(otherHead);
		assertSame(otherHead, tail.next);
		assertSame(tail, otherHead.prev);
		assertSame(otherHead, head.prev);
		assertSame(head, otherHead.next);

		final Node singleton = new Node();
		singleton.newList();
		assertEquals(null, singleton.removeFromList());
		assertEquals(0, singleton.probability);
	}
}
