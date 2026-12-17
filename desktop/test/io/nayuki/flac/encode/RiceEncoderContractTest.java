package io.nayuki.flac.encode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import io.nayuki.flac.decode.ByteArrayFlacInput;

import org.junit.jupiter.api.Test;

// 验证 Rice 编码器的最佳分区搜索、位流往返与非法参数等价类。
public class RiceEncoderContractTest {

	// 最佳大小与阶数按 (size << 4) | order 返回，且结果可复现。
	@Test
	public void bestSizeAndOrderIsReproducible() {
		final long[] data = residualData();
		final long first = RiceEncoder.computeBestSizeAndOrder(data, 2, 2);
		assertEquals(first, RiceEncoder.computeBestSizeAndOrder(data, 2, 2));
		final int order = (int) (first & 0xF);
		final long size = first >>> 4;
		assertTrue(order >= 0 && order <= 2);
		assertTrue(size > 0 && size < Integer.MAX_VALUE);
		assertEquals(0, RiceEncoder.computeBestSizeAndOrder(data, 0, 0) & 0xF);
	}

	// 参数越界与超出有符号 53 位的输入给出可断言的失败原因。
	@Test
	public void invalidSearchArgumentsFail() {
		final long[] data = residualData();
		expectSearchFailure(data, -1, 0);
		expectSearchFailure(data, data.length + 1, 0);
		expectSearchFailure(data, 0, -1);
		expectSearchFailure(data, 0, 16);
		final long[] tooLarge = { 1L << 53, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
		expectSearchFailure(tooLarge, 0, 0);
	}

	// 单分区的 Rice 编码写出后由低层输入逐项读回一致。
	@Test
	public void singlePartitionRoundTrip() throws IOException {
		assertRoundTrip(residualData(), 2, 0);
		assertRoundTrip(residualData(), 0, 0);
	}

	// 多分区与 warmup 组合的 Rice 编码均逐项往返一致。
	@Test
	public void multiplePartitionsRoundTrip() throws IOException {
		assertRoundTrip(residualData(), 2, 1);
		assertRoundTrip(residualData(), 4, 2);
		assertRoundTrip(wideData(), 0, 1);
	}

	// encode 的参数越界给出可断言的失败原因。
	@Test
	public void invalidEncodeArgumentsFail() throws IOException {
		final long[] data = residualData();
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		expectEncodeFailure(data, -1, 0, out);
		expectEncodeFailure(data, data.length + 1, 0, out);
		expectEncodeFailure(data, 0, -1, out);
		expectEncodeFailure(data, 0, 16, out);
		final long[] tooLarge = { 1L << 53, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
		expectEncodeFailure(tooLarge, 0, 0, out);
		assertEquals(0, out.getByteCount());
	}

	// 构造确定性的小残差数组，长度是 4 的倍数。
	private static long[] residualData() {
		return new long[] { 0, 1, -1, 2, -2, 3, -3, 4, -4, 5, -5, 6, -6, 7, -7, 8 };
	}

	// 构造幅度更大的确定性残差数组，用于分区参数差异。
	private static long[] wideData() {
		return new long[] { 0, 127, -127, 255, -255, 1023, -1023, 31, -31, 63, -63, 15, -15, 7, -7, 3 };
	}

	// 编码后按分区参数解析，断言 warmup 之后的每个残差值一致。
	private static void assertRoundTrip(final long[] data, final int warmup, final int order) throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		RiceEncoder.encode(data, warmup, order, out);
		out.alignToByte();
		out.flush();
		bytes.write(new byte[8]);
		final byte[] written = bytes.toByteArray();
		assertTrue(written.length > 0);
		final ByteArrayFlacInput in = new ByteArrayFlacInput(written);
		assertEquals(0, in.readUint(2));
		assertEquals(order, in.readUint(4));
		final long[] result = new long[data.length];
		final int partSize = data.length >>> order;
		final int numPartitions = 1 << order;
		int start = warmup;
		int end = partSize;
		for (int i = 0; i < numPartitions; i++) {
			final int param = in.readUint(4);
			if (param < 15) {
				in.readRiceSignedInts(param, result, start, end);
			} else {
				final int numBits = in.readUint(5);
				for (int j = start; j < end; j++) {
					result[j] = in.readSignedInt(numBits);
				}
			}
			start = end;
			end += partSize;
		}
		for (int i = warmup; i < data.length; i++) {
			assertEquals(data[i], result[i], "residual at index " + i);
		}
		assertTrue(in.getPosition() <= written.length);
		in.close();
	}

	// 断言给定搜索参数触发 IllegalArgumentException。
	private static void expectSearchFailure(final long[] data, final int warmup, final int maxOrder) {
		try {
			RiceEncoder.computeBestSizeAndOrder(data, warmup, maxOrder);
			fail("expected IllegalArgumentException");
		}
		catch (final IllegalArgumentException ex) {
			assertEquals(null, ex.getMessage());
		}
	}

	// 断言给定编码参数触发 IllegalArgumentException。
	private static void expectEncodeFailure(final long[] data, final int warmup, final int order,
			final BitOutputStream out) {
		try {
			RiceEncoder.encode(data, warmup, order, out);
			fail("expected IllegalArgumentException");
		}
		catch (final IllegalArgumentException ex) {
			assertEquals(null, ex.getMessage());
		}
		catch (final IOException ex) {
			fail("unexpected IOException");
		}
	}
}
