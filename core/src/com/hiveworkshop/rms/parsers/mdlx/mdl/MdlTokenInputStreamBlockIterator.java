package com.hiveworkshop.rms.parsers.mdlx.mdl;

import java.util.Iterator;

public class MdlTokenInputStreamBlockIterator implements Iterator<String> {
	private final MdlTokenInputStream stream;
	private String current;
	private boolean hasLoaded = false;

	public MdlTokenInputStreamBlockIterator(final MdlTokenInputStream stream) {
		this.stream = stream;
	}

	@Override
	public String next() {
		if (!this.hasLoaded) {
			hasNext();
		}
		this.hasLoaded = false;
		return this.current;
	}

	@Override
	public boolean hasNext() {
		this.current = this.stream.read();
		this.hasLoaded = true;
		return (this.current != null) && !this.current.equals("}");
	}
}
