package com.etheller.warsmash.viewer5.handlers.mdx;
import java.util.List;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.Camera;
import com.etheller.warsmash.viewer5.ModelViewer;
import com.etheller.warsmash.viewer5.Scene;
import com.etheller.warsmash.viewer5.Texture;
import com.etheller.warsmash.viewer5.gl.DataTexture;
import com.etheller.warsmash.viewer5.gl.WebGL;
import com.etheller.warsmash.viewer5.handlers.w3x.DynamicShadowManager;
import com.etheller.warsmash.viewer5.handlers.w3x.W3xSceneLightManager;

public class BatchGroupRenderPart1 {
	public List<Integer> replaceables;
	public Layer ormLayer;
	public Layer normalsLayer;
	public Layer teamColorLayer;
	public WebGL webGL;
	public Batch batch;
	public Geoset geoset;
	public Layer emissiveLayer;
	public Layer environmentMapLayer;
	public Layer diffuseLayer;
	public ShaderProgram shader;
	public List<Texture> textures;
	public MdxComplexInstance instance;
	public final BatchGroup outer;
	public BatchGroupRenderPart1(final BatchGroup outer, final List<Integer> replaceables, final Layer ormLayer, final Layer normalsLayer, final Layer teamColorLayer, final WebGL webGL, final Batch batch, final Geoset geoset, final Layer emissiveLayer, final Layer environmentMapLayer, final Layer diffuseLayer, final ShaderProgram shader, final List<Texture> textures, final MdxComplexInstance instance) {
		this.outer = outer;
		this.replaceables = replaceables;
		this.ormLayer = ormLayer;
		this.normalsLayer = normalsLayer;
		this.teamColorLayer = teamColorLayer;
		this.webGL = webGL;
		this.batch = batch;
		this.geoset = geoset;
		this.emissiveLayer = emissiveLayer;
		this.environmentMapLayer = environmentMapLayer;
		this.diffuseLayer = diffuseLayer;
		this.shader = shader;
		this.textures = textures;
		this.instance = instance;

	}

	public void run() {

					shader.setUniformf("u_filterMode", diffuseLayer.filterMode);

					final int diffuseId = Math.max(0, instance.layerTextures[diffuseLayer.index]);
					final int normalsId = Math.max(0, instance.layerTextures[normalsLayer.index]);
					final int ormId = Math.max(0, instance.layerTextures[ormLayer.index]);
					final int emissiveId = Math.max(0, instance.layerTextures[emissiveLayer.index]);
					final int teamColorId = Math.max(0, instance.layerTextures[teamColorLayer.index]);
					final int environmentMapId = Math.max(0, instance.layerTextures[environmentMapLayer.index]);

					final Texture diffuseTexture;
					final Texture normalsTexture;
					final Texture ormTexture;
					final Texture emissiveTexture = textures.get(emissiveId);
					final Texture teamColorTexture;
					final Texture environmentMapTexture = textures.get(environmentMapId);

					{
						final Integer replaceable = replaceables.get(diffuseId);
						if ((replaceable > 0) && (replaceable < WarsmashConstants.REPLACEABLE_TEXTURE_LIMIT)
								&& (instance.replaceableTextures_diffuse[replaceable] != null)) {
							diffuseTexture = instance.replaceableTextures_diffuse[replaceable];
						}
						else {
							diffuseTexture = textures.get(diffuseId);
						}
					}

					{
						final Integer replaceable = replaceables.get(normalsId);
						if ((replaceable > 0) && (replaceable < WarsmashConstants.REPLACEABLE_TEXTURE_LIMIT)
								&& (instance.replaceableTextures_normal[replaceable] != null)) {
							normalsTexture = instance.replaceableTextures_normal[replaceable];
						}
						else {
							normalsTexture = textures.get(normalsId);
						}
					}

					{
						final Integer replaceable = replaceables.get(ormId);
						if ((replaceable > 0) && (replaceable < WarsmashConstants.REPLACEABLE_TEXTURE_LIMIT)
								&& (instance.replaceableTextures_orm[replaceable] != null)) {
							ormTexture = instance.replaceableTextures_orm[replaceable];
						}
						else {
							ormTexture = textures.get(ormId);
						}
					}

					final Integer replaceable = replaceables.get(teamColorId);
					if ((replaceable > 0) && (replaceable < WarsmashConstants.REPLACEABLE_TEXTURE_LIMIT)
							&& (instance.replaceableTextures[replaceable] != null)) {
						teamColorTexture = instance.replaceableTextures[replaceable];
					}
					else {
						teamColorTexture = textures.get(teamColorId);
					}

					webGL.bindTexture(diffuseTexture, 0);
					webGL.bindTexture(normalsTexture, 1);
					webGL.bindTexture(ormTexture, 2);
					webGL.bindTexture(emissiveTexture, 3);
					webGL.bindTexture(teamColorTexture, 4);
					webGL.bindTexture(environmentMapTexture, 5);

					diffuseLayer.bind(shader);

					geoset.bindHd(shader, batch.skinningType, diffuseLayer.coordId);
					geoset.render();
	}
}
