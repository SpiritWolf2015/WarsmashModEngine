package com.etheller.warsmash.audio;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

// 内存 WAV 测试数据装配：只构造固定字节数组，不触碰图形上下文与音频设备。
public final class WavTestDataFactory {

	private WavTestDataFactory() {
	}

	// 按标准 44 字节头构造完整 WAV，可在 data 块之后附加额外字节。
	public static byte[] wav(final int format, final int channels, final int sampleRate, final int bitsPerSample,
			final byte[] data, final byte[] trailing) throws IOException {
		final ByteArrayOutputStream out = new ByteArrayOutputStream();
		out.write(ascii("RIFF"));
		writeLe32(out, 36 + data.length);
		out.write(ascii("WAVE"));
		out.write(chunk("fmt ", fmtPayload(format, channels, sampleRate, bitsPerSample)));
		out.write(chunk("data", data));
		if (trailing != null) {
			out.write(trailing);
		}
		return out.toByteArray();
	}

	// 构造一个带四字符标识与小端长度前缀的块。
	public static byte[] chunk(final String id, final byte[] payload) throws IOException {
		final ByteArrayOutputStream out = new ByteArrayOutputStream();
		out.write(ascii(id));
		writeLe32(out, payload.length);
		out.write(payload);
		return out.toByteArray();
	}

	// 把指定偏移处的四字符块标识替换为另一个标识，用于缺失块等价类。
	public static byte[] replaceChunkId(final byte[] source, final int offset, final String id) {
		final byte[] result = source.clone();
		final byte[] label = ascii(id);
		for (int i = 0; i < 4; i++) {
			result[offset + i] = label[i];
		}
		return result;
	}

	// 顺序拼接多个内存字节片段。
	public static byte[] concat(final byte[]... parts) throws IOException {
		final ByteArrayOutputStream out = new ByteArrayOutputStream();
		for (int i = 0; i < parts.length; i++) {
			out.write(parts[i]);
		}
		return out.toByteArray();
	}

	// 按指定缓冲区大小分批读尽被测流，返回实际读到的字节序列。
	public static byte[] readAll(final WavInputStream stream, final int bufferSize) throws IOException {
		final ByteArrayOutputStream collected = new ByteArrayOutputStream();
		final byte[] buffer = new byte[bufferSize];
		int count = stream.read(buffer);
		while (count != -1) {
			collected.write(buffer, 0, count);
			count = stream.read(buffer);
		}
		return collected.toByteArray();
	}

	// 以 ASCII 编码取固定标签字节。
	public static byte[] ascii(final String text) {
		return text.getBytes(StandardCharsets.US_ASCII);
	}

	// 以小端序写出 16 位整数。
	public static void writeLe16(final ByteArrayOutputStream out, final int value) {
		out.write(value & 0xff);
		out.write((value >>> 8) & 0xff);
	}

	// 以小端序写出 32 位整数。
	public static void writeLe32(final ByteArrayOutputStream out, final int value) {
		writeLe16(out, value & 0xffff);
		writeLe16(out, (value >>> 16) & 0xffff);
	}

	// 以内存字节数组构造被测流，具名文件仅用于失败信息。
	public static WavInputStream stream(final byte[] bytes, final String name) {
		return new WavInputStream(new ByteArrayInputStream(bytes), name);
	}

	private static byte[] fmtPayload(final int format, final int channels, final int sampleRate,
			final int bitsPerSample) throws IOException {
		final ByteArrayOutputStream out = new ByteArrayOutputStream();
		writeLe16(out, format);
		writeLe16(out, channels);
		writeLe32(out, sampleRate);
		writeLe32(out, sampleRate * channels * bitsPerSample / 8);
		writeLe16(out, channels * bitsPerSample / 8);
		writeLe16(out, bitsPerSample);
		return out.toByteArray();
	}
}
