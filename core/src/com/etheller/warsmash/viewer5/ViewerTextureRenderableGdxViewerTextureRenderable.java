package com.etheller.warsmash.viewer5;
import static com.etheller.warsmash.viewer5.ViewerTextureRenderable.*;
import com.badlogic.gdx.graphics.Texture;

	public class ViewerTextureRenderableGdxViewerTextureRenderable implements ViewerTextureRenderable {


		private final com.badlogic.gdx.graphics.Texture gdxTexture;

		public ViewerTextureRenderableGdxViewerTextureRenderable(final Texture texture) {
			this.gdxTexture = texture;
		}

		@Override
		public int getGlTarget() {
			return this.gdxTexture.glTarget;
		}

		@Override
		public int getGlHandle() {
			return this.gdxTexture.getTextureObjectHandle();
		}
	}
