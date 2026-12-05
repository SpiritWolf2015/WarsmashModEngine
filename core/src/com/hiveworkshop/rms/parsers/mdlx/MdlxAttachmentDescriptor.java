package com.hiveworkshop.rms.parsers.mdlx;

public class MdlxAttachmentDescriptor implements MdlxBlockDescriptor<MdlxAttachment> {
	@Override
	public MdlxAttachment create() {
		return new MdlxAttachment();
	}
}
