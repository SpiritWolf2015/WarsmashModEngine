package com.hiveworkshop.rms.parsers.mdlx;

import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;

/** 职责：为泛型对象内存格式装配提供不依赖模型上下文的具名实现。 */
public class FixedMdlxGenericObject extends MdlxGenericObject {

	public FixedMdlxGenericObject(final int flags) {
		super(flags);
	}

	@Override
	public void readMdl(final MdlTokenInputStream stream, final int version) {
	}

	@Override
	public void writeMdl(final MdlTokenOutputStream stream, final int version) {
	}

	public Iterable<String> readGeneric(final MdlTokenInputStream stream) {
		return this.readMdlGeneric(stream);
	}
}
