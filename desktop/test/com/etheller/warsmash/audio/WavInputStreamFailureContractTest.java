package com.etheller.warsmash.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import com.badlogic.gdx.utils.GdxRuntimeException;

import org.junit.jupiter.api.Test;

// 验证不合规 WAV 输入的可断言英文失败原因，不放宽断言也不吞异常。
public class WavInputStreamFailureContractTest {

	// 缺少 RIFF 标识时给出 RIFF 专属原因。
	@Test
	public void missingRiffMarkerFails() throws IOException {
		final byte[] source = valid();
		assertEquals("RIFF header not found: riff-memory",
				failureReason(WavTestDataFactory.replaceChunkId(source, 0, "RIFX"), "riff-memory"));
	}

	// 缺少 WAVE 标识时给出 WAVE 专属原因。
	@Test
	public void missingWaveMarkerFails() throws IOException {
		final byte[] source = valid();
		assertEquals("Invalid wave file header: wave-memory",
				failureReason(WavTestDataFactory.replaceChunkId(source, 8, "WAVX"), "wave-memory"));
	}

	// 非 PCM 格式码按具体格式名与数值报告。
	@Test
	public void nonPcmFormatFails() throws IOException {
		assertEquals("WAV files must be PCM, unsupported format: IEEE float (3)",
				failureReason(WavTestDataFactory.wav(3, 1, 22050, 16, validSamples(), null), "format-memory"));
	}

	// 通道数不是 1 或 2 时报告实际数值。
	@Test
	public void invalidChannelCountFails() throws IOException {
		assertEquals("WAV files must have 1 or 2 channels: 3",
				failureReason(WavTestDataFactory.wav(1, 3, 22050, 16, validSamples(), null), "channels-memory"));
	}

	// 位深不是 16 位时报告实际数值。
	@Test
	public void invalidSampleDepthFails() throws IOException {
		assertEquals("WAV files must have 16 bits per sample: 8",
				failureReason(WavTestDataFactory.wav(1, 1, 22050, 8, validSamples(), null), "depth-memory"));
	}

	// 缺少 fmt 块时给出块未找到原因。
	@Test
	public void missingFmtChunkFails() throws IOException {
		assertEquals("Chunk not found: fmt ",
				failureReason(WavTestDataFactory.replaceChunkId(valid(), 12, "junk"), "no-fmt-memory"));
	}

	// 缺少 data 块时给出块未找到原因。
	@Test
	public void missingDataChunkFails() throws IOException {
		assertEquals("Chunk not found: data",
				failureReason(WavTestDataFactory.replaceChunkId(valid(), 36, "junk"), "no-data-memory"));
	}

	// 块声明长度超出实际字节时以流结束异常失败。
	@Test
	public void truncatedChunkFails() throws IOException {
		final ByteArrayOutputStream out = new ByteArrayOutputStream();
		out.write(WavTestDataFactory.ascii("RIFF"));
		WavTestDataFactory.writeLe32(out, 4);
		out.write(WavTestDataFactory.ascii("WAVE"));
		out.write(WavTestDataFactory.ascii("junk"));
		WavTestDataFactory.writeLe32(out, 100);
		assertEquals("Unable to skip.", failureReason(out.toByteArray(), "truncated-memory"));
	}

	// 返回构造期包装异常的原因文本，未抛异常时返回空文本以便断言失败。
	private static String failureReason(final byte[] bytes, final String name) {
		try {
			WavTestDataFactory.stream(bytes, name);
			return "";
		}
		catch (final GdxRuntimeException ex) {
			assertEquals("Error reading WAV file: " + name, ex.getMessage());
			final Throwable cause = ex.getCause();
			assertNotNull(cause);
			return cause.getMessage();
		}
	}

	// 构造一份固定有效 WAV 供块标识替换。
	private static byte[] valid() throws IOException {
		return WavTestDataFactory.wav(1, 1, 22050, 16, validSamples(), null);
	}

	// 固定采样数据。
	private static byte[] validSamples() {
		return new byte[] { 1, 2, 3, 4, 5, 6, 7, 8 };
	}
}
