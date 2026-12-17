package io.nayuki.flac;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import io.nayuki.flac.common.StreamInfo;
import io.nayuki.flac.decode.FlacDecoder;
import io.nayuki.flac.encode.BitOutputStream;
import io.nayuki.flac.encode.FlacEncoder;
import io.nayuki.flac.encode.SearchOptions;

import org.junit.jupiter.api.Test;

// 验证内存编码的 FLAC 由解码器读回后流信息、块大小与样本值逐项一致。
public class FlacRoundTripContractTest {

	// 单声道固定样本的元数据块与全部音频块应逐项往返一致。
	@Test
	public void monoSamplesRoundTrip() throws IOException {
		final int[][] samples = fixedSamples(1, 36);
		final byte[] encoded = encode(samples, 44100);
		final FlacDecoder decoder = new FlacDecoder(encoded);
		final Object[] metadata = decoder.readAndHandleMetadataBlock();
		assertNotNull(metadata);
		assertEquals(0, ((Integer) metadata[0]).intValue());
		assertEquals(34, ((byte[]) metadata[1]).length);
		assertEquals(44100, decoder.streamInfo.sampleRate);
		assertEquals(1, decoder.streamInfo.numChannels);
		assertEquals(16, decoder.streamInfo.sampleDepth);
		assertEquals(36L, decoder.streamInfo.numSamples);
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
		assertEquals(36, offset);
		assertEquals(3, blocks);
		for (int i = 0; i < samples[0].length; i++) {
			assertEquals(samples[0][i], decoded[0][i]);
		}
		assertEquals(0, decoder.readAudioBlock(decoded, 0));
	}

	// 双声道固定样本的每个通道都应逐项往返一致。
	@Test
	public void stereoSamplesRoundTrip() throws IOException {
		final int[][] samples = fixedSamples(2, 36);
		final FlacDecoder decoder = new FlacDecoder(encode(samples, 22050));
		assertNotNull(decoder.readAndHandleMetadataBlock());
		assertEquals(22050, decoder.streamInfo.sampleRate);
		assertEquals(2, decoder.streamInfo.numChannels);
		assertEquals(36L, decoder.streamInfo.numSamples);
		final int[][] decoded = new int[2][64];
		int offset = 0;
		int blocks = 0;
		int count = decoder.readAudioBlock(decoded, offset);
		while (count != 0) {
			assertTrue(count <= 16);
			offset += count;
			blocks++;
			count = decoder.readAudioBlock(decoded, offset);
		}
		assertEquals(36, offset);
		assertEquals(3, blocks);
		for (int channel = 0; channel < 2; channel++) {
			for (int i = 0; i < samples[channel].length; i++) {
				assertEquals(samples[channel][i], decoded[channel][i]);
			}
		}
	}

	// 元数据全部消耗后再读块应返回空，不再有可返回的元数据块。
	@Test
	public void metadataBlocksAreConsumedOnce() throws IOException {
		final FlacDecoder decoder = new FlacDecoder(encode(fixedSamples(1, 16), 8000));
		assertNotNull(decoder.readAndHandleMetadataBlock());
		assertNull(decoder.readAndHandleMetadataBlock());
	}

	// 用固定样本与固定编码选项在内存生成完整 FLAC 字节数组。
	private static byte[] encode(final int[][] samples, final int sampleRate) throws IOException {
		final int blockSize = 16;
		final StreamInfo info = new StreamInfo();
		info.minBlockSize = blockSize;
		info.maxBlockSize = blockSize;
		info.sampleRate = sampleRate;
		info.numChannels = samples.length;
		info.sampleDepth = 16;
		info.numSamples = samples[0].length;
		info.md5Hash = StreamInfo.getMd5Hash(samples, 16);
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		out.writeInt(32, 0x664C6143);
		info.write(true, out);
		new FlacEncoder(info, samples, blockSize, SearchOptions.SUBSET_ONLY_FIXED, out);
		out.flush();
		return bytes.toByteArray();
	}

	// 构造确定性的固定样本数组，不使用随机数与墙钟时间。
	private static int[][] fixedSamples(final int channels, final int length) {
		final int[][] result = new int[channels][length];
		for (int channel = 0; channel < channels; channel++) {
			for (int i = 0; i < length; i++) {
				result[channel][i] = ((i + 1) * (channel + 3) * 257) % 4096 - 2048;
			}
		}
		return result;
	}
}
