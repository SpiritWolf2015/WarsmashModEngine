package com.etheller.warsmash.viewer5;
import static com.etheller.warsmash.viewer5.Scene.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.GL30;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.viewer5.gl.Extensions;
import com.etheller.warsmash.viewer5.gl.WebGL;
import com.etheller.warsmash.viewer5.handlers.w3x.DynamicShadowManager;

	public  final class InstanceDepthComparator implements Comparator<ModelInstance> {
		@Override
		public int compare(final ModelInstance o1, final ModelInstance o2) {
			return Float.compare(o2.depth, o1.depth);
		}
	}
