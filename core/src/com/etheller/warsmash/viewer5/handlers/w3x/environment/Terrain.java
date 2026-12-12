package com.etheller.warsmash.viewer5.handlers.w3x.environment;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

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
import com.etheller.warsmash.util.AnyExtensionImage;
import com.etheller.warsmash.util.ImageUtils;
import com.etheller.warsmash.util.RenderMathUtils;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WorldEditStrings;
import com.etheller.warsmash.viewer5.Camera;
import com.etheller.warsmash.viewer5.PathSolver;
import com.etheller.warsmash.viewer5.RawOpenGLTextureResource;
import com.etheller.warsmash.viewer5.Texture;
import com.etheller.warsmash.viewer5.TexturePathResolver;
import com.etheller.warsmash.viewer5.gl.DataTexture;
import com.etheller.warsmash.viewer5.gl.Extensions;
import com.etheller.warsmash.viewer5.gl.WebGL;
import com.etheller.warsmash.viewer5.handlers.w3x.DynamicShadowManager;
import com.etheller.warsmash.viewer5.handlers.w3x.SplatModel;
import com.etheller.warsmash.viewer5.handlers.w3x.SplatMover;
import com.etheller.warsmash.viewer5.handlers.w3x.Variations;
import com.etheller.warsmash.viewer5.handlers.w3x.W3xSceneLightManager;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CFogMaskSettings;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CPlayerFogOfWar;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Terrain {
	private static final Logger LOGGER = LogManager.getLogger(Terrain.class);

	public static final float CELL_SIZE = 128f;
	private static final String[] COLOR_TAGS = { "R", "G", "B", "A" };
	private static final float[] SIZE_HEAP = new float[2];
	private static final Vector3 NORMAL_HEAP1 = new com.badlogic.gdx.math.Vector3();
	private static final Vector3 NORMAL_HEAP2 = new com.badlogic.gdx.math.Vector3();
	private static final float[] FOUR_COMPONENT_HEAP = new float[4];
	private static final Matrix4 TEMP_MATRIX = new com.badlogic.gdx.math.Matrix4();
	public static boolean WIREFRAME_TERRAIN = false;
	// WC3 中他们没有完成高度 3 斜坡的开发
	// 其中部分斜坡有一些模型，但总体都很糟糕
	// 巫术。启用该设置应配合
	// 为 WC3 中不存在的高级斜坡用例创建新美术资源。
	private static final boolean DISALLOW_HEIGHT_3_RAMPS = true;

	public ShaderProgram groundShader;
	public ShaderProgram waterShader;
	public ShaderProgram cliffShader;
	public float waterIndex;
	public float waterIncreasePerFrame;
	public float waterHeightOffset;

	//
	public List<GroundTexture> groundTextures = new ArrayList<>();
	public List<UnloadedTexture> cliffTextures = new ArrayList<>();
	public RenderCorner[][] corners;
	public int columns;
	public int rows;
	public int blightTextureIndex = -1;
	public float[] maxDeepColor = new float[4];
	public float[] minDeepColor = new float[4];
	public float[] maxShallowColor = new float[4];
	public float[] minShallowColor = new float[4];
	public float[] maxDeepColorApplied = new float[4];
	public float[] minDeepColorApplied = new float[4];
	public float[] maxShallowColorApplied = new float[4];
	public float[] minShallowColorApplied = new float[4];

	private final DataTable terrainTable;
	private final DataTable cliffTable;
	final DataTable waterTable;
	final int waterTextureCount;
	int cliffTexturesSize;
	private final List<CliffMesh> cliffMeshes = new ArrayList<>();
	private final Map<String, Integer> pathToCliff = new HashMap<>();
	private final Map<String, Integer> groundTextureToId = new HashMap<>();
	private final List<Integer> cliffToGroundTexture = new ArrayList<>();
	private final List<IVec3> cliffs = new ArrayList<>();
	private final DataSource dataSource;
	float[] groundHeights;
	float[] groundCornerHeights;
	short[] groundTextureList;
	float[] waterHeights;
	byte[] waterExistsData;

	int groundTextureData = -1;
	int groundHeight;
	int groundCornerHeight;
	int groundCornerHeightLinear;
	int cliffTextureArray;
	int waterHeight;
	int waterExists;
	int waterTextureArray;
	private final Camera camera;
	private final War3MapViewer viewer;
	public float[] centerOffset;
	private final WebGL webGL;
	ShaderProgram uberSplatShader;
	public final DataTable uberSplatTable;

	Map<String, SplatModel> uberSplatModels;
	List<SplatModel> uberSplatModelsList;
	private int shadowMap;
	private int fogOfWarMap;
	public final Map<String, Splat> splats = new HashMap<>();
	public final Map<String, List<float[]>> shadows = new HashMap<>();
	public final Map<String, Texture> shadowTextures = new HashMap<>();
	int[] mapBounds;
	float[] shaderMapBounds;
	int[] mapSize;
	public SoftwareGroundMesh softwareGroundMesh;
	public SoftwareWaterAndGroundMesh softwareWaterAndGroundMesh;
	int testArrayBuffer;
	int testElementBuffer;
	private boolean initShadowsFinished = false;
	private byte[] staticShadowData;
	private byte[] shadowData;
	private CPlayerFogOfWar fogOfWarData;
	private ByteBuffer visualFogData;

	public Terrain(final War3MapW3e w3eFile, final War3MapWpm terrainPathing, final War3MapW3i w3iFile,
			final WebGL webGL, final DataSource dataSource, final WorldEditStrings worldEditStrings,
			final War3MapViewer viewer, final DataTable worldEditData) throws IOException {
		this.webGL = webGL;
		this.viewer = viewer;
		this.camera = viewer.worldScene.camera;
		this.dataSource = dataSource;
		final String texturesExt = ".blp";
		final Corner[][] corners = w3eFile.getCorners();
		this.corners = new RenderCorner[corners[0].length][corners.length];
		for (int i = 0; i < corners.length; i++) {
			for (int j = 0; j < corners[i].length; j++) {
				this.corners[j][i] = new com.etheller.warsmash.viewer5.handlers.w3x.environment.RenderCorner(corners[i][j]);
			}
		}
		final int width = w3eFile.getMapSize()[0];
		final int height = w3eFile.getMapSize()[1];
		this.columns = width;
		this.rows = height;
		for (int i = 0; i < (width - 1); i++) {
			for (int j = 0; j < (height - 1); j++) {
				final RenderCorner bottomLeft = this.corners[i][j];
				final RenderCorner bottomRight = this.corners[i + 1][j];
				final RenderCorner topLeft = this.corners[i][j + 1];
				final RenderCorner topRight = this.corners[i + 1][j + 1];

				bottomLeft.cliff = (bottomLeft.getLayerHeight() != bottomRight.getLayerHeight())
						|| (bottomLeft.getLayerHeight() != topLeft.getLayerHeight())
						|| (bottomLeft.getLayerHeight() != topRight.getLayerHeight());
			}
		}

		this.terrainTable = new com.etheller.warsmash.units.DataTable(worldEditStrings);
		try (InputStream terrainSlkStream = dataSource.getResourceAsStream("TerrainArt\\Terrain.slk")) {
			this.terrainTable.readSLK(terrainSlkStream);
		}
		this.cliffTable = new com.etheller.warsmash.units.DataTable(worldEditStrings);
		try (InputStream cliffSlkStream = dataSource.getResourceAsStream("TerrainArt\\CliffTypes.slk")) {
			this.cliffTable.readSLK(cliffSlkStream);
		}
		this.waterTable = new com.etheller.warsmash.units.DataTable(worldEditStrings);
		try (InputStream waterSlkStream = dataSource.getResourceAsStream("TerrainArt\\Water.slk")) {
			this.waterTable.readSLK(waterSlkStream);
		}
		this.uberSplatTable = new com.etheller.warsmash.units.DataTable(worldEditStrings);
		try (InputStream uberSlkStream = dataSource.getResourceAsStream("Splats\\UberSplatData.slk")) {
			this.uberSplatTable.readSLK(uberSlkStream);
		}

		final char tileset = w3eFile.getTileset();
		final Element waterInfo = this.waterTable.get(tileset + "Sha");
		if (waterInfo != null) {
			this.waterHeightOffset = waterInfo.getFieldFloatValue("height");
			this.waterTextureCount = waterInfo.getFieldValue("numTex");
			this.waterIncreasePerFrame = waterInfo.getFieldValue("texRate");
		} else {
			this.waterHeightOffset = 0;
			this.waterTextureCount = 0;
			this.waterIncreasePerFrame = 0;
		}

		loadWaterColor(this.minShallowColor, "Smin", waterInfo);
		loadWaterColor(this.maxShallowColor, "Smax", waterInfo);
		loadWaterColor(this.minDeepColor, "Dmin", waterInfo);
		loadWaterColor(this.maxDeepColor, "Dmax", waterInfo);
		for (int i = 0; i < 3; i++) {
			if (this.minDeepColor[i] > this.maxDeepColor[i]) {
				this.maxDeepColor[i] = this.minDeepColor[i];
			}
		}
		setWaterBaseColor(1.0f, 1.0f, 1.0f, 1.0f);

		// 悬崖网格
		Map<String, Integer> cliffVars = Variations.CLIFF_VARS;
		for (final Map.Entry<String, Integer> cliffVar : cliffVars.entrySet()) {
			final Integer maxVariations = cliffVar.getValue();
			for (int variation = 0; variation <= maxVariations; variation++) {
				final String fileName = "Doodads\\Terrain\\Cliffs\\Cliffs" + cliffVar.getKey() + variation + ".mdx";
				this.cliffMeshes.add(new com.etheller.warsmash.viewer5.handlers.w3x.environment.CliffMesh(fileName, dataSource, Gdx.gl30));
				this.pathToCliff.put("Cliffs" + cliffVar.getKey() + variation, this.cliffMeshes.size() - 1);
			}
		}
		cliffVars = Variations.CITY_CLIFF_VARS;
		for (final Map.Entry<String, Integer> cliffVar : cliffVars.entrySet()) {
			final Integer maxVariations = cliffVar.getValue();
			for (int variation = 0; variation <= maxVariations; variation++) {
				final String fileName = "Doodads\\Terrain\\CityCliffs\\CityCliffs" + cliffVar.getKey() + variation
						+ ".mdx";
				this.cliffMeshes.add(new com.etheller.warsmash.viewer5.handlers.w3x.environment.CliffMesh(fileName, dataSource, Gdx.gl30));
				this.pathToCliff.put("CityCliffs" + cliffVar.getKey() + variation, this.cliffMeshes.size() - 1);
			}
		}

		// 地面纹理
		for (final War3ID groundTile : w3eFile.getGroundTiles()) {
			final Element terrainTileInfo = this.terrainTable.get(groundTile.asStringValue());
			if (terrainTileInfo == null) {
				throw new java.lang.RuntimeException("No terrain info for: " + groundTile.asStringValue());
			}
			final String dir = terrainTileInfo.getField("dir");
			final String file = terrainTileInfo.getField("file");
			this.groundTextures
					.add(new com.etheller.warsmash.viewer5.handlers.w3x.environment.GroundTexture(dir + "\\" + file + texturesExt, terrainTileInfo, dataSource, Gdx.gl30));
			this.groundTextureToId.put(groundTile.asStringValue(), this.groundTextures.size() - 1);
		}

		final Element tilesets = worldEditData.get("TileSets");

		this.blightTextureIndex = this.groundTextures.size();
		this.groundTextures
				.add(new com.etheller.warsmash.viewer5.handlers.w3x.environment.GroundTexture(tilesets.getField(Character.toString(tileset)).split(",")[1] + texturesExt, null,
						dataSource, Gdx.gl30));

		// 悬崖纹理
		for (final War3ID cliffTile : w3eFile.getCliffTiles()) {
			final Element cliffInfo = this.cliffTable.get(cliffTile.asStringValue());
			if (cliffInfo == null) {
				LOGGER.error("Missing cliff type: " + cliffTile.asStringValue());
				continue;
			}
			final String texDir = cliffInfo.getField("texDir");
			final String texFile = cliffInfo.getField("texFile");
			final AnyExtensionImage imageInfo = ImageUtils.getAnyExtensionImageFixRGB(dataSource,
					texDir + "\\" + texFile + texturesExt, "cliff texture");
			final BufferedImage image = imageInfo.getRGBCorrectImageData();
			this.cliffTextures
					.add(new com.etheller.warsmash.viewer5.handlers.w3x.environment.UnloadedTexture(image.getWidth(), image.getHeight(), ImageUtils.getTextureBuffer(image),
							cliffInfo.getField("cliffModelDir"), cliffInfo.getField("rampModelDir")));
			this.cliffTexturesSize = Math.max(this.cliffTexturesSize,
					this.cliffTextures.get(this.cliffTextures.size() - 1).width);
			this.cliffToGroundTexture.add(this.groundTextureToId.get(cliffInfo.getField("groundTile")));
		}

		updateCliffMeshes(new com.badlogic.gdx.math.Rectangle(0, 0, width - 1, height - 1));
		final TerrainTerrainPart1 terrainPart = new com.etheller.warsmash.viewer5.handlers.w3x.environment.TerrainTerrainPart1(this, height, width);
		terrainPart.webGL = webGL;
		terrainPart.dataSource = dataSource;
		terrainPart.viewer = viewer;
		terrainPart.terrainPathing = terrainPathing;
		terrainPart.w3eFile = w3eFile;
		terrainPart.w3iFile = w3iFile;
		terrainPart.LOGGER = LOGGER;
		terrainPart.waterInfo = waterInfo;
		terrainPart.texturesExt = texturesExt;
		terrainPart.run();
	}

	public void createWaves() {
		this.waveBuilder.createWaves(this);
	}

	void updateGroundHeights(final Rectangle area) {
		for (int j = (int) area.y; j < (area.y + area.height); j++) {
			for (int i = (int) area.x; i < (area.x + area.width); i++) {
				this.groundHeights[(j * this.columns) + i] = this.corners[i][j].getGroundHeight();

				float rampHeight = 0f;
				// 检查各配置中 bottom_left 是否为斜坡
				XLoop: for (int xOffset = -1; xOffset <= 0; xOffset++) {
					for (int yOffset = -1; yOffset <= 0; yOffset++) {
						if (((i + xOffset) >= 0) && ((i + xOffset) < (this.columns - 1)) && ((j + yOffset) >= 0)
								&& ((j + yOffset) < (this.rows - 1))) {
							final RenderCorner bottomLeft = this.corners[i + xOffset][j + yOffset];
							final RenderCorner bottomRight = this.corners[i + 1 + xOffset][j + yOffset];
							final RenderCorner topLeft = this.corners[i + xOffset][j + 1 + yOffset];
							final RenderCorner topRight = this.corners[i + 1 + xOffset][j + 1 + yOffset];

							final int base = Math.min(
									Math.min(bottomLeft.getLayerHeight(), bottomRight.getLayerHeight()),
									Math.min(topLeft.getLayerHeight(), topRight.getLayerHeight()));
							if (this.corners[i][j].getLayerHeight() != base) {
								continue;
							}

							if (isCornerRampEntrance(i + xOffset, j + yOffset)) {
								rampHeight = 0.5f;
								break XLoop;
							}
						}
					}
				}

				final RenderCorner corner = this.corners[i][j];
				final float newGroundCornerHeight = corner.computeFinalGroundHeight() + rampHeight;
				this.groundCornerHeights[(j * this.columns) + i] = newGroundCornerHeight;
				corner.depth = corner.getWater() != 0
						? (this.waterHeightOffset + corner.getWaterHeight()) - newGroundCornerHeight
						: 0;
			}
		}
		updateGroundHeights();
		updateCornerHeights();
	}

	void updateGroundHeights() {
		Gdx.gl30.glBindTexture(GL30.GL_TEXTURE_2D, this.groundHeight);
		Gdx.gl30.glTexSubImage2D(GL30.GL_TEXTURE_2D, 0, 0, 0, this.columns, this.rows, GL30.GL_RED, GL30.GL_FLOAT,
				RenderMathUtils.wrap(this.groundHeights));
	}

	private void updateCornerHeights() {
		FloatBuffer groundCornerHeightsWrapped = RenderMathUtils.wrap(this.groundCornerHeights);
		Gdx.gl30.glBindTexture(GL30.GL_TEXTURE_2D, this.groundCornerHeight);
		Gdx.gl30.glTexSubImage2D(GL30.GL_TEXTURE_2D, 0, 0, 0, this.columns, this.rows, GL30.GL_RED, GL30.GL_FLOAT,
				groundCornerHeightsWrapped);
		Gdx.gl30.glBindTexture(GL30.GL_TEXTURE_2D, this.groundCornerHeightLinear);
		Gdx.gl30.glTexSubImage2D(GL30.GL_TEXTURE_2D, 0, 0, 0, this.columns, this.rows, GL30.GL_RED, GL30.GL_FLOAT,
				groundCornerHeightsWrapped);
	}

	/**
	* calculateRamps() is copied from Riv whereas a lot of the rest of the terrain
	* was copied from HiveWE
	*/
	private void calculateRamps() {
		int columns = this.mapSize[0];
		int rows = this.mapSize[1];

		final String[] ramps = { "AAHL", "AALH", "ABHL", "AHLA", "ALHA", "ALHB", "BALH", "BHLA", "HAAL", "HBAL", "HLAA",
				("HLAB"), "LAAH", "LABH", "LHAA", "LHBA" };

		// Adjust terrain height inside ramps (set rampAdjust)
		for (int y = 1; y < (rows - 1); ++y) {
			for (int x = 1; x < (columns - 1); ++x) {
				final RenderCorner o = this.corners[x][y];
				if (!o.isRamp()) {
					continue;
				}
				final RenderCorner a = this.corners[x - 1][y - 1];
				final RenderCorner b = this.corners[x - 1][y];
				final RenderCorner c = this.corners[x - 1][y + 1];
				final RenderCorner d = this.corners[x][y + 1];
				final RenderCorner e = this.corners[x + 1][y + 1];
				final RenderCorner f = this.corners[x + 1][y];
				final RenderCorner g = this.corners[x + 1][y - 1];
				final RenderCorner h = this.corners[x][y - 1];
				final int base = o.getLayerHeight();
				if ((b.isRamp() && f.isRamp()) || (d.isRamp() && h.isRamp())) {
					float adjust = 0;
					if (b.isRamp() && f.isRamp()) {
						adjust = Math.max(adjust, ((b.getLayerHeight() + f.getLayerHeight()) / 2) - base);
					}
					if (d.isRamp() && h.isRamp()) {
						adjust = Math.max(adjust, ((d.getLayerHeight() + h.getLayerHeight()) / 2) - base);
					}
					if (a.isRamp() && e.isRamp()) {
						adjust = Math.max(adjust, (((a.getLayerHeight() + e.getLayerHeight()) / 2) - base) / 2);
					}
					if (c.isRamp() && g.isRamp()) {
						adjust = Math.max(adjust, (((c.getLayerHeight() + g.getLayerHeight()) / 2) - base) / 2);
					}
					o.rampAdjust = adjust;
				}
			}
		}
	}

	// / 待办：整理
	// / 函数有点乱
	// / 更新某区域的悬崖与斜坡网格
	private void updateCliffMeshes(final Rectangle area) throws IOException {
		// 移除区域内全部已有悬崖网格
		for (int i = this.cliffs.size(); i-- > 0;) {
			final IVec3 pos = this.cliffs.get(i);
			if (area.contains(pos.x, pos.y)) {
				this.cliffs.remove(i);
			}
		}

		for (int i = (int) area.getX(); i < (int) (area.getX() + area.getWidth()); i++) {
			for (int j = (int) area.getY(); j < (int) (area.getY() + area.getHeight()); j++) {
				this.corners[i][j].romp = false;
			}
		}

		final Rectangle adjusted = new com.badlogic.gdx.math.Rectangle(area.x - 2, area.y - 2, area.width + 4,
				area.height + 4);
		final Rectangle rampArea = new com.badlogic.gdx.math.Rectangle();
		Intersector.intersectRectangles(new com.badlogic.gdx.math.Rectangle(0, 0, this.columns, this.rows), adjusted,
				rampArea);

		// 加入新的悬崖网格
		final int xLimit = (int) ((rampArea.getX() + rampArea.getWidth()) - 1);
		for (int i = (int) rampArea.getX(); i < xLimit; i++) {
			final int yLimit = (int) ((rampArea.getY() + rampArea.getHeight()) - 1);
			for (int j = (int) rampArea.getY(); j < yLimit; j++) {
				final RenderCorner bottomLeft = this.corners[i][j];
				final RenderCorner bottomRight = this.corners[i + 1][j];
				final RenderCorner topLeft = this.corners[i][j + 1];
				final RenderCorner topRight = this.corners[i + 1][j + 1];

				if (bottomLeft.cliff && !bottomLeft.hideCliff) {
					final int base = Math.min(Math.min(bottomLeft.getLayerHeight(), bottomRight.getLayerHeight()),
							Math.min(topLeft.getLayerHeight(), topRight.getLayerHeight()));

					final boolean facingDown = (topLeft.getLayerHeight() >= bottomLeft.getLayerHeight())
							&& (topRight.getLayerHeight() >= bottomRight.getLayerHeight());
					final boolean facingLeft = (bottomRight.getLayerHeight() >= bottomLeft.getLayerHeight())
							&& (topRight.getLayerHeight() >= topLeft.getLayerHeight());

					int bottomLeftCliffTex = bottomLeft.getCliffTexture();
					if (bottomLeftCliffTex == 15) {
						boolean foundTexture = false;
						final int topLeftCliffTex = topLeft.getCliffTexture();
						if (topLeftCliffTex == 15) {
							final int topRightCliffTex = topRight.getCliffTexture();
							if (topRightCliffTex == 15) {
								final int bottomRightCliffTex = bottomRight.getCliffTexture();
								if (bottomRightCliffTex == 15) {
									bottomLeftCliffTex -= 14;
								} else {
									bottomLeftCliffTex = bottomRightCliffTex;
									foundTexture = true;
								}
							} else {
								bottomLeftCliffTex = topRightCliffTex;
								foundTexture = true;
							}
						} else {
							bottomLeftCliffTex = topLeftCliffTex;
							foundTexture = true;
						}
						if (foundTexture) {
							bottomLeft.setCliffTexture(bottomLeftCliffTex);
						}
					}
					if (!(facingDown && (j == 0)) && !(!facingDown && (j >= (this.rows - 2)))
							&& !(facingLeft && (i == 0)) && !(!facingLeft && (i >= (this.columns - 2)))) {
						final boolean verticalRamp = (bottomLeft.isRamp() != bottomRight.isRamp())
								&& (topLeft.isRamp() != topRight.isRamp());

						final boolean horizontalRamp = (bottomLeft.isRamp() != topLeft.isRamp())
								&& (bottomRight.isRamp() != topRight.isRamp());

						if (verticalRamp || horizontalRamp) {
							final boolean rampBlockedByCliff = (verticalRamp
									&& this.corners[i][j + (facingDown ? -1 : 1)].cliff)
									|| (horizontalRamp && this.corners[i + (facingLeft ? -1 : 1)][j].cliff);
							final int topLeftHeight = topLeft.getLayerHeight() - base;
							final int topRightHeight = topRight.getLayerHeight() - base;
							final int bottomRightHeight = bottomRight.getLayerHeight() - base;
							final int bottomLeftHeight = bottomLeft.getLayerHeight() - base;
							boolean invalidRamp = false;
							if (DISALLOW_HEIGHT_3_RAMPS) {
								if (rampBlockedByCliff) {
									invalidRamp = true;
								} else if (topLeftHeight > 1) {
									invalidRamp = true;
									topLeft.setRamp(0);
								} else if (topRightHeight > 1) {
									invalidRamp = true;
									topRight.setRamp(0);
								} else if (bottomRightHeight > 1) {
									invalidRamp = true;
									bottomRight.setRamp(0);
								} else if (bottomLeftHeight > 1) {
									invalidRamp = true;
									bottomLeft.setRamp(0);
								}
							}
							if (!invalidRamp) {
								String fileName = "" + getRampLetter(topLeftHeight, topLeft.isRamp())
										+ getRampLetter(topRightHeight, topRight.isRamp())
										+ getRampLetter(bottomRightHeight, bottomRight.isRamp())
										+ getRampLetter(bottomLeftHeight, bottomLeft.isRamp());

								final String rampModelDir = this.cliffTextures.get(bottomLeftCliffTex).rampModelDir;
								fileName = "Doodads\\Terrain\\" + rampModelDir + "\\" + rampModelDir + fileName
										+ "0.mdx";

								if (this.dataSource.has(fileName)) {
									if (!this.pathToCliff.containsKey(fileName)) {
										this.cliffMeshes.add(new com.etheller.warsmash.viewer5.handlers.w3x.environment.CliffMesh(fileName, this.dataSource, Gdx.gl30));
										this.pathToCliff.put(fileName, this.cliffMeshes.size() - 1);
									}

									for (int ji = this.cliffs.size(); ji-- > 0;) {
										final IVec3 pos = this.cliffs.get(ji);
										if ((pos.x == (i + ((horizontalRamp ? 1 : 0) * (facingLeft ? -1 : 0))))
												&& (pos.y == (j - ((verticalRamp ? 1 : 0) * (facingDown ? 1 : 0))))) {
											this.cliffs.remove(ji);
											break;
										}
									}

									this.cliffs.add(new com.etheller.warsmash.viewer5.handlers.w3x.environment.IVec3(i + ((horizontalRamp ? 1 : 0) * (facingLeft ? -1 : 0)),
											j - ((verticalRamp ? 1 : 0) * (facingDown ? 1 : 0)),
											this.pathToCliff.get(fileName)));
									bottomLeft.romp = true;
									bottomLeft.setCliffTexture(bottomLeftCliffTex);
									bottomRight.setCliffTexture(bottomLeftCliffTex);
									topLeft.setCliffTexture(bottomLeftCliffTex);
									topRight.setCliffTexture(bottomLeftCliffTex);
									this.corners[i + ((facingLeft ? -1 : 1) * (horizontalRamp ? 1 : 0))][j
											+ ((facingDown ? -1 : 1) * (verticalRamp ? 1 : 0))]
											.setCliffTexture(bottomLeftCliffTex);

									this.corners[i + ((facingLeft ? -1 : 1) * (horizontalRamp ? 1 : 0))][j
											+ ((facingDown ? -1 : 1) * (verticalRamp ? 1 : 0))].romp = true;

									continue;
								}
							}
						}
					}

					if (isCornerRampEntrance(i, j)) {
						continue;
					}

					// 斜坡在某些情况下会向右或向下移动 1 格，因此其
					// 区域在上方与左方各多一格。
					if (!area.contains(i, j)) {
						continue;
					}

					// 悬崖模型路径
					String fileName = "" + (char) (('A' + topLeft.getLayerHeight()) - base)
							+ (char) (('A' + topRight.getLayerHeight()) - base)
							+ (char) (('A' + bottomRight.getLayerHeight()) - base)
							+ (char) (('A' + bottomLeft.getLayerHeight()) - base);

					if ("AAAA".equals(fileName)) {
						continue;
					}

					// 钳制到最大变体数以内
					fileName = this.cliffTextures.get(bottomLeftCliffTex).cliffModelDir + fileName
							+ Variations.getCliffVariation(this.cliffTextures.get(bottomLeftCliffTex).cliffModelDir,
									fileName, bottomLeft.getCliffVariation());
					if (!this.pathToCliff.containsKey(fileName)) {
						throw new java.lang.IllegalArgumentException("No such pathToCliff entry: " + fileName);
					}
					this.cliffs.add(new com.etheller.warsmash.viewer5.handlers.w3x.environment.IVec3(i, j, this.pathToCliff.get(fileName)));
				}
			}
		}
		for (int i = (int) rampArea.getX(); i < xLimit; i++) {
			final int yLimit = (int) ((rampArea.getY() + rampArea.getHeight()) - 1);
			for (int j = (int) rampArea.getY(); j < yLimit; j++) {
				final RenderCorner bottomLeft = this.corners[i][j];
				if (bottomLeft.isRamp() && !bottomLeft.romp) {
					bottomLeft.hideCliff = false;
				}
			}
		}

	}

	public void logRomp(final int x, final int y) {
		LOGGER.info("romp: " + this.corners[x][y].romp);
		LOGGER.info("ramp: " + this.corners[x][y].isRamp());
		LOGGER.info("cliff: " + this.corners[x][y].cliff);
	}

	public void updateGroundTextures(final Rectangle area) {
		final Rectangle adjusted = new com.badlogic.gdx.math.Rectangle(area.x - 1, area.y - 1, area.width + 2,
				area.height + 2);
		final Rectangle updateArea = new com.badlogic.gdx.math.Rectangle();
		Intersector.intersectRectangles(new com.badlogic.gdx.math.Rectangle(0, 0, this.columns - 1, this.rows - 1),
				adjusted, updateArea);

		for (int j = (int) updateArea.getY(); j <= (int) ((updateArea.getY() + updateArea.getHeight()) - 1); j++) {
			for (int i = (int) updateArea.getX(); i <= (int) ((updateArea.getX() + updateArea.getWidth()) - 1); i++) {
				getTextureVariations(i, j, this.groundTextureList, ((j * (this.columns - 1)) + i) * 4);

				if (this.corners[i][j].cliff || this.corners[i][j].romp) {
					if (isCornerRampEntrance(i, j)) {
						continue;
					}
					this.groundTextureList[(((j * (this.columns - 1)) + i) * 4) + 3] |= 0b1000000000000000;
				}
			}
		}

		uploadGroundTexture();
	}

	public void removeTerrainCell(final int i, final int j) {
		this.groundTextureList[(((j * (this.columns - 1)) + i) * 4) + 3] |= 0b1000000000000000;
		this.corners[i][j].hideCliff = true;
		uploadGroundTexture();
		try {
			updateCliffMeshes(new com.badlogic.gdx.math.Rectangle(i - 1, j - 1, 1, 1)); // 待办：这样可行吗？
		}
		catch (final IOException e) {
			throw new java.lang.RuntimeException(e);
		}
	}

	public void removeTerrainCellWithoutFlush(final int i, final int j) {
		this.groundTextureList[(((j * (this.columns - 1)) + i) * 4) + 3] |= 0b1000000000000000;
		this.corners[i][j].hideCliff = true;
	}

	public void flushRemovedTerrainCells() {
		uploadGroundTexture();
		try {
			updateCliffMeshes(new com.badlogic.gdx.math.Rectangle(0, 0, this.columns - 1, this.rows - 1));
		}
		catch (final IOException e) {
			throw new java.lang.RuntimeException(e);
		}
	}

	private void uploadGroundTexture() {
		if (this.groundTextureData != -1) {
			Gdx.gl30.glBindTexture(GL30.GL_TEXTURE_2D, this.groundTextureData);
			Gdx.gl30.glTexSubImage2D(GL30.GL_TEXTURE_2D, 0, 0, 0, this.columns - 1, this.rows - 1, GL30.GL_RGBA_INTEGER,
					GL30.GL_UNSIGNED_SHORT, RenderMathUtils.wrapShort(this.groundTextureList));
		}
	}

	// / tilepoint 的 4 个地面纹理。前 5 位表示使用哪个纹理数组
	// / 后 5 位表示使用哪个子纹理
	private void getTextureVariations(final int x, final int y, final short[] out, final int outStartOffset) {
		final int bottomLeft = realTileTexture(x, y);
		final int bottomRight = realTileTexture(x + 1, y);
		final int topLeft = realTileTexture(x, y + 1);
		final int topRight = realTileTexture(x + 1, y + 1);

		final TreeSet<Integer> set = new TreeSet<>();
		set.add(bottomLeft);
		set.add(bottomRight);
		set.add(topLeft);
		set.add(topRight);
		Arrays.fill(out, outStartOffset, outStartOffset + 4, (short) 17);
		int component = outStartOffset + 1;

		final Iterator<Integer> iterator = set.iterator();
		iterator.hasNext();
		final short firstValue = iterator.next().shortValue();
		out[outStartOffset] = (short) (firstValue
				+ (getVariation(firstValue, this.corners[x][y].getGroundVariation()) << 5));

		int index;
		while (iterator.hasNext()) {
			index = 0;
			final int texture = iterator.next().intValue();
			index |= (bottomRight == texture ? 1 : 0) << 0;
			index |= (bottomLeft == texture ? 1 : 0) << 1;
			index |= (topRight == texture ? 1 : 0) << 2;
			index |= (topLeft == texture ? 1 : 0) << 3;

			out[component++] = (short) (texture + (index << 5));
		}
	}

	private int realTileTexture(final int x, final int y) {
		ILoop: for (int i = -1; i < 1; i++) {
			for (int j = -1; j < 1; j++) {
				if (((x + i) >= 0) && ((x + i) < this.columns) && ((y + j) >= 0) && ((y + j) < this.rows)) {
					if (this.corners[x + i][y + j].cliff) {
						if (((x + i) < (this.columns - 1)) && ((y + j) < (this.rows - 1))) {
							final RenderCorner bottomLeft = this.corners[x + i][y + j];
							final RenderCorner bottomRight = this.corners[x + i + 1][y + j];
							final RenderCorner topLeft = this.corners[x + i][y + j + 1];
							final RenderCorner topRight = this.corners[x + i + 1][y + j + 1];

							if (bottomLeft.isRamp() && topLeft.isRamp() && bottomRight.isRamp() && topRight.isRamp()
									&& !bottomLeft.romp && !bottomRight.romp && !topLeft.romp && !topRight.romp) {
								break ILoop;
							}
						}
					}
					if (this.corners[x + i][y + j].romp || this.corners[x + i][y + j].cliff) {
						int texture = this.corners[x + i][y + j].getCliffTexture();
						// 数字 15 似乎有某种含义
						if (texture == 15) {
							texture -= 14;
						}

						return this.cliffToGroundTexture.get(texture);
					}
				}
			}
		}

		if (this.corners[x][y].getBlight() != 0) {
			return this.blightTextureIndex;
		}

		return this.corners[x][y].getGroundTexture();
	}

	private boolean isCornerRampEntrance(final int x, final int y) {
		if ((x == this.columns) || (y == this.rows)) {
			return false;
		}

		final RenderCorner bottomLeft = this.corners[x][y];
		final RenderCorner bottomRight = this.corners[x + 1][y];
		final RenderCorner topLeft = this.corners[x][y + 1];
		final RenderCorner topRight = this.corners[x + 1][y + 1];

		return bottomLeft.isRamp() && topLeft.isRamp() && bottomRight.isRamp() && topRight.isRamp()
				&& !((bottomLeft.getLayerHeight() == topRight.getLayerHeight())
						&& (topLeft.getLayerHeight() == bottomRight.getLayerHeight()));
	}

	private static void loadWaterColor(final float[] out, final String prefix, final Element waterInfo) {
		for (int i = 0; i < COLOR_TAGS.length; i++) {
			final String colorTag = COLOR_TAGS[i];
			out[i] = waterInfo == null ? 0.0f : waterInfo.getFieldFloatValue(prefix + "_" + colorTag) / 255f;
		}
	}

	public short getVariation(final int groundTexture, final int variation) {
		final GroundTexture texture = this.groundTextures.get(groundTexture);

		// Extended ?
		if (texture.extended) {
			if (variation <= 15) {
				return (short) (16 + variation);
			} else if (variation == 16) {
				return 15;
			} else {
				return 0;
			}
		} else {
			if (variation == 0) {
				return 0;
			} else {
				return 15;
			}
		}
	}

	public void update(final float deltaTime) {
		this.waterIndex += this.waterIncreasePerFrame * deltaTime;

		if (this.waterIndex >= this.waterTextureCount) {
			this.waterIndex = 0;
		}
	}

	public void renderGround(final DynamicShadowManager dynamicShadowManager) {
		// 渲染地块
		this.webGL.useShaderProgram(this.groundShader);

		final GL30 gl = Gdx.gl30;
		gl.glEnable(GL20.GL_CULL_FACE);
		gl.glDisable(GL30.GL_BLEND);
		gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
		gl.glEnable(GL20.GL_DEPTH_TEST);
		gl.glDepthMask(true);

		gl.glUniformMatrix4fv(this.groundShader.getUniformLocation("MVP"), 1, false,
				this.camera.viewProjectionMatrix.val, 0);
		gl.glUniform1i(this.groundShader.getUniformLocation("show_pathing_map"), this.viewer.renderPathing);
		gl.glUniform1i(this.groundShader.getUniformLocation("show_lighting"), this.viewer.renderLighting);
		gl.glUniform1i(this.groundShader.getUniformLocation("height_texture"), 0);
		gl.glUniform1i(this.groundShader.getUniformLocation("height_cliff_texture"), 1);
		gl.glUniform1i(this.groundShader.getUniformLocation("terrain_texture_list"), 2);
		gl.glUniform1i(this.groundShader.getUniformLocation("shadowMap"), 20);
		gl.glUniform1f(this.groundShader.getUniformLocation("centerOffsetX"), this.centerOffset[0]);
		gl.glUniform1f(this.groundShader.getUniformLocation("centerOffsetY"), this.centerOffset[1]);

		final W3xSceneLightManager lightManager = (W3xSceneLightManager) this.viewer.worldScene.getLightManager();
		final DataTexture unitLightsTexture = lightManager.getTerrainLightsTexture();

		unitLightsTexture.bind(21);
		gl.glUniform1i(this.groundShader.getUniformLocation("lightTexture"), 21);
		gl.glUniform1f(this.groundShader.getUniformLocation("lightCount"), lightManager.getTerrainLightCount());
		gl.glUniform1f(this.groundShader.getUniformLocation("lightTextureHeight"), unitLightsTexture.getHeight());
		this.groundShader.setUniformf("u_fogColor", this.viewer.worldScene.fogSettings.color);
		this.groundShader.setUniformf("u_fogParams", this.viewer.worldScene.fogSettings.style.ordinal(),
				this.viewer.worldScene.fogSettings.start, this.viewer.worldScene.fogSettings.end,
				this.viewer.worldScene.fogSettings.density);

		gl.glUniformMatrix4fv(this.groundShader.getUniformLocation("DepthBiasMVP"), 1, false,
				dynamicShadowManager.getDepthBiasMVP().val, 0);

		gl.glUniform1i(this.groundShader.getUniformLocation("cliff_textures"), 0);
		gl.glActiveTexture(GL30.GL_TEXTURE0);
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.groundHeight);

		gl.glActiveTexture(GL30.GL_TEXTURE1);
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.groundCornerHeight);

		gl.glUniform1i(this.groundShader.getUniformLocation("pathing_map_static"), 2);
		gl.glActiveTexture(GL30.GL_TEXTURE2);
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.groundTextureData);

		gl.glUniform1i(this.groundShader.getUniformLocation("sample0"), 3);
		gl.glUniform1i(this.groundShader.getUniformLocation("sample1"), 4);
		gl.glUniform1i(this.groundShader.getUniformLocation("sample2"), 5);
		gl.glUniform1i(this.groundShader.getUniformLocation("sample3"), 6);
		gl.glUniform1i(this.groundShader.getUniformLocation("sample4"), 7);
		gl.glUniform1i(this.groundShader.getUniformLocation("sample5"), 8);
		gl.glUniform1i(this.groundShader.getUniformLocation("sample6"), 9);
		gl.glUniform1i(this.groundShader.getUniformLocation("sample7"), 10);
		gl.glUniform1i(this.groundShader.getUniformLocation("sample8"), 11);
		gl.glUniform1i(this.groundShader.getUniformLocation("sample9"), 12);
		gl.glUniform1i(this.groundShader.getUniformLocation("sample10"), 13);
		gl.glUniform1i(this.groundShader.getUniformLocation("sample11"), 14);
		gl.glUniform1i(this.groundShader.getUniformLocation("sample12"), 15);
		gl.glUniform1i(this.groundShader.getUniformLocation("sample13"), 16);
		gl.glUniform1i(this.groundShader.getUniformLocation("sample14"), 17);
		gl.glUniform1i(this.groundShader.getUniformLocation("sample15"), 18);
		gl.glUniform1i(this.groundShader.getUniformLocation("sample16"), 19);
		gl.glUniform1i(this.groundShader.getUniformLocation("shadowMap"), 20);
		gl.glUniform1i(this.groundShader.getUniformLocation("fogOfWarMap"), 22);
		for (int i = 0; i < this.groundTextures.size(); i++) {
			gl.glActiveTexture(GL30.GL_TEXTURE3 + i);
			gl.glBindTexture(GL30.GL_TEXTURE_2D_ARRAY, this.groundTextures.get(i).id);
		}

//		gl.glActiveTexture(GL30.GL_TEXTURE20, /*pathingMap.getTextureStatic()*/);
//		gl.glActiveTexture(GL30.GL_TEXTURE21, /*pathingMap.getTextureDynamic()*/);
		gl.glActiveTexture(GL30.GL_TEXTURE20);
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.shadowMap);

		gl.glActiveTexture(GL30.GL_TEXTURE22);
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.fogOfWarMap);

//		gl.glEnableVertexAttribArray(0);
		gl.glBindBuffer(GL30.GL_ARRAY_BUFFER, Shapes.INSTANCE.vertexBuffer);
		gl.glVertexAttribPointer(this.groundShader.getAttributeLocation("vPosition"), 2, GL30.GL_FLOAT, false, 0, 0);

		gl.glBindBuffer(GL30.GL_ELEMENT_ARRAY_BUFFER, Shapes.INSTANCE.indexBuffer);
		if (WIREFRAME_TERRAIN) {
			Extensions.wireframeExtension.glPolygonMode(GL20.GL_FRONT_AND_BACK, Extensions.GL_LINE);
		}
		gl.glDrawElementsInstanced(GL30.GL_TRIANGLES, Shapes.INSTANCE.quadIndices.length * 3, GL30.GL_UNSIGNED_INT, 0,
				(this.columns - 1) * (this.rows - 1));
		if (WIREFRAME_TERRAIN) {
			Extensions.wireframeExtension.glPolygonMode(GL20.GL_FRONT_AND_BACK, Extensions.GL_FILL);
		}

//		gl.glDisableVertexAttribArray(0);
		gl.glEnable(GL30.GL_BLEND);

	}

	public void renderUberSplats(final boolean onTopLayer) {
		final GL30 gl = Gdx.gl30;
		final WebGL webGL = this.webGL;
		ShaderProgram shader = this.uberSplatShader;

		gl.glDepthMask(false);
		gl.glEnable(GL30.GL_BLEND);
		gl.glBlendFunc(GL30.GL_SRC_ALPHA, GL30.GL_ONE_MINUS_SRC_ALPHA);
		gl.glBlendEquation(GL30.GL_FUNC_ADD);

		webGL.useShaderProgram(this.uberSplatShader);

		shader.setUniformMatrix("u_mvp", this.camera.viewProjectionMatrix);
		shader.setUniformi("u_heightMap", 0);
		SIZE_HEAP[0] = this.columns - 1;
		SIZE_HEAP[1] = this.rows - 1;
		shader.setUniform2fv("u_size", SIZE_HEAP, 0, 2);
		SIZE_HEAP[0] = 1 / (float) this.columns;
		SIZE_HEAP[1] = 1 / (float) this.rows;
		shader.setUniform2fv("u_pixel", SIZE_HEAP, 0, 2);
		shader.setUniform2fv("u_centerOffset", this.centerOffset, 0, 2);
		shader.setUniformi("u_texture", 1);
		shader.setUniformi("u_shadowMap", 2);
		shader.setUniformi("u_waterHeightsMap", 3);
		shader.setUniformi("u_fogOfWarMap", 4);
		shader.setUniformf("u_waterHeightOffset", this.waterHeightOffset);

		gl.glActiveTexture(GL30.GL_TEXTURE0);
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.groundCornerHeightLinear);

		gl.glActiveTexture(GL30.GL_TEXTURE2);
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.shadowMap);

		gl.glActiveTexture(GL30.GL_TEXTURE3);
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.waterHeight);

		gl.glActiveTexture(GL30.GL_TEXTURE4);
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.fogOfWarMap);

		final W3xSceneLightManager lightManager = (W3xSceneLightManager) this.viewer.worldScene.getLightManager();
		final DataTexture terrainLightsTexture = lightManager.getTerrainLightsTexture();

		terrainLightsTexture.bind(21);
		gl.glUniform1i(shader.getUniformLocation("u_lightTexture"), 21);
		gl.glUniform1f(shader.getUniformLocation("u_lightCount"), lightManager.getTerrainLightCount());
		gl.glUniform1f(shader.getUniformLocation("u_lightTextureHeight"), terrainLightsTexture.getHeight());
		shader.setUniformf("u_fogColor", this.viewer.worldScene.fogSettings.color);
		shader.setUniformf("u_fogParams", this.viewer.worldScene.fogSettings.style.ordinal(),
				this.viewer.worldScene.fogSettings.start, this.viewer.worldScene.fogSettings.end,
				this.viewer.worldScene.fogSettings.density);

		// 渲染悬崖
		for (SplatModel splat : this.uberSplatModelsList) {
			if (splat.isHighPriority() == onTopLayer) {
				splat.render(gl, shader);
			}
		}
	}

	public void renderWater() {
		// 渲染水面
		this.webGL.useShaderProgram(this.waterShader);

		final GL30 gl = Gdx.gl30;
		gl.glDepthMask(false);
		gl.glEnable(GL30.GL_CULL_FACE);
		gl.glEnable(GL30.GL_BLEND);
		gl.glBlendFunc(GL30.GL_SRC_ALPHA, GL30.GL_ONE_MINUS_SRC_ALPHA);

		this.waterShader.setUniformMatrix4fv("MVP", this.camera.viewProjectionMatrix.val, 0, 16);
		this.waterShader.setUniform4fv("shallow_color_min", this.minShallowColorApplied, 0, 4);
		this.waterShader.setUniform4fv("shallow_color_max", this.maxShallowColorApplied, 0, 4);
		this.waterShader.setUniform4fv("deep_color_min", this.minDeepColorApplied, 0, 4);
		this.waterShader.setUniform4fv("deep_color_max", this.maxDeepColorApplied, 0, 4);
		this.waterShader.setUniformf("water_offset", this.waterHeightOffset);
		this.waterShader.setUniformi("current_texture", (int) this.waterIndex);
		this.waterShader.setUniformf("centerOffsetX", this.centerOffset[0]);
		this.waterShader.setUniformf("centerOffsetY", this.centerOffset[1]);
		this.waterShader.setUniform4fv("mapBounds", this.shaderMapBounds, 0, 4);

		final W3xSceneLightManager lightManager = (W3xSceneLightManager) this.viewer.worldScene.getLightManager();
		final DataTexture terrainLightsTexture = lightManager.getTerrainLightsTexture();

		terrainLightsTexture.bind(3);
		this.waterShader.setUniformi("lightTexture", 3);
		this.waterShader.setUniformf("lightCount", lightManager.getTerrainLightCount());
		this.waterShader.setUniformf("lightTextureHeight", terrainLightsTexture.getHeight());
		this.waterShader.setUniformf("u_fogColor", this.viewer.worldScene.fogSettings.color);
		this.waterShader.setUniformf("u_fogParams", this.viewer.worldScene.fogSettings.style.ordinal(),
				this.viewer.worldScene.fogSettings.start, this.viewer.worldScene.fogSettings.end,
				this.viewer.worldScene.fogSettings.density);

		this.waterShader.setUniformi("water_height_texture", 0);
		this.waterShader.setUniformi("ground_height_texture", 1);
		this.waterShader.setUniformi("water_exists_texture", 2);
		this.waterShader.setUniformi("water_textures", 4);
		this.waterShader.setUniformi("fogOfWarMap", 5);
		gl.glActiveTexture(GL30.GL_TEXTURE0);
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.waterHeight);
		gl.glActiveTexture(GL30.GL_TEXTURE1);
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.groundCornerHeight);
		gl.glActiveTexture(GL30.GL_TEXTURE2);
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.waterExists);
		gl.glActiveTexture(GL30.GL_TEXTURE4);
		gl.glBindTexture(GL30.GL_TEXTURE_2D_ARRAY, this.waterTextureArray);
		gl.glActiveTexture(GL30.GL_TEXTURE5);
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.fogOfWarMap);

		gl.glBindBuffer(GL30.GL_ARRAY_BUFFER, Shapes.INSTANCE.vertexBuffer);
		gl.glVertexAttribPointer(this.waterShader.getAttributeLocation("vPosition"), 2, GL30.GL_FLOAT, false, 0, 0);

		gl.glBindBuffer(GL30.GL_ELEMENT_ARRAY_BUFFER, Shapes.INSTANCE.indexBuffer);
		gl.glDrawElementsInstanced(GL30.GL_TRIANGLES, Shapes.INSTANCE.quadIndices.length * 3, GL30.GL_UNSIGNED_INT, 0,
				(this.columns - 1) * (this.rows - 1));

		gl.glEnable(GL30.GL_BLEND);
	}

	public void renderCliffs() {

		// 渲染悬崖
		for (final IVec3 i : this.cliffs) {
			final RenderCorner bottomLeft = this.corners[i.x][i.y];
			final RenderCorner bottomRight = this.corners[i.x + 1][i.y];
			final RenderCorner topLeft = this.corners[i.x][i.y + 1];
			final RenderCorner topRight = this.corners[i.x + 1][i.y + 1];

			final float min = Math.min(Math.min(bottomLeft.getLayerHeight() - 2, bottomRight.getLayerHeight() - 2),
					Math.min(topLeft.getLayerHeight() - 2, topRight.getLayerHeight() - 2));

			FOUR_COMPONENT_HEAP[0] = i.x;
			FOUR_COMPONENT_HEAP[1] = i.y;
			FOUR_COMPONENT_HEAP[2] = min;
			FOUR_COMPONENT_HEAP[3] = bottomLeft.getCliffTexture();
			this.cliffMeshes.get(i.z).renderQueue(FOUR_COMPONENT_HEAP);
		}

		this.webGL.useShaderProgram(this.cliffShader);

		final GL30 gl = Gdx.gl30;
		gl.glDisable(GL30.GL_BLEND);

		// WC3 模型大了 128 倍
		TEMP_MATRIX.set(this.camera.viewProjectionMatrix);
		gl.glUniformMatrix4fv(this.cliffShader.getUniformLocation("MVP"), 1, false, TEMP_MATRIX.val, 0);
		gl.glUniform1i(this.cliffShader.getUniformLocation("show_lighting"), this.viewer.renderLighting);

		final W3xSceneLightManager lightManager = (W3xSceneLightManager) this.viewer.worldScene.getLightManager();
		final DataTexture unitLightsTexture = lightManager.getTerrainLightsTexture();

		unitLightsTexture.bind(21);
		gl.glUniform1i(this.cliffShader.getUniformLocation("lightTexture"), 21);
		gl.glUniform1f(this.cliffShader.getUniformLocation("lightCount"), lightManager.getTerrainLightCount());
		gl.glUniform1f(this.cliffShader.getUniformLocation("lightTextureHeight"), unitLightsTexture.getHeight());
		this.cliffShader.setUniformf("u_fogColor", this.viewer.worldScene.fogSettings.color);
		this.cliffShader.setUniformf("u_fogParams", this.viewer.worldScene.fogSettings.style.ordinal(),
				this.viewer.worldScene.fogSettings.start, this.viewer.worldScene.fogSettings.end,
				this.viewer.worldScene.fogSettings.density);

		this.cliffShader.setUniformi("shadowMap", 2);
		gl.glActiveTexture(GL30.GL_TEXTURE2);
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.shadowMap);

		this.cliffShader.setUniformi("fogOfWarMap", 3);
		gl.glActiveTexture(GL30.GL_TEXTURE3);
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.fogOfWarMap);

		this.cliffShader.setUniformi("cliff_textures", 0);
		gl.glActiveTexture(GL30.GL_TEXTURE0);
		gl.glBindTexture(GL30.GL_TEXTURE_2D_ARRAY, this.cliffTextureArray);
		this.cliffShader.setUniformi("height_texture", 1);
		gl.glActiveTexture(GL30.GL_TEXTURE1);
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.groundHeight);
//		gl.glActiveTexture(GL30.GL_TEXTURE2);
		for (final CliffMesh i : this.cliffMeshes) {
			gl.glUniform1f(this.cliffShader.getUniformLocation("centerOffsetX"), this.centerOffset[0]);
			gl.glUniform1f(this.cliffShader.getUniformLocation("centerOffsetY"), this.centerOffset[1]);
			i.render(this.cliffShader);
		}
	}

	public BuildingShadow addShadow(final String file, final float shadowX, final float shadowY) {
		if (!this.shadows.containsKey(file)) {
			final String shadowPath = "ReplaceableTextures\\Shadows\\" + file + ".blp";
final String path = TexturePathResolver.resolve(this.viewer.dataSource, shadowPath);
			this.shadows.put(file, new ArrayList<>());
			this.shadowTextures.put(file, (Texture) this.viewer.load(path, PathSolver.DEFAULT, null));
		}
		final List<float[]> shadowList = this.shadows.get(file);
		final float[] shadowPositionArray = new float[] { shadowX, shadowY };
		shadowList.add(shadowPositionArray);
		if (this.initShadowsFinished) {
			final Texture texture = this.shadowTextures.get(file);

			final int columns = (this.columns - 1) * 4;
			final int rows = (this.rows - 1) * 4;
			blitShadowData(columns, rows, shadowX, shadowY, texture);
			final GL30 gl = Gdx.gl30;
			gl.glBindTexture(GL30.GL_TEXTURE_2D, this.shadowMap);
			gl.glTexImage2D(GL30.GL_TEXTURE_2D, 0, GL30.GL_R8, columns, rows, 0, GL30.GL_RED, GL30.GL_UNSIGNED_BYTE,
					RenderMathUtils.wrap(this.shadowData));
		}
		return new com.etheller.warsmash.viewer5.handlers.w3x.environment.TerrainAnon701(this, shadowList, shadowPositionArray);
	}

	public void blitShadowData(final int columns, final int rows, final float shadowX, final float shadowY,
			final Texture texture) {
		final int width = texture.getWidth();
		final int height = texture.getHeight();
		final int ox = (int) Math.round(width * 0.3);
		final int oy = (int) Math.round(height * 0.7);
		blitShadowDataLocation(columns, rows, (RawOpenGLTextureResource) texture, width, height, ox, oy,
				this.centerOffset, shadowX, shadowY, this.shadowData);
	}

	public void initShadows() throws IOException {
		final GL30 gl = Gdx.gl30;
		final float[] centerOffset = this.centerOffset;
		final int columns = (this.columns - 1) * 4;
		final int rows = (this.rows - 1) * 4;

		final int shadowSize = columns * rows;
		this.staticShadowData = new byte[columns * rows];
		this.shadowData = new byte[columns * rows];
		if (this.viewer.mapMpq.has("war3map.shd")) {
			final byte[] buffer;

			try (final InputStream shadowSource = this.viewer.mapMpq.getResourceAsStream("war3map.shd")) {
				buffer = IOUtils.toByteArray(shadowSource);
			}

			for (int i = 0; i < shadowSize; i++) {
				this.staticShadowData[i] = (byte) ((buffer[i] & 0xFF) / 2f);
			}
		}

		final byte outsideArea = (byte) 204;
		int x0 = this.mapBounds[0] * 4, x1 = (this.mapSize[0] - this.mapBounds[1] - 1) * 4,
				y0 = this.mapBounds[2] * 4, y1 = (this.mapSize[1] - this.mapBounds[3] - 1) * 4;
		for (int y = y0; y < y1; ++y) {
			for (int x = x0; x < x1; ++x) {
				final RenderCorner c = this.corners[x >> 2][y >> 2];
				if (c.getBoundary() != 0) {
					this.staticShadowData[(y * columns) + x] = outsideArea;
				}
			}
		}
		for (int y = 0; y < rows; ++y) {
			for (int x = 0; x < x0; ++x) {
				this.staticShadowData[(y * columns) + x] = outsideArea;
			}
			for (int x = x1; x < columns; ++x) {
				this.staticShadowData[(y * columns) + x] = outsideArea;
			}
		}
		for (int x = x0; x < x1; ++x) {
			for (int y = 0; y < y0; ++y) {
				this.staticShadowData[(y * columns) + x] = outsideArea;
			}
			for (int y = y1; y < rows; ++y) {
				this.staticShadowData[(y * columns) + x] = outsideArea;
			}
		}
		reloadShadowData(centerOffset, columns, rows);

		this.shadowMap = gl.glGenTexture();
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.shadowMap);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MAG_FILTER, GL30.GL_LINEAR);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MIN_FILTER, GL30.GL_LINEAR);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_WRAP_S, GL30.GL_CLAMP_TO_EDGE);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_WRAP_T, GL30.GL_CLAMP_TO_EDGE);
		gl.glTexImage2D(GL30.GL_TEXTURE_2D, 0, GL30.GL_R8, columns, rows, 0, GL30.GL_RED, GL30.GL_UNSIGNED_BYTE,
				RenderMathUtils.wrap(this.shadowData));
		this.initShadowsFinished = true;

		this.fogOfWarMap = gl.glGenTexture();
		gl.glBindTexture(GL30.GL_TEXTURE_2D, this.fogOfWarMap);
	}

	private void reloadShadowData(final float[] centerOffset, final int columns, final int rows) {
		System.arraycopy(this.staticShadowData, 0, this.shadowData, 0, this.staticShadowData.length);
		for (final Map.Entry<String, Texture> fileAndTexture : this.shadowTextures.entrySet()) {
			final String file = fileAndTexture.getKey();
			final Texture texture = fileAndTexture.getValue();

			final int width = texture.getWidth();
			final int height = texture.getHeight();
			final int ox = (int) Math.round(width * 0.3);
			final int oy = (int) Math.round(height * 0.7);
			for (final float[] location : this.shadows.get(file)) {
				blitShadowDataLocation(columns, rows, (RawOpenGLTextureResource) texture, width, height, ox, oy,
						centerOffset, location[0], location[1], this.shadowData);
			}
		}
	}

	public void blitShadowDataLocation(final int columns, final int rows, final RawOpenGLTextureResource texture,
			final int width, final int height, final int x01, final int y01, final float[] centerOffset, final float v,
			final float v2, final byte[] shadowData) {
		final int x0 = (int) Math.floor((v - centerOffset[0]) / 32.0) - x01;
		final int y0 = (int) Math.floor((v2 - centerOffset[1]) / 32.0) + y01;
		for (int y = 0; y < height; ++y) {
			if (((y0 - y) < 0) || ((y0 - y) >= rows)) {
				continue;
			}
			for (int x = 0; x < width; ++x) {
				if (((x0 + x) < 0) || ((x0 + x) >= columns)) {
					continue;
				}
				if (texture.getData().get((((y * width) + x) * 4) + 3) != 0) {
					shadowData[((y0 - y) * columns) + x0 + x] = (byte) 128;
				}
			}
		}
	}

//	public Vector3 groundNormal(final Vector3 out, int x, int y) {
//		final float[] centerOffset = this.centerOffset;
//		int[] mapSize = this.mapSize;
//
//		x = (int) ((x - centerOffset[0]) / 128);
//		y = (int) ((y - centerOffset[1]) / 128);
//
//		final int cellX = x;
//		final int cellY = y;
//
// 检查该坐标是否在地图内
//
//		if ((cellX >= 0) && (cellX < (mapSize[0] - 1)) && (cellY >= 0) && (cellY < (mapSize[1] - 1))) {
// 参见 http://gamedev.stackexchange.com/a/24574
//			final Corner[][] corners = this.corners;
//			final float bottomLeft = corners[cellY][cellX].getGroundHeight();
//			final float bottomRight = corners[cellY][cellX + 1].getGroundHeight();
//			final float topLeft = corners[cellY + 1][cellX].getGroundHeight();
//			final float topRight = corners[cellY + 1][cellX + 1].getGroundHeight();
//			final int sqX = x - cellX;
//			final int sqY = y - cellY;
//
//			if ((sqX + sqY) < 1) {
//				NORMAL_HEAP1.set(1, 0, bottomRight - bottomLeft);
//				NORMAL_HEAP2.set(0, 1, topLeft - bottomLeft);
//			}
//			else {
//				NORMAL_HEAP1.set(-1, 0, topRight - topLeft);
//				NORMAL_HEAP2.set(0, 1, topRight - bottomRight);
//			}
//
//			out.set(NORMAL_HEAP1.crs(NORMAL_HEAP2)).nor();
//		}
//		else {
//			out.set(0, 0, 1);
//		}
//
//		return out;
//	}
	WaveBuilder waveBuilder;
	public PathingGrid pathingGrid;
	Rectangle shaderMapBoundsRectangle;
	Rectangle entireMapRectangle;
	float[] defaultCameraBounds;


	public float getGroundHeight(final float x, final float y) {
		final float userCellSpaceX = (x - this.centerOffset[0]) / 128.0f;
		final float userCellSpaceY = (y - this.centerOffset[1]) / 128.0f;
		final int cellX = (int) userCellSpaceX;
		final int cellY = (int) userCellSpaceY;

		if ((cellX >= 0) && (cellX < (this.mapSize[0] - 1)) && (cellY >= 0) && (cellY < (this.mapSize[1] - 1))) {
			float bottomLeft = this.groundCornerHeights[(cellY * this.columns) + cellX];
			float bottomRight = this.groundCornerHeights[(cellY * this.columns) + cellX + 1];
			float topLeft = this.groundCornerHeights[((cellY + 1) * this.columns) + cellX];
			float topRight = this.groundCornerHeights[((cellY + 1) * this.columns) + cellX + 1];
			final float sqX = userCellSpaceX - cellX;
			final float sqY = userCellSpaceY - cellY;
			float height;

			if ((sqX + sqY) < 1) {
				height = bottomLeft + ((bottomRight - bottomLeft) * sqX) + ((topLeft - bottomLeft) * sqY);
			} else {
				height = topRight + ((bottomRight - topRight) * (1 - sqY)) + ((topLeft - topRight) * (1 - sqX));
			}

			return height * 128.0f;
		}

		return 0;
	}

	public int get128CellX(final float x) {
		final float userCellSpaceX = (x - this.centerOffset[0]) / 128.0f;
		final int cellX = (int) userCellSpaceX;
		return cellX;
	}

	public float get128WorldCoordinateFromCellX(final int cellX) {
		return (cellX * 128.0f) + this.centerOffset[0];
	}

	public int get128CellY(final float y) {
		final float userCellSpaceY = (y - this.centerOffset[1]) / 128.0f;
		final int cellY = (int) userCellSpaceY;
		return cellY;
	}

	public float get128WorldCoordinateFromCellY(final int cellY) {
		return (cellY * 128.0f) + this.centerOffset[1];
	}

	public RenderCorner getCorner(final float x, final float y) {
		final float userCellSpaceX = (x - this.centerOffset[0]) / 128.0f;
		final float userCellSpaceY = (y - this.centerOffset[1]) / 128.0f;
		final int cellX = (int) userCellSpaceX;
		final int cellY = (int) userCellSpaceY;

		if ((cellX >= 0) && (cellX < (this.mapSize[0] - 1)) && (cellY >= 0) && (cellY < (this.mapSize[1] - 1))) {
			return this.corners[cellX][cellY];
		}

		return null;
	}

	public float getWaterHeight(final float x, final float y) {
		final float userCellSpaceX = (x - this.centerOffset[0]) / 128.0f;
		final float userCellSpaceY = (y - this.centerOffset[1]) / 128.0f;
		final int cellX = (int) userCellSpaceX;
		final int cellY = (int) userCellSpaceY;

		if ((cellX >= 0) && (cellX < (this.mapSize[0] - 1)) && (cellY >= 0) && (cellY < (this.mapSize[1] - 1))) {
			float bottomLeft = this.waterHeights[(cellY * this.columns) + cellX];
			float bottomRight = this.waterHeights[(cellY * this.columns) + cellX + 1];
			float topLeft = this.waterHeights[((cellY + 1) * this.columns) + cellX];
			float topRight = this.waterHeights[((cellY + 1) * this.columns) + cellX + 1];
			final float sqX = userCellSpaceX - cellX;
			final float sqY = userCellSpaceY - cellY;
			float height;

			if ((sqX + sqY) < 1) {
				height = bottomLeft + ((bottomRight - bottomLeft) * sqX) + ((topLeft - bottomLeft) * sqY);
			} else {
				height = topRight + ((bottomRight - topRight) * (1 - sqY)) + ((topLeft - topRight) * (1 - sqX));
			}

			return (height + this.waterHeightOffset) * 128.0f;
		}

		return this.waterHeightOffset * 128.0f;
	}


	public void loadSplats() throws IOException {
		for (final Map.Entry<String, Splat> entry : this.splats.entrySet()) {
			final String path = entry.getKey();
			final Splat splat = entry.getValue();

			final SplatModel splatModel = new com.etheller.warsmash.viewer5.handlers.w3x.SplatModel(Gdx.gl30,
					(Texture) this.viewer.load(path, PathSolver.DEFAULT, null), splat.locations, this.centerOffset,
					splat.unitMapping.isEmpty() ? null : splat.unitMapping, false, false, false, false);
			splatModel.color[3] = splat.opacity;
			addSplatBatchModel(path, splatModel);
		}
	}

	public void removeSplatBatchModel(final String path) {
		this.uberSplatModelsList.remove(this.uberSplatModels.remove(path));
	}

	public void addSplatBatchModel(final String path, final SplatModel model) {
		this.uberSplatModels.put(path, model);
		this.uberSplatModelsList.add(model);
		Collections.sort(this.uberSplatModelsList);
	}

	public SplatModel getSplatModel(final String pathKey) {
		return this.uberSplatModels.get(pathKey);
	}

	public SplatMover addUberSplat(final String path, final float x, final float y, final float z, final float scale,
			final boolean unshaded, final boolean noDepthTest, final boolean highPriority, final boolean aboveWater) {
		SplatModel splatModel = this.uberSplatModels.get(path);
		if (splatModel == null) {
			splatModel = new com.etheller.warsmash.viewer5.handlers.w3x.SplatModel(Gdx.gl30, (Texture) this.viewer.load(path, PathSolver.DEFAULT, null),
					new ArrayList<>(), this.centerOffset, new ArrayList<>(), unshaded, noDepthTest, highPriority,
					aboveWater);
			addSplatBatchModel(path, splatModel);
		}
		return splatModel.add(x - scale, y - scale, x + scale, y + scale, z, this.centerOffset);
	}

	public SplatMover addUnitShadowSplat(final String texture, final float x, final float y, final float x2,
			final float y2, final float zDepthUpward, final float opacity, final boolean aboveWater) {
		SplatModel splatModel = this.uberSplatModels.get(texture);
		if (splatModel == null) {
			splatModel = new com.etheller.warsmash.viewer5.handlers.w3x.SplatModel(Gdx.gl30, (Texture) this.viewer.load(texture, PathSolver.DEFAULT, null),
					new ArrayList<>(), this.centerOffset, new ArrayList<>(), false, false, false, aboveWater);
			splatModel.color[3] = opacity;
			addSplatBatchModel(texture, splatModel);
		}
		return splatModel.add(x, y, x2, y2, zDepthUpward, this.centerOffset);
	}


	public boolean inPlayableArea(float x, float y) {
		x = (x - this.centerOffset[0]) / 128.0f;
		y = (y - this.centerOffset[1]) / 128.0f;
		if (x < this.mapBounds[0]) {
			return false;
		}
		if (x >= (this.mapSize[0] - this.mapBounds[1] - 1)) {
			return false;
		}
		if (y < this.mapBounds[2]) {
			return false;
		}
		if (y >= (this.mapSize[1] - this.mapBounds[3] - 1)) {
			return false;
		} // 待办：既然可以强制转整型，为何还用 floor？
		return this.corners[(int) Math.floor(x)][(int) Math.floor(y)].getBoundary() == 0;
	}

	public Rectangle getPlayableMapArea() {
		return this.shaderMapBoundsRectangle;
	}

	public Rectangle getEntireMap() {
		return this.entireMapRectangle;
	}

	void reloadShadowDataToGPU() {
		final int columns = (Terrain.this.columns - 1) * 4;
		final int rows = (Terrain.this.rows - 1) * 4;
		reloadShadowData(Terrain.this.centerOffset, columns, rows);
		final GL30 gl = Gdx.gl30;
		gl.glBindTexture(GL30.GL_TEXTURE_2D, Terrain.this.shadowMap);
		gl.glTexImage2D(GL30.GL_TEXTURE_2D, 0, GL30.GL_R8, columns, rows, 0, GL30.GL_RED, GL30.GL_UNSIGNED_BYTE,
				RenderMathUtils.wrap(Terrain.this.shadowData));
	}

	private static char getRampLetter(final int layerHeightOffset, final boolean isRamp) {
		if (isRamp) {
						{
				final Object _sw57 = layerHeightOffset;
					if ((((Number) _sw57).intValue() == 0)) {

										return 'L';

					} else if ((((Number) _sw57).intValue() == 1)) {

										return 'H';

					} else if ((((Number) _sw57).intValue() == 2)) {

										return 'X';

					} else {

										throw new java.lang.IllegalArgumentException("Invalid ramp");

					}
			}
		} else {
			return (char) ('A' + layerHeightOffset);
		}
	}

	public float[] getDefaultCameraBounds() {
		return this.defaultCameraBounds;
	}

	public void setFogOfWarData(CFogMaskSettings fogMaskSettings, final CPlayerFogOfWar fogOfWarData) {
		this.fogOfWarData = fogOfWarData;
		this.visualFogData = ByteBuffer.allocateDirect(fogOfWarData.getFogOfWarBuffer().capacity());
		reloadFogOfWarDataToGPU(fogMaskSettings);
	}

	public void reloadFogOfWarDataToGPU(CFogMaskSettings fogMaskSettings) {
		final GL30 gl = Gdx.gl30;
		final ByteBuffer fogOfWarBuffer = this.fogOfWarData.getFogOfWarBuffer();
		for (int i = 0; i < this.visualFogData.capacity(); i++) {
			this.visualFogData.put(i, War3MapViewer.fadeLineOfSightColor(this.visualFogData.get(i),
					fogMaskSettings.getFogStateFromSettings(fogOfWarBuffer.get(i))));
		}
		gl.glBindTexture(GL30.GL_TEXTURE_2D, Terrain.this.fogOfWarMap);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MAG_FILTER, GL30.GL_LINEAR);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MIN_FILTER, GL30.GL_LINEAR);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_WRAP_S, GL30.GL_CLAMP_TO_EDGE);
		gl.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_WRAP_T, GL30.GL_CLAMP_TO_EDGE);
		gl.glTexImage2D(GL30.GL_TEXTURE_2D, 0, GL30.GL_R8, this.fogOfWarData.getWidth(), this.fogOfWarData.getHeight(),
				0, GL30.GL_RED, GL30.GL_UNSIGNED_BYTE, this.visualFogData);
	}

	public int getFogOfWarMap() {
		return this.fogOfWarMap;
	}

	public void setWaterBaseColor(float red, float green, float blue, float alpha) {
		final float[] rgba = { red, green, blue, alpha };
		for (int i = 0; i < 4; i++) {
			this.maxDeepColorApplied[i] = this.maxDeepColor[i] * rgba[i];
			this.minDeepColorApplied[i] = this.minDeepColor[i] * rgba[i];
			this.maxShallowColorApplied[i] = this.maxShallowColor[i] * rgba[i];
			this.minShallowColorApplied[i] = this.minShallowColor[i] * rgba[i];
		}
	}
}
