package com.etheller.warsmash.viewer5.handlers.w3x;
import static com.etheller.warsmash.viewer5.handlers.w3x.SplatModel.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.GL30;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.etheller.warsmash.util.RenderMathUtils;
import com.etheller.warsmash.viewer5.ViewerTextureRenderable;

	public  final class Batch {
		final int uvsOffset;
		final int vertexBuffer;
		final int faceBuffer;
		final int elements;
		final int paramsOffset;

		public Batch(final int uvsOffset, final int vertexBuffer, final int faceBuffer, final int elements,
				final int paramsOffset) {
			this.uvsOffset = uvsOffset;
			this.vertexBuffer = vertexBuffer;
			this.faceBuffer = faceBuffer;
			this.elements = elements;
			this.paramsOffset = paramsOffset;
		}
	}
