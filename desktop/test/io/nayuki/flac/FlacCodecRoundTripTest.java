package io.nayuki.flac;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;

import io.nayuki.flac.common.FrameInfo;
import io.nayuki.flac.common.StreamInfo;
import io.nayuki.flac.decode.ByteArrayFlacInput;
import io.nayuki.flac.decode.FlacDecoder;
import io.nayuki.flac.decode.FrameDecoder;
import io.nayuki.flac.encode.SearchOptions;

import org.junit.jupiter.api.Test;

// 验证不同搜索选项与样本特征下的内存 FLAC 编码/解码往返与帧头分派。
public class FlacCodecRoundTripTest {

	// 常量样本在仅固定预测选项下逐项往返一致。
	@Test
	public void constantSamplesRoundTrip() throws IOException {
		final int[][] samples = FlacTestSupport.constantSamples(1, 36, -5);
		assertRoundTrip(samples, 8000, 16, SearchOptions.SUBSET_ONLY_FIXED, 3);
	}

	// 立体声起伏样本在仅固定预测选项下每通道逐项往返一致。
	@Test
	public void stereoRampSamplesRoundTrip() throws IOException {
		final int[][] samples = FlacTestSupport.rampSamples(2, 36);
		assertRoundTrip(samples, 44100, 16, SearchOptions.SUBSET_ONLY_FIXED, 3);
	}

	// 启用 LPC 搜索后起伏样本仍逐项往返一致且流信息字段可断言。
	@Test
	public void lpcSearchSamplesRoundTrip() throws IOException {
		final int[][] samples = FlacTestSupport.fixedSamples(1, 40);
		final byte[] encoded = FlacTestSupport.encode(samples, 22050, 16, new SearchOptions(0, 4, 2, 3, 0, 5));
		final FlacDecoder decoder = new FlacDecoder(encoded);
		assertNotNull(decoder.readAndHandleMetadataBlock());
		assertEquals(22050, decoder.streamInfo.sampleRate);
		assertEquals(1, decoder.streamInfo.numChannels);
		assertEquals(16, decoder.streamInfo.sampleDepth);
		assertEquals(40L, decoder.streamInfo.numSamples);
		assertArrayEquals(StreamInfo.getMd5Hash(samples, 16), decoder.streamInfo.md5Hash);
		final int[][] decoded = new int[1][64];
		int offset = 0;
		int blocks = 0;
		int count = decoder.readAudioBlock(decoded, offset);
		while (count != 0) {
			assertTrue(count <= 16);
			offset += count;
			blocks++;
			count = decoder.readAudioBlock(decoded, offset);
		}
		assertEquals(40, offset);
		assertEquals(3, blocks);
		for (int i = 0; i < samples[0].length; i++) {
			assertEquals(samples[0][i], decoded[0][i]);
		}
		decoder.close();
	}

	// 更高阶搜索与立体声样本组合也逐项往返一致。
	@Test
	public void bestSearchStereoSamplesRoundTrip() throws IOException {
		final int[][] samples = FlacTestSupport.rampSamples(2, 32);
		assertRoundTrip(samples, 48000, 32, SearchOptions.SUBSET_BEST, 1);
	}

	// 帧解码器可直接从音频段起点读回帧头字段与帧大小。
	@Test
	public void frameDecoderReadsEncodedHeader() throws IOException {
		final int[][] samples = FlacTestSupport.rampSamples(1, 36);
		final byte[] encoded = FlacTestSupport.encode(samples, 44100, 16, SearchOptions.SUBSET_ONLY_FIXED);
		final ByteArrayFlacInput in = new ByteArrayFlacInput(encoded);
		in.seekTo(4 + 38);
		final FrameDecoder frameDec = new FrameDecoder(in, 16);
		final FrameInfo info = frameDec.readFrame(new int[1][64], 0);
		assertNotNull(info);
		assertEquals(16, info.blockSize);
		assertEquals(44100, info.sampleRate);
		assertEquals(16, info.sampleDepth);
		assertEquals(0, info.channelAssignment);
		assertEquals(0L, info.sampleOffset);
		assertTrue(info.frameSize >= 10);
		in.close();
	}

	// 按采样位置跳转读取音频块时返回值与样本一致。
	@Test
	public void seekAndReadReturnsExpectedSamples() throws IOException {
		final int[][] samples = FlacTestSupport.rampSamples(1, 36);
		final byte[] encoded = FlacTestSupport.encode(samples, 44100, 16, SearchOptions.SUBSET_ONLY_FIXED);
		final FlacDecoder decoder = new FlacDecoder(encoded);
		while (decoder.readAndHandleMetadataBlock() != null) {
			// 读完所有元数据块后再跳转读音频。
		}
		final int[][] decoded = new int[1][64];
		final int count = decoder.seekAndReadAudioBlock(20, decoded, 0);
		assertEquals(12, count);
		for (int i = 0; i < count; i++) {
			assertEquals(samples[0][20 + i], decoded[0][i]);
		}
		decoder.close();
	}

	// 用给定样本、采样率、块大小与选项编码并逐项解码断言。
	private static void assertRoundTrip(final int[][] samples, final int sampleRate, final int blockSize,
			final SearchOptions opt, final int expectedBlocks) throws IOException {
		final byte[] encoded = FlacTestSupport.encode(samples, sampleRate, blockSize, opt);
		final FlacDecoder decoder = new FlacDecoder(encoded);
		assertNotNull(decoder.readAndHandleMetadataBlock());
		assertEquals(sampleRate, decoder.streamInfo.sampleRate);
		assertEquals(samples.length, decoder.streamInfo.numChannels);
		assertEquals(samples[0].length, decoder.streamInfo.numSamples);
		final int[][] decoded = new int[samples.length][128];
		int offset = 0;
		int blocks = 0;
		int count = decoder.readAudioBlock(decoded, offset);
		while (count != 0) {
			assertTrue(count <= blockSize);
			offset += count;
			blocks++;
			count = decoder.readAudioBlock(decoded, offset);
		}
		assertEquals(samples[0].length, offset);
		assertEquals(expectedBlocks, blocks);
		for (int channel = 0; channel < samples.length; channel++) {
			for (int i = 0; i < samples[channel].length; i++) {
				assertEquals(samples[channel][i], decoded[channel][i]);
			}
		}
		assertEquals(0, decoder.readAudioBlock(decoded, 0));
		decoder.close();
	}
}
