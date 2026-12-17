package io.nayuki.flac.encode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.junit.jupiter.api.Test;

// 验证搜索选项、大小估计与各类子帧编码器的确定性断言与非法参数等价类。
public class SubframeEncoderContractTest {

	// 固定搜索选项常量的各字段与构造参数逐项一致。
	@Test
	public void searchOptionsConstantsHaveFixedFields() {
		final SearchOptions opt = SearchOptions.SUBSET_ONLY_FIXED;
		assertEquals(0, opt.minFixedOrder);
		assertEquals(4, opt.maxFixedOrder);
		assertEquals(-1, opt.minLpcOrder);
		assertEquals(-1, opt.maxLpcOrder);
		assertEquals(0, opt.lpcRoundVariables);
		assertEquals(8, opt.maxRiceOrder);
		assertEquals(2, SearchOptions.SUBSET_MEDIUM.minLpcOrder);
		assertEquals(8, SearchOptions.SUBSET_MEDIUM.maxLpcOrder);
		assertEquals(15, SearchOptions.LAX_MEDIUM.maxRiceOrder);
	}

	// 合法的自定义搜索选项字段往返一致。
	@Test
	public void customSearchOptionsRoundTrip() {
		final SearchOptions opt = new SearchOptions(1, 3, 2, 5, 1, 4);
		assertEquals(1, opt.minFixedOrder);
		assertEquals(3, opt.maxFixedOrder);
		assertEquals(2, opt.minLpcOrder);
		assertEquals(5, opt.maxLpcOrder);
		assertEquals(1, opt.lpcRoundVariables);
		assertEquals(4, opt.maxRiceOrder);
	}

	// 超出各范围约束的搜索选项给出可断言的失败原因。
	@Test
	public void invalidSearchOptionsFail() {
		expectOptionFailure(0, 5, -1, -1, 0, 8);
		expectOptionFailure(2, 1, -1, -1, 0, 8);
		expectOptionFailure(-1, -1, 0, 2, 0, 8);
		expectOptionFailure(-1, -1, 2, 33, 0, 8);
		expectOptionFailure(-1, -1, -1, -1, 31, 8);
		expectOptionFailure(-1, -1, -1, -1, 0, 16);
	}

	// SizeEstimate 在相等与更小/更大时按契约返回自身或对方。
	@Test
	public void sizeEstimateMinimumSelectsSmaller() {
		final SubframeEncoder first = new VerbatimEncoder(new long[4], 0, 16);
		final SubframeEncoder second = new VerbatimEncoder(new long[4], 0, 16);
		final SizeEstimate<SubframeEncoder> small = new SizeEstimate<>(5, first);
		final SizeEstimate<SubframeEncoder> large = new SizeEstimate<>(9, second);
		assertSame(small, small.minimum(large));
		assertSame(small, large.minimum(small));
		assertSame(small, small.minimum(new SizeEstimate<>(5, second)));
		assertEquals(5, small.sizeEstimate);
		assertSame(first, small.encoder);
	}

	// 负大小、空 encoder 与空比较对象给出可断言的失败原因。
	@Test
	public void sizeEstimateRejectsInvalidState() {
		final SubframeEncoder enc = new VerbatimEncoder(new long[4], 0, 16);
		try {
			new SizeEstimate<SubframeEncoder>(-1, enc);
			fail("expected IllegalArgumentException");
		}
		catch (final IllegalArgumentException ex) {
			assertEquals(null, ex.getMessage());
		}
		try {
			new SizeEstimate<SubframeEncoder>(1, null);
			fail("expected NullPointerException");
		}
		catch (final NullPointerException ex) {
			assertEquals(null, ex.getMessage());
		}
		try {
			new SizeEstimate<SubframeEncoder>(1, enc).minimum(null);
			fail("expected NullPointerException");
		}
		catch (final NullPointerException ex) {
			assertEquals(null, ex.getMessage());
		}
	}

	// 常量子帧只在数据恒定时返回估计，估计值与写出字节数可断言。
	@Test
	public void constantEncoderAssertsFixedSize() throws IOException {
		final long[] constant = { -7, -7, -7, -7, -7, -7, -7, -7 };
		final SizeEstimate<SubframeEncoder> estimate = ConstantEncoder.computeBest(constant, 0, 16);
		assertNotNull(estimate);
		assertEquals(1 + 6 + 1 + 0 + 16, estimate.sizeEstimate);
		assertNull(ConstantEncoder.computeBest(new long[] { 1, 2, 3, 4 }, 0, 16));
		assertNull(ConstantEncoder.computeBest(new long[0], 0, 16));
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		estimate.encoder.encode(constant, out);
		out.flush();
		assertEquals(3, bytes.toByteArray().length);
		try {
			estimate.encoder.encode(new long[] { 1, 2, 1, 2, 1, 2, 1, 2 }, out);
			fail("expected IllegalArgumentException");
		}
		catch (final IllegalArgumentException ex) {
			assertEquals("Data is not constant-valued", ex.getMessage());
		}
	}

	// shift 与数据不符的常量子帧给出专属失败原因。
	@Test
	public void constantEncoderRejectsInvalidShift() throws IOException {
		final long[] constant = { 7, 7, 7, 7 };
		final SizeEstimate<SubframeEncoder> estimate = ConstantEncoder.computeBest(constant, 1, 16);
		assertNotNull(estimate);
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		try {
			estimate.encoder.encode(constant, out);
			fail("expected IllegalArgumentException");
		}
		catch (final IllegalArgumentException ex) {
			assertEquals("Invalid shift value for data", ex.getMessage());
		}
	}

	// 逐字子帧的估计按样本数与深度线性增长，写出字节数一致。
	@Test
	public void verbatimEncoderAssertsLinearSize() throws IOException {
		final long[] samples = { 1, -1, 2, -2, 3, -3, 4, -4 };
		final SizeEstimate<SubframeEncoder> estimate = VerbatimEncoder.computeBest(samples, 0, 16);
		assertEquals(8 + samples.length * 16, estimate.sizeEstimate);
		assertEquals(9 + samples.length * 16, VerbatimEncoder.computeBest(samples, 1, 16).sizeEstimate);
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		estimate.encoder.encode(samples, out);
		out.flush();
		assertEquals(17, bytes.toByteArray().length);
	}

	// 固定预测子帧的各阶估计与 Rice 分区阶数、写出字节数可断言。
	@Test
	public void fixedPredictionEncoderAssertsOrders() throws IOException {
		final long[] samples = rampResiduals();
		final long[] sizes = new long[5];
		for (int order = 0; order <= 4; order++) {
			final SizeEstimate<SubframeEncoder> estimate = FixedPredictionEncoder.computeBest(samples, 0, 16, order, 2);
			assertTrue(estimate.sizeEstimate > 0);
			assertTrue(((FixedPredictionEncoder) estimate.encoder).riceOrder >= 0);
			assertTrue(((FixedPredictionEncoder) estimate.encoder).riceOrder <= 2);
			sizes[order] = estimate.sizeEstimate;
			final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
			final BitOutputStream out = new BitOutputStream(bytes);
			estimate.encoder.encode(samples, out);
			out.flush();
			assertTrue(bytes.toByteArray().length > 0);
		}
		assertTrue(sizes[0] > 0 && sizes[4] > 0);
	}

	// 子帧最佳编码器对常量数据选常量模式，对起伏数据返回有限估计。
	@Test
	public void subframeComputeBestDispatches() {
		final SizeEstimate<SubframeEncoder> constant = SubframeEncoder.computeBest(new long[] { 5, 5, 5, 5, 5, 5, 5, 5 },
				16, SearchOptions.SUBSET_ONLY_FIXED);
		assertTrue(constant.encoder instanceof ConstantEncoder);
		final SizeEstimate<SubframeEncoder> ramp = SubframeEncoder.computeBest(rampResiduals(), 16,
				SearchOptions.SUBSET_ONLY_FIXED);
		assertNotNull(ramp);
		assertTrue(ramp.sizeEstimate > 0 && ramp.sizeEstimate < Integer.MAX_VALUE);
		expectComputeBestFailure(0);
		expectComputeBestFailure(34);
	}

	// 超出采样深度的样本给出可断言的失败原因。
	@Test
	public void subframeComputeBestRejectsOutOfRangeSamples() {
		final long[] samples = { 32768, 0, 0, 0, 0, 0, 0, 0 };
		try {
			SubframeEncoder.computeBest(samples, 16, SearchOptions.SUBSET_ONLY_FIXED);
			fail("expected IllegalArgumentException");
		}
		catch (final IllegalArgumentException ex) {
			assertEquals(null, ex.getMessage());
		}
	}

	// 帧编码器的估计值、帧头字段与实际写出字节数一致。
	@Test
	public void frameEncoderAssertsEstimateAndMetadata() throws IOException {
		final long[][] mono = { rampResiduals() };
		final SizeEstimate<FrameEncoder> monoEstimate = FrameEncoder.computeBest(0, mono, 16, 44100,
				SearchOptions.SUBSET_ONLY_FIXED);
		assertEquals(16, monoEstimate.encoder.metadata.blockSize);
		assertEquals(44100, monoEstimate.encoder.metadata.sampleRate);
		assertEquals(16, monoEstimate.encoder.metadata.sampleDepth);
		assertEquals(0, monoEstimate.encoder.metadata.channelAssignment);
		assertEquals(0L, monoEstimate.encoder.metadata.sampleOffset);
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		monoEstimate.encoder.encode(mono, out);
		out.flush();
		assertTrue(out.getByteCount() >= monoEstimate.sizeEstimate);
		assertTrue(out.getByteCount() <= monoEstimate.sizeEstimate + 2);
		final long[][] stereo = { rampResiduals(), new long[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14,
				15 } };
		final SizeEstimate<FrameEncoder> stereoEstimate = FrameEncoder.computeBest(32, stereo, 16, 44100,
				SearchOptions.SUBSET_ONLY_FIXED);
		assertEquals(32L, stereoEstimate.encoder.metadata.sampleOffset);
		final int assignment = stereoEstimate.encoder.metadata.channelAssignment;
		assertTrue(assignment == 1 || assignment == 8 || assignment == 9 || assignment == 10);
		assertTrue(stereoEstimate.sizeEstimate > 0);
	}

	// 构造确定性的起伏残差数组。
	private static long[] rampResiduals() {
		return new long[] { 0, 8, -8, 16, -16, 32, -32, 64, -64, 128, -128, 256, -256, 512, -512, 1024 };
	}

	// 断言给定搜索选项构造触发 IllegalArgumentException。
	private static void expectOptionFailure(final int minFixed, final int maxFixed, final int minLpc,
			final int maxLpc, final int roundVars, final int maxRice) {
		try {
			new SearchOptions(minFixed, maxFixed, minLpc, maxLpc, roundVars, maxRice);
			fail("expected IllegalArgumentException");
		}
		catch (final IllegalArgumentException ex) {
			assertEquals(null, ex.getMessage());
		}
	}

	// 断言非法采样深度触发 IllegalArgumentException。
	private static void expectComputeBestFailure(final int depth) {
		try {
			SubframeEncoder.computeBest(rampResiduals(), depth, SearchOptions.SUBSET_ONLY_FIXED);
			fail("expected IllegalArgumentException");
		}
		catch (final IllegalArgumentException ex) {
			assertEquals(null, ex.getMessage());
		}
	}
}
