package com.hiveworkshop.rms.parsers.mdlx.mdl;

import java.util.Iterator;

public class MdlTokenInputStreamBlockIterable implements Iterable<String> {
	private final MdlTokenInputStream stream;

	public MdlTokenInputStreamBlockIterable(final MdlTokenInputStream stream) {
		this.stream = stream;
	}

	@Override
	public Iterator<String> iterator() {
		return new MdlTokenInputStreamBlockIterator(this.stream);
	}
}
