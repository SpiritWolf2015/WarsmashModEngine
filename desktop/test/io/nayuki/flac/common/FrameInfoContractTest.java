package io.nayuki.flac.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import io.nayuki.flac.FlacTestSupport;
import io.nayuki.flac.decode.ByteArrayFlacInput;
import io.nayuki.flac.decode.DataFormatException;
import io.nayuki.flac.encode.BitOutputStream;

import org.junit.jupiter.api.Test;

// 验证帧头的默认值、写出/读回往返、变长字段分派与非法帧头失败原因。
public class FrameInfoContractTest {

	// 空白构造把所有字段设为未知值 -1。
	@Test
	public void defaultFieldsAreUnknown() {
		final FrameInfo info = new FrameInfo();
		assertEquals(-1, info.frameIndex);
		assertEquals(-1L, info.sampleOffset);
		assertEquals(-1, info.numChannels);
		assertEquals(-1, info.channelAssignment);
		assertEquals(-1, info.blockSize);
		assertEquals(-1, info.sampleRate);
		assertEquals(-1, info.sampleDepth);
		assertEquals(-1, info.frameSize);
	}

	// 固定块大小 192、44100 Hz、16 位单声道的帧头写出再读回逐项一致。
	@Test
	public void fixedCodeHeaderRoundTrips() throws IOException {
		final FrameInfo info = headerInfo(0, 192, 44100, 16, 0L);
		final FrameInfo read = roundTrip(info);
		assertEquals(0L, read.sampleOffset);
		assertEquals(-1, read.frameIndex);
		assertEquals(192, read.blockSize);
		assertEquals(44100, read.sampleRate);
		assertEquals(16, read.sampleDepth);
		assertEquals(1, read.numChannels);
		assertEquals(0, read.channelAssignment);
		assertEquals(-1, read.frameSize);
	}

	// 块大小与采样率的变长 8/16 位编码分支都往返一致。
	@Test
	public void variableSizeHeadersRoundTrip() throws IOException {
		final FrameInfo info6 = roundTrip(headerInfo(0, 100, 100, 8, 0L));
		assertEquals(100, info6.blockSize);
		assertEquals(100, info6.sampleRate);
		assertEquals(8, info6.sampleDepth);
		final FrameInfo info7 = roundTrip(headerInfo(0, 5000, 5000, 24, 0L));
		assertEquals(5000, info7.blockSize);
		assertEquals(5000, info7.sampleRate);
		assertEquals(24, info7.sampleDepth);
		final FrameInfo info14 = roundTrip(headerInfo(0, 4096, 10000, 12, 0L));
		assertEquals(4096, info14.blockSize);
		assertEquals(10000, info14.sampleRate);
		assertEquals(12, info14.sampleDepth);
		assertEquals(1, info14.numChannels);
	}

	// 未知采样率/位深、65536 块大小与立体声 side 分配均往返一致。
	@Test
	public void boundaryHeadersRoundTrip() throws IOException {
		final FrameInfo unknown = roundTrip(headerInfo(8, 65536, -1, -1, 0L));
		assertEquals(65536, unknown.blockSize);
		assertEquals(-1, unknown.sampleRate);
		assertEquals(-1, unknown.sampleDepth);
		assertEquals(2, unknown.numChannels);
		assertEquals(8, unknown.channelAssignment);
		final FrameInfo midSide = roundTrip(headerInfo(10, 576, 96000, 20, 17L));
		assertEquals(17L, midSide.sampleOffset);
		assertEquals(576, midSide.blockSize);
		assertEquals(96000, midSide.sampleRate);
		assertEquals(20, midSide.sampleDepth);
		assertEquals(10, midSide.channelAssignment);
	}

	// UTF-8 变长采样偏移的多字节分支往返一致，且读后仍字节对齐。
	@Test
	public void utf8SampleOffsetsRoundTrip() throws IOException {
		final long[] offsets = { 0L, 127L, 128L, 4095L, 4096L, 100000L, 1L << 30 };
		for (int i = 0; i < offsets.length; i++) {
			final FrameInfo info = headerInfo(0, 192, 44100, 16, offsets[i]);
			final byte[] bytes = FlacTestSupport.frameHeaderBytes(info);
			final ByteArrayFlacInput in = new ByteArrayFlacInput(bytes);
			final FrameInfo read = FrameInfo.readFrame(in);
			assertNotNull(read);
			assertEquals(offsets[i], read.sampleOffset);
			assertEquals(-1, read.frameIndex);
			assertEquals(0, in.getBitPosition());
			assertEquals(bytes.length, in.getPosition());
			in.close();
		}
	}

	// 空输入时 readFrame 返回 null，而不是伪造一帧。
	@Test
	public void emptyInputReturnsNull() throws IOException {
		final ByteArrayFlacInput in = new ByteArrayFlacInput(new byte[0]);
		assertNull(FrameInfo.readFrame(in));
		in.close();
	}

	// 帧头状态不合法时写出给出可断言的失败原因。
	@Test
	public void writeHeaderRejectsInvalidPositionState() throws IOException {
		final FrameInfo bothUnknown = headerInfo(0, 192, 44100, 16, 0L);
		bothUnknown.sampleOffset = -1;
		try {
			FlacTestSupport.frameHeaderBytes(bothUnknown);
			fail("expected IllegalStateException");
		}
		catch (final IllegalStateException ex) {
			assertEquals(null, ex.getMessage());
		}
		final FrameInfo bothKnown = headerInfo(0, 192, 44100, 16, 0L);
		bothKnown.frameIndex = 0;
		try {
			FlacTestSupport.frameHeaderBytes(bothKnown);
			fail("expected IllegalStateException");
		}
		catch (final IllegalStateException ex) {
			assertEquals(null, ex.getMessage());
		}
	}

	// 非法同步码、保留位、声道分配与位深码给出专属英文失败原因。
	@Test
	public void invalidHeaderFieldsFailWithReasons() throws IOException {
		expectDataFormat("Sync code expected", rawHeader(0, 0, 1, 1, 9, 0, 4, 0, 0, 0, true));
		expectDataFormat("Reserved bit", rawHeader(0x3FFE, 1, 1, 1, 9, 0, 4, 0, 0, 0, true));
		expectDataFormat("Reserved channel assignment", rawHeader(0x3FFE, 0, 1, 1, 9, 11, 4, 0, 0, 0, true));
		expectDataFormat("Reserved bit depth", rawHeader(0x3FFE, 0, 1, 1, 9, 0, 3, 0, 0, 0, true));
		expectDataFormat("Reserved block size", rawHeader(0x3FFE, 0, 1, 0, 9, 0, 4, 0, 0, 0, true));
		expectDataFormat("Invalid sample rate", rawHeader(0x3FFE, 0, 1, 1, 15, 0, 4, 0, 0, 0, true));
		expectDataFormat("CRC-8 mismatch", rawHeader(0x3FFE, 0, 1, 1, 9, 0, 4, 0, 0, 0, false));
	}

	// 非法 UTF-8 编码数与不合规续接字节给出专属失败原因。
	@Test
	public void invalidUtf8NumbersFailWithReasons() throws IOException {
		expectDataFormat("Invalid UTF-8 coded number", singleBytePosition(0x80));
		expectDataFormat("Invalid UTF-8 coded number", singleBytePosition(0xFF));
		expectDataFormat("Invalid UTF-8 coded number", twoBytePosition(0xC0, 0x00));
	}

	// 帧索引策略下超出 uint31 的编码数给出专属失败原因。
	@Test
	public void oversizedFrameIndexFails() throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		out.writeInt(14, 0x3FFE);
		out.writeInt(1, 0);
		out.writeInt(1, 0);
		out.writeInt(4, 1);
		out.writeInt(4, 9);
		out.writeInt(4, 0);
		out.writeInt(3, 4);
		out.writeInt(1, 0);
		out.writeInt(8, 0xFE);
		out.writeInt(8, 0x82);
		out.writeInt(8, 0x80);
		out.writeInt(8, 0x80);
		out.writeInt(8, 0x80);
		out.writeInt(8, 0x80);
		out.writeInt(8, 0x80);
		out.writeInt(8, out.getCrc8());
		out.flush();
		expectDataFormat("Frame index too large", bytes.toByteArray());
	}

	// 构造一份可写出的帧头，位置字段使用 sampleOffset。
	private static FrameInfo headerInfo(final int channelAssignment, final int blockSize, final int sampleRate,
			final int sampleDepth, final long sampleOffset) {
		final FrameInfo info = new FrameInfo();
		info.channelAssignment = channelAssignment;
		info.blockSize = blockSize;
		info.sampleRate = sampleRate;
		info.sampleDepth = sampleDepth;
		info.sampleOffset = sampleOffset;
		return info;
	}

	// 写出帧头再由内存低层输入读回。
	private static FrameInfo roundTrip(final FrameInfo info) throws IOException {
		return FrameInfo.readFrame(new ByteArrayFlacInput(FlacTestSupport.frameHeaderBytes(info)));
	}

	// 按给定字段位级拼装帧头字节数组，可指定块大小/采样率的附加字节取值。
	private static byte[] rawHeader(final int sync, final int reserved1, final int strategy, final int blockSizeCode,
			final int sampleRateCode, final int chanAsgn, final int depthCode, final int reserved2, final int position,
			final int extra, final boolean correctCrc) throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		out.writeInt(14, sync);
		out.writeInt(1, reserved1);
		out.writeInt(1, strategy);
		out.writeInt(4, blockSizeCode);
		out.writeInt(4, sampleRateCode);
		out.writeInt(4, chanAsgn);
		out.writeInt(3, depthCode);
		out.writeInt(1, reserved2);
		out.writeInt(8, position);
		if (blockSizeCode == 6) {
			out.writeInt(8, extra);
		} else if (blockSizeCode == 7) {
			out.writeInt(16, extra);
		}
		if (sampleRateCode == 12) {
			out.writeInt(8, extra);
		} else if (sampleRateCode == 13 || sampleRateCode == 14) {
			out.writeInt(16, extra);
		}
		final int crc = out.getCrc8();
		out.writeInt(8, correctCrc ? crc : (crc + 1) & 0xFF);
		out.flush();
		return bytes.toByteArray();
	}

	// 用单字节位置字段构造帧头，用于非法 UTF-8 前导字节等价类。
	private static byte[] singleBytePosition(final int position) throws IOException {
		return rawHeader(0x3FFE, 0, 1, 1, 9, 0, 4, 0, position, 0, true);
	}

	// 用首字节加一个续接字节构造帧头，用于非法续接字节等价类。
	private static byte[] twoBytePosition(final int first, final int second) throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		out.writeInt(14, 0x3FFE);
		out.writeInt(1, 0);
		out.writeInt(1, 1);
		out.writeInt(4, 1);
		out.writeInt(4, 9);
		out.writeInt(4, 0);
		out.writeInt(3, 4);
		out.writeInt(1, 0);
		out.writeInt(8, first);
		out.writeInt(8, second);
		out.writeInt(8, out.getCrc8());
		out.flush();
		return bytes.toByteArray();
	}

	// 断言给定帧头字节触发指定英文失败原因。
	private static void expectDataFormat(final String reason, final byte[] bytes) throws IOException {
		try {
			FrameInfo.readFrame(new ByteArrayFlacInput(bytes));
			fail("expected DataFormatException");
		}
		catch (final DataFormatException ex) {
			assertEquals(reason, ex.getMessage());
		}
	}
}
