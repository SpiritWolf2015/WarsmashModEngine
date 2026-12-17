package io.nayuki.flac.common;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

import io.nayuki.flac.FlacTestSupport;
import io.nayuki.flac.decode.DataFormatException;
import io.nayuki.flac.encode.BitOutputStream;

import org.junit.jupiter.api.Test;

// 验证流信息值对象的默认值、字节往返、状态校验与 MD5 计算边界。
public class StreamInfoContractTest {

	// 空白构造把未知字段设为 0 或空哈希，并把若干字段设为非法值。
	@Test
	public void defaultFieldsAreUnknown() {
		final StreamInfo info = new StreamInfo();
		assertEquals(0, info.minBlockSize);
		assertEquals(0, info.maxBlockSize);
		assertEquals(0, info.minFrameSize);
		assertEquals(0, info.maxFrameSize);
		assertEquals(0, info.sampleRate);
		assertEquals(0, info.numChannels);
		assertEquals(0, info.sampleDepth);
		assertEquals(0L, info.numSamples);
		assertArrayEquals(new byte[16], info.md5Hash);
	}

	// 34 字节载荷解析后各字段与构造时的固定值逐项一致。
	@Test
	public void parsedPayloadFieldsMatch() throws IOException {
		final StreamInfo info = new StreamInfo(FlacTestSupport.streamInfoPayload(192, 576, 10, 20, 48000, 2, 16,
				100000L));
		assertEquals(192, info.minBlockSize);
		assertEquals(576, info.maxBlockSize);
		assertEquals(10, info.minFrameSize);
		assertEquals(20, info.maxFrameSize);
		assertEquals(48000, info.sampleRate);
		assertEquals(2, info.numChannels);
		assertEquals(16, info.sampleDepth);
		assertEquals(100000L, info.numSamples);
		assertArrayEquals(new byte[16], info.md5Hash);
	}

	// 写出恰好 38 字节，去掉四字节头后解析回同等字段。
	@Test
	public void writeThenParseRoundTrip() throws IOException {
		final StreamInfo original = validInfo();
		original.minBlockSize = 256;
		original.maxBlockSize = 256;
		original.minFrameSize = 11;
		original.maxFrameSize = 22;
		original.numSamples = 4096L;
		for (int i = 0; i < original.md5Hash.length; i++) {
			original.md5Hash[i] = (byte) (i * 7);
		}
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		original.write(true, out);
		out.flush();
		final byte[] written = bytes.toByteArray();
		assertEquals(38, written.length);
		assertEquals(0x80, written[0] & 0xFF);
		assertEquals(0, written[1]);
		assertEquals(0, written[2]);
		assertEquals(34, written[3]);
		final byte[] payload = Arrays.copyOfRange(written, 4, written.length);
		final StreamInfo parsed = new StreamInfo(payload);
		assertEquals(256, parsed.minBlockSize);
		assertEquals(256, parsed.maxBlockSize);
		assertEquals(11, parsed.minFrameSize);
		assertEquals(22, parsed.maxFrameSize);
		assertEquals(44100, parsed.sampleRate);
		assertEquals(1, parsed.numChannels);
		assertEquals(16, parsed.sampleDepth);
		assertEquals(4096L, parsed.numSamples);
		assertArrayEquals(original.md5Hash, parsed.md5Hash);
	}

	// 非 34 字节载荷与各类非法解析字段均有专属英文失败原因。
	@Test
	public void invalidPayloadsFailWithReasons() throws IOException {
		expectIllegalArgument("Invalid data length", new byte[33]);
		expectDataFormat("Minimum block size less than 16",
				FlacTestSupport.streamInfoPayload(15, 16, 0, 0, 44100, 1, 16, 0L));
		expectDataFormat("Maximum block size less than minimum block size",
				FlacTestSupport.streamInfoPayload(576, 192, 0, 0, 44100, 1, 16, 0L));
		expectDataFormat("Maximum frame size less than minimum frame size",
				FlacTestSupport.streamInfoPayload(16, 16, 20, 10, 44100, 1, 16, 0L));
		expectDataFormat("Invalid sample rate",
				FlacTestSupport.streamInfoPayload(16, 16, 0, 0, 0, 1, 16, 0L));
	}

	// checkValues 对超出各字段取值范围的状态给出专属英文失败原因。
	@Test
	public void checkValuesRejectsInvalidFields() {
		StreamInfo info = validInfo();
		info.minBlockSize = 65536;
		expectCheckFailure("Invalid minimum block size", info);
		info = validInfo();
		info.maxBlockSize = 65536;
		expectCheckFailure("Invalid maximum block size", info);
		info = validInfo();
		info.minFrameSize = 1 << 24;
		expectCheckFailure("Invalid minimum frame size", info);
		info = validInfo();
		info.maxFrameSize = 1 << 24;
		expectCheckFailure("Invalid maximum frame size", info);
	}

	// checkValues 对流属性与哈希数组的非法组合给出专属失败原因。
	@Test
	public void checkValuesRejectsStreamProperties() {
		StreamInfo info = validInfo();
		info.sampleRate = 0;
		expectCheckFailure("Invalid sample rate", info);
		info = validInfo();
		info.sampleRate = 1 << 20;
		expectCheckFailure("Invalid sample rate", info);
		info = validInfo();
		info.numChannels = 0;
		expectCheckFailure("Invalid number of channels", info);
		info = validInfo();
		info.numChannels = 9;
		expectCheckFailure("Invalid number of channels", info);
		info = validInfo();
		info.sampleDepth = 3;
		expectCheckFailure("Invalid sample depth", info);
		info = validInfo();
		info.sampleDepth = 33;
		expectCheckFailure("Invalid sample depth", info);
		info = validInfo();
		info.numSamples = 1L << 36;
		expectCheckFailure("Invalid number of samples", info);
		info = validInfo();
		info.md5Hash = new byte[15];
		expectCheckFailure("Invalid MD5 hash length", info);
		info = validInfo();
		info.md5Hash = null;
		try {
			info.checkValues();
			fail("expected NullPointerException");
		}
		catch (final NullPointerException ex) {
			assertEquals(null, ex.getMessage());
		}
		validInfo().checkValues();
	}

	// checkFrame 对声道、采样率、位深与块/帧大小不符给出专属失败原因。
	@Test
	public void checkFrameRejectsInconsistentFrames() {
		final StreamInfo info = validInfo();
		info.numSamples = 4096L;
		info.minFrameSize = 10;
		info.maxFrameSize = 100;
		expectFrameFailure("Channel count mismatch", info, frame(2, 16, 16, 44100, 50));
		expectFrameFailure("Sample rate mismatch", info, frame(1, 16, 16, 48000, 50));
		expectFrameFailure("Sample depth mismatch", info, frame(1, 16, 24, 44100, 50));
		expectFrameFailure("Block size exceeds maximum", info, frame(1, 32, 16, 44100, 50));
		expectFrameFailure("Frame size less than minimum", info, frame(1, 16, 16, 44100, 9));
		expectFrameFailure("Frame size exceeds maximum", info, frame(1, 16, 16, 44100, 101));
		info.checkFrame(frame(1, 16, 16, -1, 50));
		info.checkFrame(frame(1, 16, -1, 44100, 50));
	}

	// 总采样数非零时块大小超过总数给出专属失败原因，且优先于最大块大小。
	@Test
	public void checkFrameRejectsOversizedBlockAgainstTotalSamples() {
		final StreamInfo info = validInfo();
		info.numSamples = 32L;
		expectFrameFailure("Block size exceeds total number of samples", info, frame(1, 64, 16, 44100, 50));
	}

	// MD5 哈希与独立计算的小端交错字节流一致，且不同深度产生不同结果。
	@Test
	public void md5HashMatchesLittleEndianBytes() throws NoSuchAlgorithmException {
		final int[][] samples = { { -1, 0, 1, 258 }, { 32767, -32768, 12345, -4321 } };
		final byte[] hash8 = StreamInfo.getMd5Hash(samples, 8);
		final byte[] hash16 = StreamInfo.getMd5Hash(samples, 16);
		final byte[] hash24 = StreamInfo.getMd5Hash(samples, 24);
		final byte[] hash32 = StreamInfo.getMd5Hash(samples, 32);
		assertEquals(16, hash8.length);
		assertEquals(16, hash16.length);
		assertArrayEquals(hash16, StreamInfo.getMd5Hash(samples, 16));
		assertNotEquals(Arrays.toString(hash8), Arrays.toString(hash16));
		assertNotEquals(Arrays.toString(hash16), Arrays.toString(hash24));
		assertNotEquals(Arrays.toString(hash24), Arrays.toString(hash32));
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		for (int i = 0; i < samples[0].length; i++) {
			for (int channel = 0; channel < samples.length; channel++) {
				final int val = samples[channel][i];
				bytes.write(val & 0xFF);
				bytes.write((val >>> 8) & 0xFF);
			}
		}
		assertArrayEquals(MessageDigest.getInstance("MD5").digest(bytes.toByteArray()), hash16);
	}

	// 2048 样本的哈希缓冲区边界两侧结果稳定且与样本内容相关。
	@Test
	public void md5HashHandlesBufferBoundary() {
		final int[][] shortSamples = FlacTestSupport.rampSamples(1, 2048);
		final int[][] longSamples = FlacTestSupport.rampSamples(1, 2049);
		final byte[] shortHash = StreamInfo.getMd5Hash(shortSamples, 16);
		final byte[] longHash = StreamInfo.getMd5Hash(longSamples, 16);
		assertEquals(16, shortHash.length);
		assertArrayEquals(shortHash, StreamInfo.getMd5Hash(shortSamples, 16));
		assertNotEquals(Arrays.toString(shortHash), Arrays.toString(longHash));
	}

	// 不支持的位深与空输入给出可断言的失败原因。
	@Test
	public void md5HashRejectsInvalidDepth() {
		final int[][] samples = FlacTestSupport.rampSamples(1, 4);
		for (int depth = 0; depth <= 40; depth++) {
			if (depth == 0 || (depth % 8 == 0 && depth >= 8 && depth <= 32)) {
				assertEquals(16, StreamInfo.getMd5Hash(samples, depth).length);
			} else {
				final int current = depth;
				try {
					StreamInfo.getMd5Hash(samples, current);
					fail("expected Unsupported bit depth");
				}
				catch (final IllegalArgumentException ex) {
					assertEquals("Unsupported bit depth", ex.getMessage());
				}
			}
		}
		try {
			StreamInfo.getMd5Hash(null, 16);
			fail("expected NullPointerException");
		}
		catch (final NullPointerException ex) {
			assertEquals(null, ex.getMessage());
		}
	}

	// 构造一份各字段合法的流信息对象。
	private static StreamInfo validInfo() {
		final StreamInfo info = new StreamInfo();
		info.minBlockSize = 16;
		info.maxBlockSize = 16;
		info.sampleRate = 44100;
		info.numChannels = 1;
		info.sampleDepth = 16;
		return info;
	}

	// 按给定字段构造一份帧头信息。
	private static FrameInfo frame(final int channels, final int blockSize, final int depth, final int rate,
			final int frameSize) {
		final FrameInfo result = new FrameInfo();
		result.numChannels = channels;
		result.blockSize = blockSize;
		result.sampleDepth = depth;
		result.sampleRate = rate;
		result.frameSize = frameSize;
		return result;
	}

	// 断言给定流信息状态触发 checkValues 的指定失败原因。
	private static void expectCheckFailure(final String reason, final StreamInfo info) {
		try {
			info.checkValues();
			fail("expected IllegalStateException");
		}
		catch (final IllegalStateException ex) {
			assertEquals(reason, ex.getMessage());
		}
	}

	// 断言给定帧头触发 checkFrame 的指定失败原因。
	private static void expectFrameFailure(final String reason, final StreamInfo info, final FrameInfo meta) {
		try {
			info.checkFrame(meta);
			fail("expected DataFormatException");
		}
		catch (final DataFormatException ex) {
			assertEquals(reason, ex.getMessage());
		}
	}

	// 断言给定载荷触发 StreamInfo 解析的指定失败原因。
	private static void expectDataFormat(final String reason, final byte[] payload) {
		try {
			new StreamInfo(payload);
			fail("expected DataFormatException");
		}
		catch (final DataFormatException ex) {
			assertEquals(reason, ex.getMessage());
		}
	}

	// 断言给定载荷触发非法长度失败原因。
	private static void expectIllegalArgument(final String reason, final byte[] payload) {
		try {
			new StreamInfo(payload);
			fail("expected IllegalArgumentException");
		}
		catch (final IllegalArgumentException ex) {
			assertEquals(reason, ex.getMessage());
		}
	}
}
