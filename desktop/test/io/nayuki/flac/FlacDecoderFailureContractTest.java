package io.nayuki.flac;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;

import io.nayuki.flac.common.FrameInfo;
import io.nayuki.flac.decode.ByteArrayFlacInput;
import io.nayuki.flac.decode.DataFormatException;
import io.nayuki.flac.decode.FlacDecoder;
import io.nayuki.flac.decode.FrameDecoder;
import io.nayuki.flac.encode.BitOutputStream;

import org.junit.jupiter.api.Test;

// 验证低层输入边界、帧解码器失败等价类与元数据块分派。
public class FlacDecoderFailureContractTest {

	// 低层输入的长度、位置、位宽读取与符号扩展逐项可断言。
	@Test
	public void lowLevelInputAssertsPositionsAndValues() throws IOException {
		final byte[] data = { (byte) 0xFF, (byte) 0x80, 0x00, 0x01, 0x02 };
		final ByteArrayFlacInput in = new ByteArrayFlacInput(data);
		assertEquals(5, in.getLength());
		assertEquals(0, in.getPosition());
		assertEquals(0, in.getBitPosition());
		assertEquals(0, in.readUint(0));
		assertEquals(0xFF, in.readUint(8));
		assertEquals(0, in.getBitPosition());
		assertEquals(0x80000102L, in.readUint(32) & 0xFFFFFFFFL);
		assertEquals(5, in.getPosition());
		in.seekTo(0);
		assertEquals(0, in.getPosition());
		assertEquals(-1, in.readSignedInt(8));
		in.seekTo(0);
		assertEquals(0xFF, in.readByte());
		assertEquals(1, in.getPosition());
		in.close();
	}

	// 读取越过流末尾给出 EOF 失败原因，关闭后不再提供数据。
	@Test
	public void lowLevelInputRejectsTruncatedReads() throws IOException {
		final ByteArrayFlacInput in = new ByteArrayFlacInput(new byte[] { 1, 2 });
		assertEquals(1, in.readByte());
		assertEquals(2, in.readByte());
		assertEquals(-1, in.readByte());
		in.seekTo(0);
		try {
			in.readFully(new byte[3]);
			fail("expected EOFException");
		}
		catch (final EOFException ex) {
			assertEquals(null, ex.getMessage());
		}
		in.close();
		final ByteArrayFlacInput closed = new ByteArrayFlacInput(new byte[0]);
		closed.close();
		try {
			closed.readUint(8);
			fail("expected EOFException");
		}
		catch (final EOFException ex) {
			assertEquals(null, ex.getMessage());
		}
	}

	// 非字节对齐时读取字节、批量读取与 CRC 操作给出专属失败原因。
	@Test
	public void lowLevelInputRejectsUnalignedOperations() throws IOException {
		final ByteArrayFlacInput in = new ByteArrayFlacInput(new byte[] { (byte) 0xA5, 0x00 });
		assertEquals(1, in.readUint(1));
		try {
			in.readByte();
			fail("expected IllegalStateException");
		}
		catch (final IllegalStateException ex) {
			assertEquals("Not at a byte boundary", ex.getMessage());
		}
		try {
			in.readFully(new byte[1]);
			fail("expected IllegalStateException");
		}
		catch (final IllegalStateException ex) {
			assertEquals("Not at a byte boundary", ex.getMessage());
		}
		try {
			in.resetCrcs();
			fail("expected IllegalStateException");
		}
		catch (final IllegalStateException ex) {
			assertEquals("Not at a byte boundary", ex.getMessage());
		}
		try {
			in.getCrc8();
			fail("expected IllegalStateException");
		}
		catch (final IllegalStateException ex) {
			assertEquals("Not at a byte boundary", ex.getMessage());
		}
	}

	// 合法帧头加常量子帧与 CRC-16 解码成功，采样值与帧大小可断言。
	@Test
	public void frameDecoderReadsConstantSubframe() throws IOException {
		final int[][] out = new int[1][64];
		final FrameDecoder decoder = new FrameDecoder(new ByteArrayFlacInput(frame(16, 0, false, 0, false, false)), 16);
		final FrameInfo info = decoder.readFrame(out, 0);
		assertNotNull(info);
		assertEquals(16, info.blockSize);
		assertEquals(16, info.sampleDepth);
		assertTrue(info.frameSize >= 10);
		for (int i = 0; i < 16; i++) {
			assertEquals(-5, out[0][i]);
		}
	}

	// 非法 padding 位、保留子帧类型、额外非零位与 CRC-16 不符给出专属英文失败原因。
	@Test
	public void frameDecoderRejectsMalformedSubframes() throws IOException {
		expectFrameFailure("Invalid padding bit", frame(16, 0, true, 0, false, false));
		expectFrameFailure("Reserved subframe type", frame(16, 0, false, 2, false, false));
		expectFrameFailure("CRC-16 mismatch", frame(16, 0, false, 0, true, false));
		expectFrameFailure("CRC-16 mismatch", frame(16, 0, false, 0, false, true));
	}

	// 立体声 side 子帧产生非字节对齐的尾部，非零填充位给出专属失败原因。
	@Test
	public void frameDecoderRejectsNonZeroPaddingBits() throws IOException {
		final FrameInfo info = new FrameInfo();
		info.sampleOffset = 0L;
		info.blockSize = 16;
		info.sampleRate = 44100;
		info.sampleDepth = 16;
		info.channelAssignment = 8;
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		info.writeHeader(out);
		out.writeInt(1, 0);
		out.writeInt(6, 0);
		out.writeInt(1, 0);
		out.writeInt(16, -5);
		out.writeInt(1, 0);
		out.writeInt(6, 0);
		out.writeInt(1, 0);
		out.writeInt(17, -5);
		out.writeInt(7, 0x7F);
		out.writeInt(16, 0);
		out.flush();
		try {
			new FrameDecoder(new ByteArrayFlacInput(bytes.toByteArray()), 16).readFrame(new int[2][64], 0);
			fail("expected DataFormatException");
		}
		catch (final DataFormatException ex) {
			assertEquals("Invalid padding bits", ex.getMessage());
		}
	}

	// 帧头位深与解码器期望不符、输出数组与偏移越界给出专属失败原因。
	@Test
	public void frameDecoderRejectsBadArguments() throws IOException {
		try {
			new FrameDecoder(new ByteArrayFlacInput(frame(8, 0, false, 0, false, false)), 16)
					.readFrame(new int[1][64], 0);
			fail("expected DataFormatException");
		}
		catch (final DataFormatException ex) {
			assertEquals("Sample depth mismatch", ex.getMessage());
		}
		final FrameDecoder stereo = new FrameDecoder(new ByteArrayFlacInput(frame(16, 8, false, 0, false, false)), 16);
		try {
			stereo.readFrame(new int[1][64], 0);
			fail("expected IllegalArgumentException");
		}
		catch (final IllegalArgumentException ex) {
			assertEquals("Output array too small for number of channels", ex.getMessage());
		}
		final FrameDecoder bounds = new FrameDecoder(new ByteArrayFlacInput(frame(16, 0, false, 0, false, false)), 16);
		try {
			bounds.readFrame(new int[1][16], -1);
			fail("expected IndexOutOfBoundsException");
		}
		catch (final IndexOutOfBoundsException ex) {
			assertEquals(null, ex.getMessage());
		}
	}

	// 未知类型元数据块按原样返回且不更新 seek table，音频段为空时返回 0。
	@Test
	public void decoderDispatchesUnknownMetadataBlock() throws IOException {
		final FlacDecoder decoder = new FlacDecoder(FlacTestSupport.flac(
				FlacTestSupport.block(false, 0, FlacTestSupport.streamInfoPayload()),
				FlacTestSupport.block(false, 1, new byte[] { 7, 8 }), FlacTestSupport.block(true, 2, new byte[0])));
		assertNotNull(decoder.readAndHandleMetadataBlock());
		final Object[] second = decoder.readAndHandleMetadataBlock();
		assertEquals(1, ((Integer) second[0]).intValue());
		assertArrayEquals(new byte[] { 7, 8 }, (byte[]) second[1]);
		final Object[] third = decoder.readAndHandleMetadataBlock();
		assertEquals(2, ((Integer) third[0]).intValue());
		assertNull(decoder.seekTable);
		assertNull(decoder.readAndHandleMetadataBlock());
		assertEquals(0, decoder.readAudioBlock(new int[1][64], 0));
	}

	// 按给定字段拼装一帧：帧头、常量子帧、可选非零填充、对齐与 CRC-16。
	private static byte[] frame(final int depth, final int assignment, final boolean badPaddingBit,
			final int subframeType, final boolean nonZeroPadding, final boolean badCrc) throws IOException {
		final FrameInfo info = new FrameInfo();
		info.sampleOffset = 0L;
		info.blockSize = 16;
		info.sampleRate = 44100;
		info.sampleDepth = depth;
		info.channelAssignment = assignment;
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		info.writeHeader(out);
		out.writeInt(1, badPaddingBit ? 1 : 0);
		out.writeInt(6, subframeType);
		out.writeInt(1, 0);
		out.writeInt(depth, -5);
		if (nonZeroPadding) {
			out.writeInt(1, 1);
		}
		out.alignToByte();
		out.writeInt(16, out.getCrc16());
		out.flush();
		final byte[] result = bytes.toByteArray();
		if (badCrc) {
			result[result.length - 1] ^= 1;
		}
		return result;
	}

	// 断言给定帧字节触发帧解码器的指定英文失败原因。
	private static void expectFrameFailure(final String reason, final byte[] frame) throws IOException {
		try {
			new FrameDecoder(new ByteArrayFlacInput(frame), 16).readFrame(new int[1][64], 0);
			fail("expected DataFormatException");
		}
		catch (final DataFormatException ex) {
			assertEquals(reason, ex.getMessage());
		}
	}
}
