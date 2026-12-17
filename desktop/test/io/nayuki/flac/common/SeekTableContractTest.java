package io.nayuki.flac.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

import io.nayuki.flac.FlacTestSupport;
import io.nayuki.flac.decode.FlacDecoder;
import io.nayuki.flac.encode.BitOutputStream;

import org.junit.jupiter.api.Test;

// 验证 seek table 的默认值、18 字节载荷往返、顺序校验、写出与解码器分派。
public class SeekTableContractTest {

	// 空白构造得到可合法写出的空表。
	@Test
	public void defaultTableIsEmptyAndValid() {
		final SeekTable table = new SeekTable();
		assertEquals(0, table.points.size());
		table.checkValues();
	}

	// 单个与多个 seek point 解析后各字段逐项一致。
	@Test
	public void parsedPointsMatchPayload() throws IOException {
		final long[] sampleOffsets = { 0L, 4096L, -1L };
		final long[] fileOffsets = { 0L, 128L, 256L };
		final int[] frameSamples = { 16, 4096, 0 };
		final SeekTable table = new SeekTable(FlacTestSupport.seekTablePayload(sampleOffsets, fileOffsets,
				frameSamples));
		assertEquals(3, table.points.size());
		for (int i = 0; i < 3; i++) {
			final SeekPoint point = table.points.get(i);
			assertEquals(sampleOffsets[i], point.sampleOffset);
			assertEquals(fileOffsets[i], point.fileOffset);
			assertEquals(frameSamples[i], point.frameSamples);
		}
		table.checkValues();
		assertEquals(0, new SeekTable(new byte[0]).points.size());
	}

	// 非 18 字节倍数的载荷给出专属英文失败原因。
	@Test
	public void partialPointFails() {
		try {
			new SeekTable(new byte[17]);
			fail("expected IllegalArgumentException");
		}
		catch (final IllegalArgumentException ex) {
			assertEquals("Data contains a partial seek point", ex.getMessage());
		}
	}

	// frameSamples 超出 uint16 与顺序违规给出专属英文失败原因。
	@Test
	public void checkValuesRejectsInvalidPoints() {
		SeekPoint point = point(0L, 0L, 0x10000);
		expectCheckFailure("Frame samples outside uint16 range", point);
		point = point(0L, 0L, -1);
		expectCheckFailure("Frame samples outside uint16 range", point);
		expectOrderFailure("Sample offsets out of order", point(10L, 0L, 16), point(10L, 1L, 16));
		expectOrderFailure("Sample offsets out of order", point(11L, 0L, 16), point(10L, 1L, 16));
		expectOrderFailure("File offsets out of order", point(10L, 5L, 16), point(11L, 4L, 16));
	}

	// 末尾的占位点不参与顺序校验，合法组合静默通过。
	@Test
	public void checkValuesAllowsTrailingPlaceholders() {
		final SeekTable table = new SeekTable();
		table.points.add(point(0L, 0L, 16));
		table.points.add(point(16L, 10L, 16));
		table.points.add(point(-1L, 0L, 0));
		table.points.add(point(-1L, 0L, 0));
		table.checkValues();
	}

	// 写出恰好 4 + 18*n 字节，头部与载荷解析回同等字段。
	@Test
	public void writeThenParseRoundTrip() throws IOException {
		final SeekTable table = new SeekTable();
		table.points.add(point(0L, 0L, 16));
		table.points.add(point(4096L, 123456789L, 4096));
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		table.write(true, out);
		out.flush();
		final byte[] written = bytes.toByteArray();
		assertEquals(40, written.length);
		assertEquals(0x83, written[0] & 0xFF);
		assertEquals(0, written[1]);
		assertEquals(0, written[2]);
		assertEquals(36, written[3]);
		final SeekTable parsed = new SeekTable(Arrays.copyOfRange(written, 4, written.length));
		assertEquals(2, parsed.points.size());
		assertEquals(4096L, parsed.points.get(1).sampleOffset);
		assertEquals(123456789L, parsed.points.get(1).fileOffset);
		assertEquals(4096, parsed.points.get(1).frameSamples);
	}

	// 写出前先做校验，非法点不会被静默写出。
	@Test
	public void writeRejectsInvalidPoints() throws IOException {
		final SeekTable table = new SeekTable();
		table.points.add(point(10L, 5L, 16));
		table.points.add(point(11L, 4L, 16));
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		try {
			table.write(true, out);
			fail("expected IllegalStateException");
		}
		catch (final IllegalStateException ex) {
			assertEquals("File offsets out of order", ex.getMessage());
		}
	}

	// 解码器读到 seek table 元数据块时更新内部表并返回块类型与载荷。
	@Test
	public void decoderDispatchesSeekTableBlock() throws IOException {
		final byte[] streamInfo = FlacTestSupport.streamInfoPayload();
		final byte[] payload = FlacTestSupport.seekTablePayload(new long[] { 0L }, new long[] { 42L },
				new int[] { 16 });
		final FlacDecoder decoder = new FlacDecoder(FlacTestSupport.flac(
				FlacTestSupport.block(false, 0, streamInfo), FlacTestSupport.block(true, 3, payload)));
		final Object[] first = decoder.readAndHandleMetadataBlock();
		assertNotNull(first);
		assertEquals(0, ((Integer) first[0]).intValue());
		assertEquals(34, ((byte[]) first[1]).length);
		final Object[] second = decoder.readAndHandleMetadataBlock();
		assertNotNull(second);
		assertEquals(3, ((Integer) second[0]).intValue());
		assertEquals(18, ((byte[]) second[1]).length);
		assertEquals(1, decoder.seekTable.points.size());
		assertEquals(42L, decoder.seekTable.points.get(0).fileOffset);
		assertNull(decoder.readAndHandleMetadataBlock());
	}

	// 构造一个给定字段的 seek point。
	private static SeekPoint point(final long sampleOffset, final long fileOffset, final int frameSamples) {
		final SeekPoint result = new SeekPoint();
		result.sampleOffset = sampleOffset;
		result.fileOffset = fileOffset;
		result.frameSamples = frameSamples;
		return result;
	}

	// 断言单个非法点触发 checkValues 的指定失败原因。
	private static void expectCheckFailure(final String reason, final SeekPoint point) {
		final SeekTable table = new SeekTable();
		table.points.add(point);
		try {
			table.checkValues();
			fail("expected IllegalStateException");
		}
		catch (final IllegalStateException ex) {
			assertEquals(reason, ex.getMessage());
		}
	}

	// 断言两点组合触发顺序校验的指定失败原因。
	private static void expectOrderFailure(final String reason, final SeekPoint first, final SeekPoint second) {
		final SeekTable table = new SeekTable();
		table.points.add(first);
		table.points.add(second);
		try {
			table.checkValues();
			fail("expected IllegalStateException");
		}
		catch (final IllegalStateException ex) {
			assertEquals(reason, ex.getMessage());
		}
	}
}
