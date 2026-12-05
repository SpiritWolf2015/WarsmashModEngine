package com.etheller.warsmash.viewer5.handlers.w3x;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.GL30;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.etheller.warsmash.util.RenderMathUtils;
import com.etheller.warsmash.viewer5.ViewerTextureRenderable;

/**
 * TODO this is copied from RivSoft stuff.
 * https://github.com/d07RiV/wc3data/blob/3435e9728663825d892693318d0a0bb823dfad8c/src/mdx/viewer/handlers/w3x/splatmodel.js
 *
 * Shouldn't this just be a geomtry shader that takes X/Y/Texture as input and
 * renders a splat, so that we can simply change the X/Y attribute values and
 * move around the unit selection circles without memory allocations? For now I
 * plan to simply port the RivSoft stuff, and come back later.
 */
public class SplatModel implements Comparable<SplatModel> {
	private static final int MAX_VERTICES = 65000;
	 static final float NO_ABS_HEIGHT = -257f;
	private final ViewerTextureRenderable texture;
	private final List<Batch> batches;
	public final float[] color;
	 final List<float[]> locations;
	 final List<SplatMover> splatInstances;
	private final boolean unshaded;
	private final boolean noDepthTest;
	private final boolean highPriority;
	private final boolean aboveWater;

	public SplatModel(final GL30 gl, final ViewerTextureRenderable texture, final List<float[]> locations,
			final float[] centerOffset, final List<Consumer<SplatMover>> unitMapping, final boolean unshaded,
			final boolean noDepthTest, final boolean highPriority, final boolean aboveWater) {
		this.texture = texture;
		this.unshaded = unshaded;
		this.noDepthTest = noDepthTest;
		this.highPriority = highPriority;
		this.aboveWater = aboveWater;
		this.batches = new ArrayList<>();
		this.color = new float[] { 1, 1, 1, 1 };

		this.locations = locations;
		if (unitMapping != null) {
			this.splatInstances = new ArrayList<>();
			for (int i = 0; i < unitMapping.size(); i++) {
				this.splatInstances.add(new SplatMover(this));
			}
		}
		else {
			this.splatInstances = null;
		}
		loadBatches(gl, centerOffset);
		if (unitMapping != null) {
			if (this.splatInstances.size() != unitMapping.size()) {
				throw new IllegalStateException();
			}
			for (int i = 0; i < this.splatInstances.size(); i++) {
				unitMapping.get(i).accept(this.splatInstances.get(i));
			}
		}
	}

	public void compact(final GL30 gl, final float[] centerOffset) {
		// delete all the batches
		for (final Batch b : this.batches) {
			// Vertices
			gl.glDeleteBuffer(b.vertexBuffer);

			// Faces.
			gl.glDeleteBuffer(b.faceBuffer);
		}
		this.batches.clear();

		loadBatches(gl, centerOffset);
	}

	private void loadBatches(final GL30 gl, final float[] centerOffset) {
		final List<float[]> vertices = new ArrayList<>();
		final List<float[]> uvs = new ArrayList<>();
		final List<float[]> absoluteHeights = new ArrayList<>();
		final List<int[]> indices = new ArrayList<>();
		final List<SplatMover> batchRenderUnits = new ArrayList<>();
		final int instances = this.locations.size();
		for (int idx = 0; idx < instances; ++idx) {
			final float[] locs = this.locations.get(idx);
			final float x0 = locs[0];
			final float y0 = locs[1];
			final float x1 = locs[2];
			final float y1 = locs[3];
			final float zoffs = locs[4];

			final float centerOffsetX = centerOffset[0];
			final float centerOffsetY = centerOffset[1];
			final int ix0 = (int) Math.floor((x0 - centerOffsetX) / 128.0);
			final int ix1 = (int) Math.ceil((x1 - centerOffsetX) / 128.0);
			final int iy0 = (int) Math.floor((y0 - centerOffsetY) / 128.0);
			final int iy1 = (int) Math.ceil((y1 - centerOffsetY) / 128.0);

			final int newVerts = ((iy1 - iy0) + 1) * ((ix1 - ix0) + 1);
			final int maxPossibleVerts = ((int) Math.ceil((y1 - y0) / 128.0) + 2)
					* ((int) Math.ceil((x1 - x0) / 128.0) + 2);
			final int maxPossibleFaces = ((int) Math.ceil((y1 - y0) / 128.0) + 1)
					* ((int) Math.ceil((x1 - x0) / 128.0) + 1);

			int start = vertices.size();
			final SplatMover splatMover = (this.splatInstances == null) ? null
					: this.splatInstances.get(idx).reset(start * 3 * 4, indices.size() * 6 * 2, idx);

			final int numVertsToCrate = splatMover == null ? newVerts : maxPossibleVerts;
			if (numVertsToCrate > MAX_VERTICES) {
				continue;
			}

			final int step = (ix1 - ix0) + 1;
			if ((start + numVertsToCrate) > MAX_VERTICES) {
				addBatch(gl, vertices, uvs, absoluteHeights, indices, batchRenderUnits);
				vertices.clear();
				uvs.clear();
				absoluteHeights.clear();
				indices.clear();
				batchRenderUnits.clear();
				start = 0;
			}

			final float uvXScale = x1 - x0;
			final float uvYScale = y1 - y0;
			for (int iy = iy0; iy <= iy1; ++iy) {
				final float y = (iy * 128.0f) + centerOffsetY;
				for (int ix = ix0; ix <= ix1; ++ix) {
					final float x = (ix * 128.0f) + centerOffsetX;
					final float[] vertex = new float[] { x, y, zoffs };
					vertices.add(vertex);
					final float[] uv = new float[] { (x - x0) / uvXScale, 1.0f - ((y - y0) / uvYScale) };
					uvs.add(uv);
					final float[] absHeight = new float[] { NO_ABS_HEIGHT };
					absoluteHeights.add(absHeight);
					if (splatMover != null) {
						splatMover.vertices.add(vertex);
						splatMover.uvs.add(uv);
						splatMover.absoluteHeights.add(absHeight);
					}
				}
			}
			if (splatMover != null) {
				splatMover.uvXScale = uvXScale;
				splatMover.uvYScale = uvYScale;
				splatMover.locs = locs;
				splatMover.ix0 = ix0;
				splatMover.iy0 = iy0;
				splatMover.ix1 = ix1;
				splatMover.iy1 = iy1;

				final float y = (iy1 * 128.0f) + centerOffsetY;
				final float x = (ix1 * 128.0f) + centerOffsetX;
				while (splatMover.vertices.size() < maxPossibleVerts) {
					final float[] vertex = new float[] { x, y, zoffs };
					vertices.add(vertex);
					final float[] uv = new float[] { (x - x0) / uvXScale, 1.0f - ((y - y0) / uvYScale) };
					uvs.add(uv);
					final float[] absHeight = new float[] { NO_ABS_HEIGHT };
					absoluteHeights.add(absHeight);
					splatMover.vertices.add(vertex);
					splatMover.uvs.add(uv);
					splatMover.absoluteHeights.add(absHeight);
				}
			}
			for (int i = 0; i < (iy1 - iy0); ++i) {
				for (int j = 0; j < (ix1 - ix0); ++j) {
					final int i0 = start + (i * step) + j;
					final int[] indexArray = new int[] { i0, i0 + 1, i0 + step, i0 + 1, i0 + step + 1, i0 + step };
					indices.add(indexArray);
					if (splatMover != null) {
						splatMover.indices.add(indexArray);
					}
				}
			}
			if (this.splatInstances != null) {
				batchRenderUnits.add(splatMover);

				while (splatMover.indices.size() < maxPossibleFaces) {
					final int i0 = start;
					final int[] indexArray = new int[] { i0, i0, i0, i0, i0, i0 };
					indices.add(indexArray);
					splatMover.indices.add(indexArray);
				}
			}

		}
		if (indices.size() > 0) {
			addBatch(gl, vertices, uvs, absoluteHeights, indices, batchRenderUnits);
		}
		if (this.splatInstances != null) {
			for (final SplatMover splatMover : this.splatInstances) {
				if (splatMover.hidden) {
					splatMover.hide();
				}
			}
		}
	}

	private void addBatch(final GL30 gl, final List<float[]> vertices, final List<float[]> uvs,
			final List<float[]> absoluteHeights, final List<int[]> indices, final List<SplatMover> batchRenderUnits) {
		final int uvsOffset = vertices.size() * 3 * 4;
		final int paramsOffset = uvsOffset + (uvs.size() * 4 * 2);

		final int vertexBuffer = gl.glGenBuffer();
		gl.glBindBuffer(GL30.GL_ARRAY_BUFFER, vertexBuffer);
		gl.glBufferData(GL30.GL_ARRAY_BUFFER, uvsOffset + (uvs.size() * 4 * 2) + (absoluteHeights.size() * 4), null,
				GL30.GL_STATIC_DRAW);
		gl.glBufferSubData(GL30.GL_ARRAY_BUFFER, 0, vertices.size() * 4 * 3, RenderMathUtils.wrap(vertices));
		gl.glBufferSubData(GL30.GL_ARRAY_BUFFER, uvsOffset, uvs.size() * 4 * 2, RenderMathUtils.wrap(uvs));
		gl.glBufferSubData(GL30.GL_ARRAY_BUFFER, paramsOffset, absoluteHeights.size() * 4,
				RenderMathUtils.wrap(absoluteHeights));

		final int faceBuffer = gl.glGenBuffer();
		gl.glBindBuffer(GL30.GL_ELEMENT_ARRAY_BUFFER, faceBuffer);
		gl.glBufferData(GL30.GL_ELEMENT_ARRAY_BUFFER, indices.size() * 6 * 2, RenderMathUtils.wrapFaces(indices),
				GL30.GL_STATIC_DRAW);

		this.batches.add(new Batch(uvsOffset, vertexBuffer, faceBuffer, indices.size() * 6, paramsOffset));
		for (final SplatMover mover : batchRenderUnits) {
			mover.vertexBuffer = vertexBuffer;
			mover.uvsOffset = uvsOffset;
			mover.faceBuffer = faceBuffer;
			mover.absHeightsOffset = paramsOffset;
		}
	}

	public void render(final GL30 gl, final ShaderProgram shader) {
		// Texture

		if (this.noDepthTest) {
			gl.glDisable(GL20.GL_DEPTH_TEST);
		}
		else {
			gl.glEnable(GL20.GL_DEPTH_TEST);
		}
		gl.glActiveTexture(GL30.GL_TEXTURE1);
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.texture.getGlHandle());
		shader.setUniformi("u_show_lighting", this.unshaded ? 0 : 1);
		shader.setUniformi("u_aboveWater", this.aboveWater ? 1 : 0);
		shader.setUniform4fv("u_color", this.color, 0, 4);

		for (final Batch b : this.batches) {
			// Vertices
			gl.glBindBuffer(GL30.GL_ARRAY_BUFFER, b.vertexBuffer);
			shader.setVertexAttribute("a_position", 3, GL30.GL_FLOAT, false, 12, 0);
			shader.setVertexAttribute("a_uv", 2, GL30.GL_FLOAT, false, 8, b.uvsOffset);
			shader.setVertexAttribute("a_absoluteHeight", 1, GL30.GL_FLOAT, false, 4, b.paramsOffset);

			// Faces.
			gl.glBindBuffer(GL30.GL_ELEMENT_ARRAY_BUFFER, b.faceBuffer);

			// Draw
			gl.glDrawElements(GL30.GL_TRIANGLES, b.elements, GL30.GL_UNSIGNED_SHORT, 0);
		}

	}

	public boolean isNoDepthTest() {
		return this.noDepthTest;
	}

	public boolean isHighPriority() {
		return this.highPriority;
	}

	public SplatMover add(final float x, final float y, final float x2, final float y2, final float zDepthUpward,
			final float[] centerOffset) {
		this.locations.add(new float[] { x, y, x2, y2, zDepthUpward });
		final SplatMover splatMover;
		if (this.splatInstances != null) {
			splatMover = new SplatMover(this);
			this.splatInstances.add(splatMover);
		}
		else {
			splatMover = null;
		}
		compact(Gdx.gl30, centerOffset);
		return splatMover;
	}





	@Override
	public int compareTo(final SplatModel other) {
		if (this.locations.isEmpty()) {
			if (other.locations.isEmpty()) {
				return 0;
			}
			else {
				return 1;
			}
		}
		else {
			if (other.locations.isEmpty()) {
				return -1;
			}
			else {
				return Float.compare(this.locations.get(0)[4], other.locations.get(0)[4]);
			}
		}
	}
}
