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
		// Below: Byte.BYTES used because it's mean as a UInt8 array. This is
		// not using Short.BYTES, deliberately, despite using a short[] as the
		// type for the array. This is a Java problem that did not exist in the original
		// JavaScript implementation by Ghostwolf
		writer.writeUInt32(this.chunk.length * Byte.BYTES);
		writer.writeUInt8Array(this.chunk);
	}

	@Override
	public long getByteLength(final int version) {
		return 8 + (this.chunk.length * Byte.BYTES);
	}
}
