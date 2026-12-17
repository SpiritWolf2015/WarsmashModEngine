package io.nayuki.flac.encode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import io.nayuki.flac.FlacTestSupport;
import io.nayuki.flac.decode.FlacDecoder;

import org.junit.jupiter.api.Test;

/** 职责：用固定样本与搜索选项验证 FLAC 编码器 LPC 分派、size estimate、写出位流与逐样本往返。 */
public class FlacEncoderLpcDispatchTest {

	private static long[] longSamples(final int[][] samples, final int channel) {
		final long[] result = new long[samples[channel].length];
		for (int i = 0; i < result.length; i++) {
			result[i] = samples[channel][i];
		}
		return result;
	}

	private static long[][] longChannels(final int[][] samples) {
		final long[][] result = new long[samples.length][];
		for (int channel = 0; channel < samples.length; channel++) {
			result[channel] = longSamples(samples, channel);
		}
		return result;
	}

	@Test
	public void frameComputeBestDispatchesMonoAndStereoModes() {
		final long[][] mono = longChannels(FlacTestSupport.fixedSamples(1, 32));
		final SizeEstimate<FrameEncoder> monoBest = FrameEncoder.computeBest(0, mono, 16, 44100,
				SearchOptions.SUBSET_MEDIUM);
		assertTrue(monoBest.sizeEstimate > 0);
		assertNotNull(monoBest.encoder);
		assertEquals(0, monoBest.encoder.metadata.channelAssignment);
		assertEquals(32, monoBest.encoder.metadata.blockSize);
		assertEquals(44100, monoBest.encoder.metadata.sampleRate);

		final long[][] stereo = longChannels(FlacTestSupport.rampSamples(2, 32));
		final SearchOptions[] options = { SearchOptions.SUBSET_ONLY_FIXED, SearchOptions.SUBSET_MEDIUM,
				SearchOptions.SUBSET_BEST, new SearchOptions(0, 2, 2, 6, 1, 6) };
		for (final SearchOptions opt : options) {
			final SizeEstimate<FrameEncoder> best = FrameEncoder.computeBest(16, stereo, 16, 48000, opt);
			assertTrue(best.sizeEstimate > 0);
			assertTrue((best.encoder.metadata.channelAssignment >= 1)
					&& (best.encoder.metadata.channelAssignment <= 10));
			assertEquals(16, best.encoder.metadata.sampleOffset);
		}
	}

	@Test
	public void lpcComputeBestAssertsOrdersAndInvalidArguments() {
		final long[] samples = longSamples(FlacTestSupport.fixedSamples(1, 48), 0);
		final FastDotProduct fdp = new FastDotProduct(samples, 12);
		final SizeEstimate<SubframeEncoder> best = LinearPredictiveEncoder.computeBest(samples, 0, 16, 4, 0, fdp, 6);
		assertTrue(best.sizeEstimate > 0);
		assertNotNull(best.encoder);
		final SizeEstimate<SubframeEncoder> rounded = LinearPredictiveEncoder.computeBest(samples, 0, 16, 4, 2, fdp,
				6);
		assertTrue(rounded.sizeEstimate > 0);
		try {
			LinearPredictiveEncoder.computeBest(samples, 0, 16, 0, 0, fdp, 6);
			fail("Expected IllegalArgumentException for zero order");
		}
		catch (final IllegalArgumentException expected) {
			assertTrue(expected.getMessage() == null);
		}
		try {
			LinearPredictiveEncoder.computeBest(samples, 0, 16, 33, 0, fdp, 6);
			fail("Expected IllegalArgumentException for excessive order");
		}
		catch (final IllegalArgumentException expected) {
			assertTrue(expected.getMessage() == null);
		}
		try {
			LinearPredictiveEncoder.computeBest(samples, 0, 16, 4, 5, fdp, 6);
			fail("Expected IllegalArgumentException for excessive round variables");
		}
		catch (final IllegalArgumentException expected) {
			assertTrue(expected.getMessage() == null);
		}
	}

	@Test
	public void frameEncoderWritesHeaderAndRejectsInvalidBlockSize() throws IOException {
		final long[][] samples = longChannels(FlacTestSupport.fixedSamples(1, 32));
		final FrameEncoder encoder = FrameEncoder.computeBest(0, samples, 16, 44100,
				SearchOptions.SUBSET_MEDIUM).encoder;
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		encoder.encode(samples, out);
		out.flush();
		assertTrue(bytes.size() > 4);
		try {
			final long[][] shorter = new long[][] { new long[16] };
			encoder.encode(shorter, out);
			fail("Expected IllegalArgumentException for mismatched block size");
		}
		catch (final IllegalArgumentException expected) {
			assertTrue(expected.getMessage() == null);
		}
	}

	@Test
	public void searchOptionsProduceReproducibleRoundTrips() throws IOException {
		final int[][] samples = FlacTestSupport.rampSamples(2, 32);
		final SearchOptions[] options = { SearchOptions.SUBSET_MEDIUM, SearchOptions.SUBSET_BEST };
		for (final SearchOptions opt : options) {
			final byte[] encoded = FlacTestSupport.encode(samples, 22050, 16, opt);
			final FlacDecoder decoder = new FlacDecoder(encoded);
			while (decoder.readAndHandleMetadataBlock() != null) {
				// 消费全部元数据块。
			}
			final int[][] decoded = new int[2][64];
			int offset = 0;
			int count = decoder.readAudioBlock(decoded, offset);
			while (count != 0) {
				offset += count;
				count = decoder.readAudioBlock(decoded, offset);
			}
			assertEquals(samples[0].length, offset);
			for (int channel = 0; channel < 2; channel++) {
				for (int i = 0; i < samples[channel].length; i++) {
					assertEquals(samples[channel][i], decoded[channel][i]);
				}
			}
			decoder.close();
		}
	}
}
