package com.etheller.warsmash.audio;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;

import org.junit.jupiter.api.Test;

// 验证 WAV 头字段、分批采样读取与 data 块边界的可观察契约。
public class WavInputStreamContractTest {

	// 单声道 16 位 PCM 的头字段与分批读取字节序列应与固定输入一致。
	@Test
	public void validMonoHeaderAndSamplesAreAsserted() throws IOException {
		final byte[] samples = new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 };
		final byte[] trailing = new byte[] { 99, 98 };
		final WavInputStream stream = WavTestDataFactory.stream(
				WavTestDataFactory.wav(1, 1, 22050, 16, samples, trailing), "mono-memory");
		assertEquals(1, stream.channels);
		assertEquals(22050, stream.sampleRate);
		assertEquals(samples.length, stream.dataRemaining);
		assertArrayEquals(samples, WavTestDataFactory.readAll(stream, 3));
		assertEquals(0, stream.dataRemaining);
		assertEquals(-1, stream.read(new byte[4]));
	}

	// 双声道头与整数倍缓冲区读取同样按固定输入断言。
	@Test
	public void validStereoHeaderAndSamplesAreAsserted() throws IOException {
		final byte[] samples = new byte[] { 11, 12, 13, 14, 15, 16, 17, 18 };
		final WavInputStream stream = WavTestDataFactory.stream(
				WavTestDataFactory.wav(1, 2, 44100, 16, samples, null), "stereo-memory");
		assertEquals(2, stream.channels);
		assertEquals(44100, stream.sampleRate);
		assertEquals(samples.length, stream.dataRemaining);
		assertArrayEquals(samples, WavTestDataFactory.readAll(stream, 4));
		assertEquals(0, stream.dataRemaining);
	}

	// data 块之后的附加字节不应进入采样数据，且读尽后返回流结束标记。
	@Test
	public void trailingBytesNeverEnterSampleData() throws IOException {
		final byte[] samples = new byte[] { 21, 22, 23, 24, 25 };
		final byte[] trailing = new byte[] { 60, 61, 62, 63 };
		final WavInputStream stream = WavTestDataFactory.stream(
				WavTestDataFactory.wav(1, 1, 8000, 16, samples, trailing), "trailing-memory");
		assertEquals(samples.length, stream.dataRemaining);
		assertArrayEquals(samples, WavTestDataFactory.readAll(stream, 2));
		assertEquals(-1, stream.read(new byte[2]));
	}
}
