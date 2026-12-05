package com.etheller.warsmash.viewer5.handlers.mdx;
import static com.etheller.warsmash.viewer5.handlers.mdx.GenericObject.*;

import com.etheller.warsmash.util.RenderMathUtils;
import com.hiveworkshop.rms.parsers.mdlx.AnimationMap;
import com.hiveworkshop.rms.parsers.mdlx.MdlxGenericObject;

	public  final class GenericObjectVariants {
		boolean[] translation;
		boolean[] rotation;
		boolean[] scale;
		boolean[] generic;

		public GenericObjectVariants(final int sequencesCount) {
			this.translation = new boolean[sequencesCount];
			this.rotation = new boolean[sequencesCount];
			this.scale = new boolean[sequencesCount];
			this.generic = new boolean[sequencesCount];
		}
	}
