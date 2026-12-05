package com.hiveworkshop.rms.parsers.mdlx;
import static com.hiveworkshop.rms.parsers.mdlx.MdlxAnimatedObject.*;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import com.etheller.warsmash.util.War3ID;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlUtils;
import com.hiveworkshop.rms.parsers.mdlx.timeline.MdlxTimeline;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

	public  final class TransformedAnimatedBlockIterator implements Iterator<String> {
		final Iterator<String> delegate;

		public TransformedAnimatedBlockIterator(final Iterator<String> delegate) {
			this.delegate = delegate;
		}

		@Override
		public boolean hasNext() {
			return this.delegate.hasNext();
		}

		@Override
		public String next() {
			final String token = this.delegate.next();
			if (token.equals(MdlUtils.TOKEN_STATIC) && hasNext()) {
				return MdlUtils.TOKEN_STATIC + " " + this.delegate.next();
			}
			return token;
		}
	}
