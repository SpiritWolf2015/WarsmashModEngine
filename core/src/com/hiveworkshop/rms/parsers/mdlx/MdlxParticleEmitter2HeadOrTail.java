package com.hiveworkshop.rms.parsers.mdlx;
import static com.hiveworkshop.rms.parsers.mdlx.MdlxParticleEmitter2.*;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlUtils;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

	public enum MdlxParticleEmitter2HeadOrTail {
		HEAD("Head", true, false),
		TAIL("Tail", false, true),
		BOTH("Both", true, true);

		String token;
		boolean includesHead;
		boolean includesTail;

		private MdlxParticleEmitter2HeadOrTail(final String token, final boolean includesHead, final boolean includesTail) {
			this.token = token;
			this.includesHead = includesHead;
			this.includesTail = includesTail;
		}

		public static MdlxParticleEmitter2HeadOrTail fromId(final int id) {
			return values()[id & 0x3];
		}

		public static int nameToId(final String name) {
			for (final MdlxParticleEmitter2HeadOrTail mode : values()) {
				if (mode.token.equals(name)) {
					return mode.ordinal();
				}
			}

			return -1;
		}

		@Override
		public String toString() {
			return this.token;
		}

		public boolean isIncludesHead() {
			return this.includesHead;
		}

		public boolean isIncludesTail() {
			return this.includesTail;
		}
	}
