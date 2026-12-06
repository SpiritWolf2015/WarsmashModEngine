package com.hiveworkshop.rms.parsers.mdlx;

import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlUtils;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

public class MdlxAttachment extends MdlxGenericObject {
	public String path = "";
	public int attachmentId = 0;

	public MdlxAttachment() {
		super(0x800);
	}

	@Override
	public void readMdx(final BinaryReader reader, final int version) {
		final int position = reader.position();
		final long size = reader.readUInt32();

		super.readMdx(reader, version);

		this.path = reader.read(260);
		this.attachmentId = reader.readInt32();

		readTimelines(reader, size - (reader.position() - position));
	}

	@Override
	public void writeMdx(final BinaryWriter writer, final int version) {
		writer.writeUInt32(getByteLength(version));

		super.writeMdx(writer, version);

		writer.writeWithNulls(this.path, 260);
		writer.writeInt32(this.attachmentId);

		writeNonGenericAnimationChunks(writer);
	}

	@Override
	public void readMdl(final MdlTokenInputStream stream, final int version) {
		for (final String token : super.readMdlGeneric(stream)) {
			if (MdlUtils.TOKEN_ATTACHMENT_ID.equals(token)) {
				this.attachmentId = stream.readInt();
			}
			else if (MdlUtils.TOKEN_PATH.equals(token)) {
				this.path = stream.read();
			}
			else if (MdlUtils.TOKEN_VISIBILITY.equals(token)) {
				readTimeline(stream, AnimationMap.KATV);
			}
			else {
				throw new RuntimeException("Unknown token in Attachment " + this.name + ": " + token);
			}
		}
	}

	@Override
	public void writeMdl(final MdlTokenOutputStream stream, final int version) {
		stream.startObjectBlock(MdlUtils.TOKEN_ATTACHMENT, this.name);
		writeGenericHeader(stream);

		// flowtsohg 在他的 JS 里问：
		// 这有必要吗？MDX 提供了它，但 MdlxConv 不使用。
		// Retera:
		// 在 Matrix Eater 里，它出现时我尽量保留，省略时
		// 就省略；Matrix Eater 的 MDL 转 MDX 会生成它们，
		// 并丢弃从 MDL 读到的内容。粗略通读可见 Matrix Eater
		// 明显有 bug，且在 MDL 输出中总会省略
		// 即 AttachmentID 0。
		stream.writeAttrib(MdlUtils.TOKEN_ATTACHMENT_ID, this.attachmentId);

		if ((this.path != null) && (this.path.length() > 0)) {
			stream.writeStringAttrib(MdlUtils.TOKEN_PATH, this.path);
		}

		writeTimeline(stream, AnimationMap.KATV);

		writeGenericTimelines(stream);
		stream.endBlock();
	}

	@Override
	public long getByteLength(final int version) {
		return 268 + super.getByteLength(version);
	}

	public String getPath() {
		return this.path;
	}

	public int getAttachmentId() {
		return this.attachmentId;
	}

	public void setPath(final String path) {
		this.path = path;
	}

	public void setAttachmentId(final int attachmentId) {
		this.attachmentId = attachmentId;
	}
}
