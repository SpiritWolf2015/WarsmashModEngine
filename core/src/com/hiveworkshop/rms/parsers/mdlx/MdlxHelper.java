package com.hiveworkshop.rms.parsers.mdlx;

import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlUtils;

public class MdlxHelper extends MdlxGenericObject {
	public MdlxHelper() {
		super(0x0); // 注意：ghostwolf 的 JS 没有传 0x1 标志？？？？
		// 另一条注意：设置 0x1 标志会让其它转换程序疯狂报错
		// messages
	}

	@Override
	public void readMdl(final MdlTokenInputStream stream, final int version) {
		for (final String token : readMdlGeneric(stream)) {
			throw new RuntimeException("Unknown token in Helper: " + token);
		}
	}

	@Override
	public void writeMdl(final MdlTokenOutputStream stream, final int version) {
		stream.startObjectBlock(MdlUtils.TOKEN_HELPER, name);
		writeGenericHeader(stream);
		writeGenericTimelines(stream);
		stream.endBlock();
	}
}
