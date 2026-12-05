package com.etheller.warsmash.viewer5.handlers.mdx;
import static com.etheller.warsmash.viewer5.handlers.mdx.MdxHandler.*;

import java.util.ArrayList;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.etheller.warsmash.viewer5.HandlerResource;
import com.etheller.warsmash.viewer5.ModelViewer;
import com.etheller.warsmash.viewer5.handlers.ModelHandler;
import com.etheller.warsmash.viewer5.handlers.ResourceHandlerConstructionParams;
import com.etheller.warsmash.viewer5.handlers.blp.BlpHandler;
import com.etheller.warsmash.viewer5.handlers.blp.DdsHandler;
import com.etheller.warsmash.viewer5.handlers.tga.TgaHandler;

	public  final class Shaders {
		Shaders() {

		}

		public ShaderProgram complex;
		public ShaderProgram complexShadowMap;
		public ShaderProgram extended;
		public ShaderProgram extendedShadowMap;
		public ShaderProgram simple;
		public ShaderProgram particles;
		public ShaderProgram hd;
	}
