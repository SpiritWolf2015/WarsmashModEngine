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

	public  final class SplatMover {
		public int absHeightsOffset;
		public int faceBuffer;
		public int uvsOffset;
		public int iy1;
		public int ix1;
		public int iy0;
		public int ix0;
		public float[] locs;
		public float uvYScale;
		public float uvXScale;
		int vertexBuffer;
		int startOffset;
		int start;
		final List<float[]> vertices = new ArrayList<>();
		final List<float[]> uvs = new ArrayList<>();
		final List<float[]> absoluteHeights = new ArrayList<>();
		final List<int[]> indices = new ArrayList<>();
		int indicesStartOffset;
		int index;
		final SplatModel splatModel;
		boolean hidden = false;
		boolean heightIsAbsolute = false;
		float absoluteHeightValue = 0.0f;

		SplatMover(final SplatModel splatModel) {
			this.splatModel = splatModel;
		}

		SplatMover reset(final int i, final int indicesStartOffset, final int index) {
			this.startOffset = i;
			this.indicesStartOffset = indicesStartOffset;
			this.start = i / 12;
			this.index = index;
			this.vertices.clear();
			this.uvs.clear();
			this.absoluteHeights.clear();
			this.indices.clear();
			return this;
		}

		public void move(final float deltaX, final float deltaY, final float[] centerOffset) {
			this.locs[0] += deltaX;
			this.locs[2] += deltaX;
			this.locs[1] += deltaY;
			this.locs[3] += deltaY;
			if (!this.hidden) {
				updateAfterMove(centerOffset);
			}
		}

		public void setLocation(final float x, final float y, final float[] centerOffset) {
			final float width = this.locs[2] - this.locs[0];
			final float height = this.locs[3] - this.locs[1];
			this.locs[0] = x - (width / 2);
			this.locs[2] = x + (width / 2);
			this.locs[1] = y - (height / 2);
			this.locs[3] = y + (height / 2);
			updateAfterMove(centerOffset);
		}

		void updateAfterMove(final float[] centerOffset) {
			final float x0 = this.locs[0];
			final float y0 = this.locs[1];
			final float x1 = this.locs[2];
			final float y1 = this.locs[3];

			final float centerOffsetX = centerOffset[0];
			final float centerOffsetY = centerOffset[1];
			final int ix0 = (int) Math.floor((x0 - centerOffsetX) / 128.0);
			final int ix1 = (int) Math.ceil((x1 - centerOffsetX) / 128.0);
			final int iy0 = (int) Math.floor((y0 - centerOffsetY) / 128.0);
			final int iy1 = (int) Math.ceil((y1 - centerOffsetY) / 128.0);

			final GL30 gl = Gdx.gl30;
			gl.glBindBuffer(GL30.GL_ARRAY_BUFFER, this.vertexBuffer);
			if ((ix0 != this.ix0) || (iy0 != this.iy0) || (ix1 != this.ix1) || (iy1 != this.iy1)) {
				// splat geometry has moved, difficult case
				final float newVerts = ((iy1 - iy0) + 1) * ((ix1 - ix0) + 1);
				if (newVerts <= this.uvs.size()) {
				}
				int vertexIndex = 0;
				float y = 0;
				float x = 0;
				for (int iy = iy0; iy <= iy1; ++iy) {
					y = (iy * 128.0f) + centerOffsetY;
					for (int ix = ix0; ix <= ix1; ++ix) {
						x = (ix * 128.0f) + centerOffsetX;
						final float[] vertexToUpdate = this.vertices.get(vertexIndex);
						vertexToUpdate[0] = x;
						vertexToUpdate[1] = y;
						final float[] uvItem = this.uvs.get(vertexIndex);
						uvItem[0] = (x - x0) / this.uvXScale;
						uvItem[1] = 1.0f - ((y - y0) / this.uvYScale);
						vertexIndex++;
					}
				}

				for (; vertexIndex < this.vertices.size(); vertexIndex++) {
					final float[] vertexToUpdate = this.vertices.get(vertexIndex);
					vertexToUpdate[0] = x;
					vertexToUpdate[1] = y;
					final float[] uvItem = this.uvs.get(vertexIndex);
					uvItem[0] = (x - x0) / this.uvXScale;
					uvItem[1] = 1.0f - ((y - y0) / this.uvYScale);
				}
				gl.glBufferSubData(GL30.GL_ARRAY_BUFFER, this.startOffset, 4 * 3 * this.vertices.size(),
						RenderMathUtils.wrap(this.vertices));

				final int step = (ix1 - ix0) + 1;
				int faceIndicesIndex = 0;
				for (int i = 0; i < (iy1 - iy0); ++i) {
					for (int j = 0; j < (ix1 - ix0); ++j) {
						final int i0 = this.start + (i * step) + j;
						final int[] indexArr = this.indices.get(faceIndicesIndex++);
						indexArr[0] = i0;
						indexArr[1] = i0 + 1;
						indexArr[2] = i0 + step;
						indexArr[3] = i0 + 1;
						indexArr[4] = i0 + step + 1;
						indexArr[5] = i0 + step;
					}
				}

				for (; faceIndicesIndex < this.indices.size(); faceIndicesIndex++) {
					final int i0 = this.start;
					final int[] indexArr = this.indices.get(faceIndicesIndex);
					for (int i = 0; i < indexArr.length; i++) {
						indexArr[i] = i0;
					}
				}
				gl.glBindBuffer(GL30.GL_ELEMENT_ARRAY_BUFFER, this.faceBuffer);
				gl.glBufferSubData(GL30.GL_ELEMENT_ARRAY_BUFFER, this.indicesStartOffset, 6 * 2 * this.indices.size(),
						RenderMathUtils.wrapFaces(this.indices));
				this.ix0 = ix0;
				this.iy0 = iy0;
				this.ix1 = ix1;
				this.iy1 = iy1;
			}
			else {
				// splat will use same geometry, easy case, just update the UVs

				int index = 0;
				for (int iy = iy0; iy <= iy1; ++iy) {
					final float y = (iy * 128.0f) + centerOffsetY;
					for (int ix = ix0; ix <= ix1; ++ix) {
						final float x = (ix * 128.0f) + centerOffsetX;
						final float[] uvItem = this.uvs.get(index++);
						uvItem[0] = (x - x0) / this.uvXScale;
						uvItem[1] = 1.0f - ((y - y0) / this.uvYScale);
					}
				}
			}
			gl.glBufferSubData(GL30.GL_ARRAY_BUFFER, this.uvsOffset + ((this.startOffset / 3) * 2),
					4 * 2 * this.uvs.size(), RenderMathUtils.wrap(this.uvs));
			if (this.heightIsAbsolute) {
				updateAbsoluteHeightParams();
			}
		}

		public void destroy(final GL30 gl, final float[] centerOffset) {
			this.splatModel.locations.remove(this.index);
			this.splatModel.splatInstances.remove(this.index);
			this.splatModel.compact(gl, centerOffset);
		}

		public void hide() {
			// does not remove the shadow, just makes it not show, so it would still be
			// using GPU resources
			final GL30 gl = Gdx.gl30;
			for (final float[] vertex : this.vertices) {
				for (int i = 0; i < vertex.length; i++) {
					vertex[i] = 0.0f;
				}
			}
			for (final int[] indices : this.indices) {
				for (int i = 0; i < indices.length; i++) {
					indices[i] = 0;
				}
			}
			for (final float[] uv : this.uvs) {
				for (int i = 0; i < uv.length; i++) {
					uv[i] = 0;
				}
			}
			gl.glBindBuffer(GL30.GL_ARRAY_BUFFER, this.vertexBuffer);
			gl.glBufferSubData(GL30.GL_ARRAY_BUFFER, this.startOffset, 4 * 3 * this.vertices.size(),
					RenderMathUtils.wrap(this.vertices));
			gl.glBindBuffer(GL30.GL_ELEMENT_ARRAY_BUFFER, this.faceBuffer);
			gl.glBufferSubData(GL30.GL_ELEMENT_ARRAY_BUFFER, this.indicesStartOffset, 6 * 2 * this.indices.size(),
					RenderMathUtils.wrapFaces(this.indices));
			gl.glBufferSubData(GL30.GL_ARRAY_BUFFER, this.uvsOffset + ((this.startOffset / 3) * 2),
					4 * 2 * this.uvs.size(), RenderMathUtils.wrap(this.uvs));
			this.hidden = true;
		}

		public void show(final float[] centerOffset) {
			// It tries to only update if it is located at a new position... but here we are
			// forcing it visible again by putting the position outside the map
			this.ix0 = this.ix1 = this.iy0 = this.iy1 = Integer.MIN_VALUE;
			move(0, 0, centerOffset);
			this.hidden = false;
		}

		public void setHeightAbsolute(final boolean absolute, final float absoluteHeightValue) {
			this.absoluteHeightValue = absoluteHeightValue;
			if (absolute != this.heightIsAbsolute) {
				this.heightIsAbsolute = absolute;
				updateAbsoluteHeightParams();
			}
		}

		void updateAbsoluteHeightParams() {
			final GL30 gl = Gdx.gl30;
			final float height = this.heightIsAbsolute ? this.absoluteHeightValue : NO_ABS_HEIGHT;
			for (final float[] absHeight : this.absoluteHeights) {
				absHeight[0] = height;
			}
			gl.glBindBuffer(GL30.GL_ARRAY_BUFFER, this.vertexBuffer);
			gl.glBufferSubData(GL30.GL_ARRAY_BUFFER, this.absHeightsOffset + (this.startOffset / 3),
					this.absoluteHeights.size() * 4, RenderMathUtils.wrap(this.absoluteHeights));
		}
	}
