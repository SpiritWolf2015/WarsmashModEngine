package com.etheller.warsmash.viewer5.handlers.mdx;
import static com.etheller.warsmash.viewer5.handlers.mdx.Geoset.*;

import java.util.Arrays;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.etheller.warsmash.viewer5.gl.ANGLEInstancedArrays;
import com.hiveworkshop.rms.parsers.mdlx.MdlxGeoset;

	public  final class GeosetVariants {
		final boolean[] alpha;
		final boolean[] color;
		final boolean[] object;

		public GeosetVariants(final int size) {
			this.alpha = new boolean[size];
			this.color = new boolean[size];
			this.object = new boolean[size];
		}

	}
