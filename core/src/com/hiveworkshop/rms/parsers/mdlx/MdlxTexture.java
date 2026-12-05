package com.hiveworkshop.rms.parsers.mdlx;

import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlUtils;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

public class MdlxTexture implements MdlxBlock {


	public int replaceableId = 0;
	public String path = "";
	public MdlxTextureWrapMode wrapMode = MdlxTextureWrapMode.REPEAT_BOTH;
	public boolean reforged = false;

	@Override
	public void readMdx(final BinaryReader reader, final int version) {
		this.replaceableId = reader.readInt32();
		this.path = reader.read(260);
		this.wrapMode = MdlxTextureWrapMode.fromId(reader.readInt32());
	}

	@Override
	public void writeMdx(final BinaryWriter writer, final int version) {
		writer.writeInt32(this.replaceableId);
		writer.writeWithNulls(this.path, 260);
		writer.writeInt32(this.wrapMode.ordinal());
	}

	@Override
	public void readMdl(final MdlTokenInputStream stream, final int version) {
		for (final String token : stream.readBlock()) {
						{
				final Object _sw157 = token;
					if ((MdlUtils.TOKEN_IMAGE.equals(_sw157))) {

										this.path = stream.read();


					}
					else if ((MdlUtils.TOKEN_REPLACEABLE_ID.equals(_sw157))) {

										this.replaceableId = stream.readInt();


					}
					else if ((MdlUtils.TOKEN_WRAP_WIDTH.equals(_sw157))) {

										this.wrapMode = MdlxTextureWrapMode.fromId(this.wrapMode.ordinal() + 0x1);


					}
					else if ((MdlUtils.TOKEN_WRAP_HEIGHT.equals(_sw157))) {

										this.wrapMode = MdlxTextureWrapMode.fromId(this.wrapMode.ordinal() + 0x2);


					}
					else {

										throw new RuntimeException("Unknown token in Texture: " + token);

					}
			}
		}
	}

	@Override
	public void writeMdl(final MdlTokenOutputStream stream, final int version) {
		stream.startBlock(MdlUtils.TOKEN_BITMAP);
		stream.writeStringAttrib(MdlUtils.TOKEN_IMAGE, this.path);

		if (this.replaceableId != 0) {
			stream.writeAttrib(MdlUtils.TOKEN_REPLACEABLE_ID, this.replaceableId);
		}

		if ((this.wrapMode == MdlxTextureWrapMode.WRAP_WIDTH) || (this.wrapMode == MdlxTextureWrapMode.WRAP_BOTH)) {
			stream.writeFlag(MdlUtils.TOKEN_WRAP_WIDTH);
		}

		if ((this.wrapMode == MdlxTextureWrapMode.WRAP_HEIGHT) || (this.wrapMode == MdlxTextureWrapMode.WRAP_BOTH)) {
			stream.writeFlag(MdlUtils.TOKEN_WRAP_HEIGHT);
		}

		stream.endBlock();
	}

	public int getReplaceableId() {
		return this.replaceableId;
	}

	public String getPath() {
		return this.path;
	}

	public MdlxTextureWrapMode getWrapMode() {
		return this.wrapMode;
	}

	public void setReplaceableId(final int replaceableId) {
		this.replaceableId = replaceableId;
	}

	public void setPath(final String path) {
		this.path = path;
	}

	public void setWrapMode(final MdlxTextureWrapMode wrapMode) {
		this.wrapMode = wrapMode;
	}
}
