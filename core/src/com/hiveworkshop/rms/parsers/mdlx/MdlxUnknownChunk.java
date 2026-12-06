package com.hiveworkshop.rms.parsers.mdlx;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import com.etheller.warsmash.util.War3ID;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

public class MdlxUnknownChunk implements MdlxChunk {
	private static final Logger LOGGER = LogManager.getLogger(MdlxUnknownChunk.class);

	public final short[] chunk;
	public final War3ID tag;

	public MdlxUnknownChunk(final BinaryReader reader, final long size, final War3ID tag) {
		LOGGER.error("Loading unknown chunk: " + tag);
		this.chunk = reader.readUInt8Array((int) size);
		this.tag = tag;
	}

	public void writeMdx(final BinaryWriter writer, final int version) {
		writer.writeTag(this.tag.getValue());
		// 下面：使用 Byte.BYTES 是因为它被当作 UInt8 数组。
		// 尽管数组类型是 short[]，这里刻意
		// 不用 Short.BYTES。这是 Ghostwolf 原始 JavaScript 实现中
		// 不存在的 Java 问题
		writer.writeUInt32(this.chunk.length * Byte.BYTES);
		writer.writeUInt8Array(this.chunk);
	}

	@Override
	public long getByteLength(final int version) {
		return 8 + (this.chunk.length * Byte.BYTES);
	}
}
