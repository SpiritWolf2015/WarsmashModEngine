package com.etheller.warsmash.viewer5.handlers.w3x.environment;
import com.etheller.warsmash.viewer5.handlers.w3x.UberSplat;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Consumer;
import org.apache.commons.compress.utils.IOUtils;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.GL30;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.parsers.w3x.w3e.Corner;
import com.etheller.warsmash.parsers.w3x.w3e.War3MapW3e;
import com.etheller.warsmash.parsers.w3x.w3i.War3MapW3i;
import com.etheller.warsmash.parsers.w3x.wpm.War3MapWpm;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.util.ImageUtils;
import com.etheller.warsmash.util.AnyExtensionImage;
import com.etheller.warsmash.util.RenderMathUtils;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WorldEditStrings;
import com.etheller.warsmash.viewer5.Camera;
import com.etheller.warsmash.viewer5.PathSolver;
import com.etheller.warsmash.viewer5.RawOpenGLTextureResource;
import com.etheller.warsmash.viewer5.Texture;
import com.etheller.warsmash.viewer5.gl.DataTexture;
import com.etheller.warsmash.viewer5.gl.Extensions;
import com.etheller.warsmash.viewer5.gl.WebGL;
import com.etheller.warsmash.viewer5.handlers.w3x.DynamicShadowManager;
import com.etheller.warsmash.viewer5.handlers.w3x.SplatModel;
import com.etheller.warsmash.viewer5.handlers.w3x.SplatMover;
import com.etheller.warsmash.viewer5.handlers.w3x.Variations;
import com.etheller.warsmash.viewer5.handlers.w3x.W3xSceneLightManager;
import com.etheller.warsmash.viewer5.handlers.w3x.W3xShaders;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CFogMaskSettings;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CPlayerFogOfWar;

public class TerrainTerrainPart1 {
	public int height;
	public int width;
	public Element waterInfo;
	public String texturesExt;
	public DataSource dataSource;
	public Logger LOGGER;
	public WebGL webGL;
	public War3MapW3e w3eFile;
	public War3MapW3i w3iFile;
	public War3MapViewer viewer;
	public War3MapWpm terrainPathing;
	public final Terrain outer;
	public TerrainTerrainPart1(final Terrain outer, final int height, final int width) {
		this.outer = outer;
		this.viewer = viewer;
		this.terrainPathing = terrainPathing;

		this.w3iFile = w3iFile;

		this.w3eFile = w3eFile;

		this.LOGGER = LOGGER;
		this.webGL = webGL;

		this.waterInfo = waterInfo;
		this.texturesExt = texturesExt;
		this.dataSource = dataSource;

		this.height = height;
		this.width = width;

	}

	public void run() throws java.io.IOException {


		// prepare GPU data
		this.outer.groundHeights = new float[width * height];
		this.outer.groundCornerHeights = new float[width * height];
		this.outer.groundTextureList = new short[(width - 1) * (height - 1) * 4];
		this.outer.waterHeights = new float[width * height];
		this.outer.waterExistsData = new byte[width * height];

		this.outer.updateGroundTextures(new Rectangle(0, 0, width - 1, height - 1));
		for (int i = 0; i < width; i++) {
			for (int j = 0; j < height; j++) {
				this.outer.groundCornerHeights[(j * width) + i] = this.outer.corners[i][j].computeFinalGroundHeight();
				this.outer.waterExistsData[(j * width) + i] = (byte) this.outer.corners[i][j].getWater();
				this.outer.groundHeights[(j * width) + i] = this.outer.corners[i][j].getGroundHeight();
				this.outer.waterHeights[(j * width) + i] = this.outer.corners[i][j].getWaterHeight();
			}
		}

		final GL30 gl = Gdx.gl30;
		// Ground
		this.outer.groundTextureData = gl.glGenTexture();
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.outer.groundTextureData);
		gl.glTexImage2D(GL30.GL_TEXTURE_2D, 0, GL30.GL_RGBA16UI, width - 1, height - 1, 0, GL30.GL_RGBA_INTEGER,
				GL30.GL_UNSIGNED_SHORT, RenderMathUtils.wrapShort(this.outer.groundTextureList));
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MAG_FILTER, GL30.GL_NEAREST);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MIN_FILTER, GL30.GL_NEAREST);

		this.outer.groundHeight = gl.glGenTexture();
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.outer.groundHeight);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MAG_FILTER, GL30.GL_LINEAR);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MIN_FILTER, GL30.GL_LINEAR);

		gl.glTexImage2D(GL30.GL_TEXTURE_2D, 0, GL30.GL_R16F, width, height, 0, GL30.GL_RED, GL30.GL_FLOAT,
				RenderMathUtils.wrap(this.outer.groundHeights));
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_WRAP_S, GL30.GL_CLAMP_TO_EDGE);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_WRAP_T, GL30.GL_CLAMP_TO_EDGE);

		this.outer.groundCornerHeight = gl.glGenTexture();
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.outer.groundCornerHeight);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MAG_FILTER, GL30.GL_NEAREST);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MIN_FILTER, GL30.GL_NEAREST);

		gl.glTexImage2D(GL30.GL_TEXTURE_2D, 0, GL30.GL_R16F, width, height, 0, GL30.GL_RED, GL30.GL_FLOAT,
				RenderMathUtils.wrap(this.outer.groundCornerHeights));
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_WRAP_S, GL30.GL_CLAMP_TO_EDGE);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_WRAP_T, GL30.GL_CLAMP_TO_EDGE);

		this.outer.groundCornerHeightLinear = gl.glGenTexture();
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.outer.groundCornerHeightLinear);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MAG_FILTER, GL30.GL_LINEAR);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MIN_FILTER, GL30.GL_LINEAR);

		gl.glTexImage2D(GL30.GL_TEXTURE_2D, 0, GL30.GL_R16F, width, height, 0, GL30.GL_RED, GL30.GL_FLOAT,
				RenderMathUtils.wrap(this.outer.groundCornerHeights));
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_WRAP_S, GL30.GL_CLAMP_TO_EDGE);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_WRAP_T, GL30.GL_CLAMP_TO_EDGE);

		// Cliff
		this.outer.cliffTextureArray = gl.glGenTexture();
		gl.glBindTexture(GL30.GL_TEXTURE_2D_ARRAY, this.outer.cliffTextureArray);
		gl.glTexImage3D(GL30.GL_TEXTURE_2D_ARRAY, 0, GL30.GL_RGBA8, this.outer.cliffTexturesSize, this.outer.cliffTexturesSize,
				this.outer.cliffTextures.size(), 0, GL30.GL_RGBA, GL30.GL_UNSIGNED_BYTE, null);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D_ARRAY, GL30.GL_TEXTURE_MIN_FILTER, GL30.GL_LINEAR_MIPMAP_LINEAR);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D_ARRAY, GL30.GL_TEXTURE_BASE_LEVEL, 0);

		int sub = 0;
		for (final UnloadedTexture i : this.outer.cliffTextures) {
			gl.glTexSubImage3D(GL30.GL_TEXTURE_2D_ARRAY, 0, 0, 0, sub, i.width, i.height, 1, GL30.GL_RGBA,
					GL30.GL_UNSIGNED_BYTE, i.data);
			sub += 1;
		}
		gl.glGenerateMipmap(GL30.GL_TEXTURE_2D_ARRAY);

		// Water
		this.outer.waterHeight = gl.glGenTexture();
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.outer.waterHeight);
		gl.glTexImage2D(GL30.GL_TEXTURE_2D, 0, GL30.GL_R16F, width, height, 0, GL30.GL_RED, GL30.GL_FLOAT,
				RenderMathUtils.wrap(this.outer.waterHeights));
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MAG_FILTER, GL30.GL_NEAREST);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MIN_FILTER, GL30.GL_NEAREST);

		this.outer.waterExists = gl.glGenTexture();
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.outer.waterExists);
		gl.glPixelStorei(GL30.GL_UNPACK_ALIGNMENT, 1);
		gl.glTexImage2D(GL30.GL_TEXTURE_2D, 0, GL30.GL_R8, width, height, 0, GL30.GL_RED, GL30.GL_UNSIGNED_BYTE,
				RenderMathUtils.wrap(this.outer.waterExistsData));
		gl.glPixelStorei(GL30.GL_UNPACK_ALIGNMENT, 4);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MAG_FILTER, GL30.GL_NEAREST);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MIN_FILTER, GL30.GL_NEAREST);

		// Water textures
		this.outer.waterTextureArray = gl.glGenTexture();
		gl.glBindTexture(GL30.GL_TEXTURE_2D_ARRAY, this.outer.waterTextureArray);

		if (waterInfo != null) {
			final String fileName = waterInfo.getField("texFile");
			final List<BufferedImage> waterTextures = new ArrayList<>();
			boolean anyWaterTextureNeedsSRGB = false;
			int waterImageDimension = 128;
			for (int i = 0; i < this.outer.waterTextureCount; i++) {
				final AnyExtensionImage imageInfo = ImageUtils.getAnyExtensionImageFixRGB(dataSource,
						fileName + (i < 10 ? "0" : "") + Integer.toString(i) + texturesExt, "water texture");
				final BufferedImage image = imageInfo.getImageData();
				if ((image.getWidth() != 128) || (image.getHeight() != 128)) {
					LOGGER.error(
							"Odd water texture size detected of " + image.getWidth() + " x " + image.getHeight());
					waterImageDimension = image.getWidth();
				}
				anyWaterTextureNeedsSRGB |= imageInfo.isNeedsSRGBFix();
				waterTextures.add(image);
			}
			gl.glTexImage3D(GL30.GL_TEXTURE_2D_ARRAY, 0,
					anyWaterTextureNeedsSRGB ? GL30.GL_SRGB8_ALPHA8 : GL30.GL_RGBA8, waterImageDimension,
					waterImageDimension, this.outer.waterTextureCount, 0, GL30.GL_RGBA, GL30.GL_UNSIGNED_BYTE, null);
			gl.glTexParameteri(GL30.GL_TEXTURE_2D_ARRAY, GL30.GL_TEXTURE_WRAP_S, GL30.GL_CLAMP_TO_EDGE);
			gl.glTexParameteri(GL30.GL_TEXTURE_2D_ARRAY, GL30.GL_TEXTURE_WRAP_T, GL30.GL_CLAMP_TO_EDGE);
			gl.glTexParameteri(GL30.GL_TEXTURE_2D_ARRAY, GL30.GL_TEXTURE_BASE_LEVEL, 0);

			for (int i = 0; i < waterTextures.size(); i++) {
				final BufferedImage image = waterTextures.get(i);
				gl.glTexSubImage3D(GL30.GL_TEXTURE_2D_ARRAY, 0, 0, 0, i, image.getWidth(), image.getHeight(), 1,
						GL30.GL_RGBA, GL30.GL_UNSIGNED_BYTE, ImageUtils.getTextureBuffer(image));
			}
		}

		gl.glGenerateMipmap(GL30.GL_TEXTURE_2D_ARRAY);

		this.outer.updateGroundHeights(new Rectangle(0, 0, width - 1, height - 1));

		this.outer.groundShader = webGL.createShaderProgram(TerrainShadersTerrain.vert(), TerrainShadersTerrain.frag);
		this.outer.cliffShader = webGL.createShaderProgram(Cliffs.vert(), Cliffs.frag);
		this.outer.waterShader = webGL.createShaderProgram(Water.vert(), Water.frag);

		this.outer.uberSplatShader = webGL.createShaderProgram(UberSplat.vert(), UberSplat.frag);

		// TODO collision bodies (?)

		this.outer.centerOffset = w3eFile.getCenterOffset();
		this.outer.uberSplatModels = new LinkedHashMap<>();
		this.outer.uberSplatModelsList = new ArrayList<>();
		this.outer.defaultCameraBounds = w3iFile.getCameraBounds();
		this.outer.mapBounds = w3iFile.getCameraBoundsComplements();
		this.outer.shaderMapBounds = new float[] { (this.outer.mapBounds[0] * 128.0f) + this.outer.centerOffset[0],
				(this.outer.mapBounds[2] * 128.0f) + this.outer.centerOffset[1],
				((this.outer.columns - this.outer.mapBounds[1] - 1) * 128.0f) + this.outer.centerOffset[0],
				((this.outer.rows - this.outer.mapBounds[3] - 1) * 128.0f) + this.outer.centerOffset[1] };
		this.outer.shaderMapBoundsRectangle = new Rectangle(this.outer.shaderMapBounds[0], this.outer.shaderMapBounds[1],
				this.outer.shaderMapBounds[2] - this.outer.shaderMapBounds[0], this.outer.shaderMapBounds[3] - this.outer.shaderMapBounds[1]);
		this.outer.mapSize = w3eFile.getMapSize();
		this.outer.entireMapRectangle = new Rectangle(this.outer.centerOffset[0], this.outer.centerOffset[1],
				(this.outer.mapSize[0] * 128f) - 128, (this.outer.mapSize[1] * 128f) - 128);
		this.outer.softwareGroundMesh = new SoftwareGroundMesh(this.outer.groundHeights, this.outer.groundCornerHeights,
				this.outer.centerOffset, width, height);
		this.outer.softwareWaterAndGroundMesh = new SoftwareWaterAndGroundMesh(this.outer.waterHeightOffset,
				this.outer.groundCornerHeights, this.outer.waterHeights, this.outer.waterExistsData, this.outer.centerOffset, width, height);

		this.outer.testArrayBuffer = gl.glGenBuffer();
		gl.glBindBuffer(GL30.GL_ARRAY_BUFFER, this.outer.testArrayBuffer);
		gl.glBufferData(GL30.GL_ARRAY_BUFFER, this.outer.softwareGroundMesh.vertices.length,
				RenderMathUtils.wrap(this.outer.softwareGroundMesh.vertices), GL30.GL_STATIC_DRAW);

		this.outer.testElementBuffer = gl.glGenBuffer();
//		gl.glBindBuffer(GL30.GL_ELEMENT_ARRAY_BUFFER, this.outer.testElementBuffer);
//		gl.glBufferData(GL30.GL_ELEMENT_ARRAY_BUFFER, this.outer.softwareGroundMesh.indices.length,
//				RenderMathUtils.wrap(this.outer.softwareGroundMesh.indices), GL30.GL_STATIC_DRAW);

		this.outer.waveBuilder = new WaveBuilder(this.outer.mapSize, this.outer.waterTable, viewer, this.outer.corners, this.outer.centerOffset,
				this.outer.waterHeightOffset, w3eFile, w3iFile);
		this.outer.pathingGrid = new PathingGrid(terrainPathing, this.outer.centerOffset);
	}
}
