package io.nayuki.flac;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;

import io.nayuki.flac.decode.FlacDecoder;
import io.nayuki.flac.encode.SearchOptions;

import org.junit.jupiter.api.Test;

/** 职责：用内存 FLAC 流验证解码器剩余的状态、偏移、seek 与关闭边界。 */
public class FlacDecoderRemainingContractTest {

	private static byte[] stream() throws IOException {
		return FlacTestSupport.encode(FlacTestSupport.rampSamples(1, 48), 44100, 16,
				SearchOptions.SUBSET_ONLY_FIXED);
	}

	@Test
	public void audioBlockRequiresFullyConsumedMetadata() throws IOException {
		final FlacDecoder decoder = new FlacDecoder(stream());
		try {
			decoder.readAudioBlock(new int[1][64], 0);
			fail("Expected IllegalStateException before metadata consumption");
		}
		catch (final IllegalStateException expected) {
			assertEquals("Metadata blocks not fully consumed yet", expected.getMessage());
		}
		try {
			decoder.seekAndReadAudioBlock(0, new int[1][64], 0);
			fail("Expected IllegalStateException before metadata consumption");
		}
		catch (final IllegalStateException expected) {
			assertEquals("Metadata blocks not fully consumed yet", expected.getMessage());
		}
		decoder.close();
	}

	@Test
	public void audioBlockWritesAtGivenOffset() throws IOException {
		final int[][] samples = FlacTestSupport.rampSamples(1, 48);
		final FlacDecoder decoder = new FlacDecoder(FlacTestSupport.encode(samples, 44100, 16,
				SearchOptions.SUBSET_ONLY_FIXED));
		while (decoder.readAndHandleMetadataBlock() != null) {
			// 消费全部元数据块。
		}
		final int[][] decoded = new int[1][80];
		for (int i = 0; i < decoded[0].length; i++) {
			decoded[0][i] = -999;
		}
		int offset = 4;
		int count = decoder.readAudioBlock(decoded, offset);
		while (count != 0) {
			offset += count;
			count = decoder.readAudioBlock(decoded, offset);
		}
		assertEquals(52, offset);
		assertEquals(-999, decoded[0][0]);
		for (int i = 0; i < samples[0].length; i++) {
			assertEquals(samples[0][i], decoded[0][4 + i]);
		}
		decoder.close();
	}

	@Test
	public void seekBeyondStreamAndCloseAreObservable() throws IOException {
		final FlacDecoder decoder = new FlacDecoder(stream());
		while (decoder.readAndHandleMetadataBlock() != null) {
			// 消费全部元数据块。
		}
		final int[][] decoded = new int[1][64];
		assertEquals(0, decoder.seekAndReadAudioBlock(1000000L, decoded, 0));
		final int count = decoder.seekAndReadAudioBlock(32, decoded, 0);
		assertTrue(count > 0);
		decoder.close();
		decoder.close();
		assertNull(decoder.streamInfo);
	}

	@Test
	public void metadataBlocksAreConsumedOnceAndSeekTableIsPresent() throws IOException {
		final FlacDecoder decoder = new FlacDecoder(FlacTestSupport.flac(
				FlacTestSupport.block(false, 0, FlacTestSupport.streamInfoPayload()),
				FlacTestSupport.block(true, 3,
						FlacTestSupport.seekTablePayload(new long[] { 0L }, new long[] { 0L }, new int[] { 16 }))));
		assertNotNull(decoder.readAndHandleMetadataBlock());
		final Object[] second = decoder.readAndHandleMetadataBlock();
		assertEquals(3, ((Integer) second[0]).intValue());
		assertNotNull(decoder.seekTable);
		assertEquals(1, decoder.seekTable.points.size());
		assertNull(decoder.readAndHandleMetadataBlock());
		decoder.close();
	}
}
