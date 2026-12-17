package io.nayuki.flac;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import io.nayuki.flac.decode.DataFormatException;
import io.nayuki.flac.decode.FlacDecoder;
import io.nayuki.flac.encode.BitOutputStream;

import org.junit.jupiter.api.Test;

// 验证 FLAC 元数据与读取顺序的失败等价类均有可断言的英文原因。
public class FlacFailureContractTest {

	// magic 字符串错误时构造即失败。
	@Test
	public void invalidMagicFails() throws IOException {
		final byte[] bytes = flac(block(true, 0, streamInfoPayload()));
		bytes[0] = 0;
		try {
			new FlacDecoder(bytes);
			fail("expected DataFormatException");
		}
		catch (final DataFormatException ex) {
			assertEquals("Invalid magic string", ex.getMessage());
		}
	}

	// 首块不是流信息时给出专属失败原因。
	@Test
	public void firstBlockIsNotStreamInfoFails() throws IOException {
		final FlacDecoder decoder = new FlacDecoder(flac(block(true, 3, new byte[0])));
		try {
			decoder.readAndHandleMetadataBlock();
			fail("expected DataFormatException");
		}
		catch (final DataFormatException ex) {
			assertEquals("Expected stream info metadata block", ex.getMessage());
		}
	}

	// 流信息元数据块重复时给出专属失败原因。
	@Test
	public void duplicateStreamInfoFails() throws IOException {
		final byte[] payload = streamInfoPayload();
		final FlacDecoder decoder = new FlacDecoder(flac(block(false, 0, payload), block(true, 0, payload)));
		decoder.readAndHandleMetadataBlock();
		try {
			decoder.readAndHandleMetadataBlock();
			fail("expected DataFormatException");
		}
		catch (final DataFormatException ex) {
			assertEquals("Duplicate stream info metadata block", ex.getMessage());
		}
	}

	// seek table 元数据块重复时给出专属失败原因。
	@Test
	public void duplicateSeekTableFails() throws IOException {
		final FlacDecoder decoder = new FlacDecoder(flac(block(false, 0, streamInfoPayload()),
				block(false, 3, new byte[0]), block(true, 3, new byte[0])));
		decoder.readAndHandleMetadataBlock();
		decoder.readAndHandleMetadataBlock();
		try {
			decoder.readAndHandleMetadataBlock();
			fail("expected DataFormatException");
		}
		catch (final DataFormatException ex) {
			assertEquals("Duplicate seek table metadata block", ex.getMessage());
		}
	}

	// 元数据未读完就读取音频时给出状态失败原因。
	@Test
	public void audioBeforeMetadataFails() throws IOException {
		final FlacDecoder decoder = new FlacDecoder(flac(block(true, 0, streamInfoPayload())));
		try {
			decoder.readAudioBlock(new int[1][16], 0);
			fail("expected IllegalStateException");
		}
		catch (final IllegalStateException ex) {
			assertEquals("Metadata blocks not fully consumed yet", ex.getMessage());
		}
	}

	// 按给定元数据块顺序拼装内存 FLAC 字节数组。
	private static byte[] flac(final byte[]... blocks) throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		bytes.write(new byte[] { 0x66, 0x4C, 0x61, 0x43 });
		for (int i = 0; i < blocks.length; i++) {
			bytes.write(blocks[i]);
		}
		return bytes.toByteArray();
	}

	// 按 last 标志、类型与载荷写出一个完整元数据块。
	private static byte[] block(final boolean last, final int type, final byte[] payload) throws IOException {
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
	private static byte[] streamInfoPayload() throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final BitOutputStream out = new BitOutputStream(bytes);
		out.writeInt(16, 16);
		out.writeInt(16, 16);
		out.writeInt(24, 0);
		out.writeInt(24, 0);
		out.writeInt(20, 44100);
		out.writeInt(3, 0);
		out.writeInt(5, 15);
		out.writeInt(18, 0);
		out.writeInt(18, 16);
		for (int i = 0; i < 16; i++) {
			out.writeInt(8, 0);
		}
		out.flush();
		return bytes.toByteArray();
	}
}
