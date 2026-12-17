package io.nayuki.flac.encode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import io.nayuki.flac.decode.ByteArrayFlacInput;

import org.junit.jupiter.api.Test;

/** 职责：用固定残差与内存位流验证 Rice 分区搜索、往返解码与低层输入剩余边界。 */
public class FlacLowLevelAndRiceRemainingContractTest {

	private static long[] residuals() {
		return new long[] { 0L, 1L, -1L, 2L, -2L, 7L, -7L, 15L, -15L, 31L, -31L, 63L, -63L, 0L, 4L, -4L };
	}

	private static byte[] riceStream(final long[] data, final int warmup, final int maxPartOrder) throws IOException {
		final long best = RiceEncoder.computeBestSizeAndOrder(data, warmup, maxPartOrder);
		final int order = (int) best & 0xF;
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		RiceEncoder.encode(data, warmup, order, out);
		out.flush();
		final byte[] result = bytes.toByteArray();
		final byte[] padded = new byte[result.length + 8];
		System.arraycopy(result, 0, padded, 0, result.length);
		return padded;
	}

	@Test
	public void riceBestSizeAndOrderFollowsFixedResidualArrays() {
		final long[] data = residuals();
		final long compact = RiceEncoder.computeBestSizeAndOrder(data, 0, 0);
		final long partitioned = RiceEncoder.computeBestSizeAndOrder(data, 0, 2);
		assertTrue((compact >>> 4) > 0);
		assertTrue((partitioned >>> 4) > 0);
		assertEquals(0, (int) compact & 0xF);
		assertTrue(((int) partitioned & 0xF) >= 0);
		assertTrue(((int) partitioned & 0xF) <= 2);
		final long warmupBest = RiceEncoder.computeBestSizeAndOrder(data, 4, 2);
		assertTrue((warmupBest >>> 4) > 0);
		try {
			RiceEncoder.computeBestSizeAndOrder(data, -1, 2);
			fail("Expected IllegalArgumentException for negative warmup");
		}
		catch (final IllegalArgumentException expected) {
			assertTrue(expected.getMessage() == null);
		}
		try {
			RiceEncoder.computeBestSizeAndOrder(data, 0, 16);
			fail("Expected IllegalArgumentException for excessive partition order");
		}
		catch (final IllegalArgumentException expected) {
			assertTrue(expected.getMessage() == null);
		}
	}

	@Test
	public void lowLevelInputAssertsWidthsSignsCrcsAndAlignment() throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		out.writeInt(3, 5);
		out.writeInt(8, 0xAB);
		out.writeInt(16, 0xCDEF);
		out.writeInt(1, 1);
		out.writeInt(8, 0);
		out.writeInt(8, 0);
		out.flush();
		final ByteArrayFlacInput in = new ByteArrayFlacInput(bytes.toByteArray());
		assertEquals(0, in.getBitPosition());
		assertEquals(5, in.readUint(3));
		assertEquals(3, in.getBitPosition());
		assertEquals(0xAB, in.readUint(8));
		assertEquals(0xCDEF, in.readUint(16));
		assertEquals(1, in.readUint(1));
		assertEquals(4, in.getBitPosition());
		in.seekTo(0);
		assertEquals(0, in.getCrc8());
		assertEquals(0, in.getCrc16());
		assertEquals(-3, in.readSignedInt(3));
		in.close();
	}

	@Test
	public void riceReaderRejectsInvalidParametersAndStartBounds() throws IOException {
		final ByteArrayFlacInput in = new ByteArrayFlacInput(riceStream(residuals(), 0, 2));
		assertEquals(0, in.readUint(2));
		final int order = in.readUint(4);
		final int param = in.readUint(4);
		final long[] decoded = new long[16];
		try {
			in.readRiceSignedInts(32, decoded, 0, 16);
			fail("Expected IllegalArgumentException for excessive rice parameter");
		}
		catch (final IllegalArgumentException expected) {
			assertTrue(expected.getMessage() == null);
		}
		in.readRiceSignedInts(param, decoded, 0, 16 >>> order);
		in.close();
	}
}
