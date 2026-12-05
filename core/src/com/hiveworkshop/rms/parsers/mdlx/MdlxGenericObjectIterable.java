package com.hiveworkshop.rms.parsers.mdlx;

import java.util.Iterator;

import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;

public class MdlxGenericObjectIterable implements Iterable<String> {
	private final MdlxGenericObject object;
	private final MdlTokenInputStream stream;

	public MdlxGenericObjectIterable(final MdlxGenericObject object, final MdlTokenInputStream stream) {
		this.object = object;
		this.stream = stream;
	}

	@Override
	public Iterator<String> iterator() {
		return new MdlxGenericObject.WrappedMdlTokenIterator(this.object.readAnimatedBlock(this.stream), this.object, this.stream);
	}
}
