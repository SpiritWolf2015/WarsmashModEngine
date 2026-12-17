package io.nayuki.flac;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import io.nayuki.flac.common.FrameInfo;
import io.nayuki.flac.common.StreamInfo;
import io.nayuki.flac.encode.BitOutputStream;
import io.nayuki.flac.encode.FlacEncoder;
import io.nayuki.flac.encode.SearchOptions;

// FLAC 内存装配工具：固定样本、元数据块、帧头与完整流的字节数组构造。
public final class FlacTestSupport {

	private FlacTestSupport() {
	}

	// 用固定样本与固定编码选项在内存生成完整 FLAC 字节数组。
	public static byte[] encode(final int[][] samples, final int sampleRate, final int blockSize,
			final SearchOptions opt) throws IOException {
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
		new FlacEncoder(info, samples, blockSize, opt, out);
		out.flush();
		return bytes.toByteArray();
	}

	// 按给定元数据块顺序拼装带 magic 的内存 FLAC 字节数组。
	public static byte[] flac(final byte[]... blocks) throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		bytes.write(new byte[] { 0x66, 0x4C, 0x61, 0x43 });
		for (int i = 0; i < blocks.length; i++) {
			bytes.write(blocks[i]);
		}
		return bytes.toByteArray();
	}

	// 按 last 标志、类型与载荷写出一个完整元数据块。
	public static byte[] block(final boolean last, final int type, final byte[] payload) throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		out.writeInt(1, last ? 1 : 0);
		out.writeInt(7, type);
		out.writeInt(24, payload.length);
		for (int i = 0; i < payload.length; i++) {
			out.writeInt(8, payload[i]);
		}
		out.flush();
		return bytes.toByteArray();
	}

	// 构造一份固定且合法的 34 字节流信息载荷。
	public static byte[] streamInfoPayload() throws IOException {
		return streamInfoPayload(16, 16, 0, 0, 44100, 1, 16, 16L);
	}

	// 按给定各字段构造 34 字节流信息载荷，不校验字段是否合法。
	public static byte[] streamInfoPayload(final int minBlockSize, final int maxBlockSize, final int minFrameSize,
			final int maxFrameSize, final int sampleRate, final int channels, final int depth, final long numSamples)
			throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		out.writeInt(16, minBlockSize);
		out.writeInt(16, maxBlockSize);
		out.writeInt(24, minFrameSize);
		out.writeInt(24, maxFrameSize);
		out.writeInt(20, sampleRate);
		out.writeInt(3, channels - 1);
		out.writeInt(5, depth - 1);
		out.writeInt(18, (int) (numSamples >>> 18));
		out.writeInt(18, (int) numSamples);
		for (int i = 0; i < 16; i++) {
			out.writeInt(8, 0);
		}
		out.flush();
		return bytes.toByteArray();
	}

	// 按给定三个等长数组构造 seek table 的 18 字节倍数载荷。
	public static byte[] seekTablePayload(final long[] sampleOffsets, final long[] fileOffsets,
			final int[] frameSamples) throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final DataOutputStream out = new DataOutputStream(bytes);
		for (int i = 0; i < sampleOffsets.length; i++) {
			out.writeLong(sampleOffsets[i]);
			out.writeLong(fileOffsets[i]);
			out.writeShort(frameSamples[i]);
		}
		out.flush();
		return bytes.toByteArray();
	}

	// 把给定帧头写成字节数组，供低层输入读回。
	public static byte[] frameHeaderBytes(final FrameInfo info) throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		info.writeHeader(out);
		out.flush();
		return bytes.toByteArray();
	}

	// 构造每通道取值恒定的固定样本数组。
	public static int[][] constantSamples(final int channels, final int length, final int value) {
		final int[][] result = new int[channels][length];
		for (int channel = 0; channel < channels; channel++) {
			for (int i = 0; i < length; i++) {
				result[channel][i] = value;
			}
		}
		return result;
	}

	// 构造每通道线性递增的固定样本数组。
	public static int[][] rampSamples(final int channels, final int length) {
		final int[][] result = new int[channels][length];
		for (int channel = 0; channel < channels; channel++) {
			for (int i = 0; i < length; i++) {
				result[channel][i] = ((i + 1) * (channel + 3) * 257) % 4096 - 2048;
			}
		}
		return result;
	}

	// 构造确定性的起伏样本数组，不使用随机数与墙钟时间。
	public static int[][] fixedSamples(final int channels, final int length) {
		final int[][] result = new int[channels][length];
		for (int channel = 0; channel < channels; channel++) {
			for (int i = 0; i < length; i++) {
				result[channel][i] = ((i * i + channel * 977) % 8191) - 4096;
			}
		}
		return result;
	}
}
