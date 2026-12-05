package com.etheller.warsmash.viewer5.handlers.w3x;
import static com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.nio.channels.SeekableByteChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.compress.utils.SeekableInMemoryByteChannel;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Plane;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.BoundingBox;
import com.badlogic.gdx.math.collision.Ray;
import com.etheller.warsmash.common.FetchDataTypeName;
import com.etheller.warsmash.common.LoadGenericCallback;
import com.etheller.warsmash.datasources.CompoundDataSource;
import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.datasources.MpqDataSource;
import com.etheller.warsmash.datasources.SubdirDataSource;
import com.etheller.warsmash.networking.GameTurnManager;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.w3x.War3Map;
import com.etheller.warsmash.parsers.w3x.doo.War3MapDoo;
import com.etheller.warsmash.parsers.w3x.objectdata.Warcraft3MapObjectData;
import com.etheller.warsmash.parsers.w3x.objectdata.Warcraft3MapRuntimeObjectData;
import com.etheller.warsmash.parsers.w3x.unitsdoo.War3MapUnitsDoo;
import com.etheller.warsmash.parsers.w3x.w3e.War3MapW3e;
import com.etheller.warsmash.parsers.w3x.w3i.War3MapW3i;
import com.etheller.warsmash.parsers.w3x.w3i.War3MapW3iFlags;
import com.etheller.warsmash.parsers.w3x.wpm.War3MapWpm;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.units.ObjectData;
import com.etheller.warsmash.units.StandardObjectData;
import com.etheller.warsmash.units.custom.WTS;
import com.etheller.warsmash.units.manager.MutableObjectDataWorldEditorDataType;
import com.etheller.warsmash.util.MappedData;
import com.etheller.warsmash.util.Quadtree;
import com.etheller.warsmash.util.QuadtreeIntersector;
import com.etheller.warsmash.util.RenderMathUtils;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.util.WorldEditStrings;
import com.etheller.warsmash.viewer5.Bounds;
import com.etheller.warsmash.viewer5.CanvasProvider;
import com.etheller.warsmash.viewer5.FogSettings;
import com.etheller.warsmash.viewer5.GenericResource;
import com.etheller.warsmash.viewer5.Grid;
import com.etheller.warsmash.viewer5.ModelInstance;
import com.etheller.warsmash.viewer5.ModelViewer;
import com.etheller.warsmash.viewer5.PathSolver;
import com.etheller.warsmash.viewer5.Scene;
import com.etheller.warsmash.viewer5.SceneLightManager;
import com.etheller.warsmash.viewer5.Texture;
import com.etheller.warsmash.viewer5.WorldScene;
import com.etheller.warsmash.viewer5.gl.WebGL;
import com.etheller.warsmash.viewer5.handlers.AbstractMdxModelViewer;
import com.etheller.warsmash.viewer5.handlers.mdx.Attachment;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxComplexInstance;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxHandler;
import com.etheller.warsmash.viewer5.handlers.mdx.ShaderEnvironmentType;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxModel;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxNode;
import com.etheller.warsmash.viewer5.handlers.mdx.SequenceLoopMode;
import com.etheller.warsmash.viewer5.handlers.tga.TgaFile;
import com.etheller.warsmash.viewer5.handlers.w3x.SecondaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SplatMover;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.BuildingShadow;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.GroundTexture;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingType;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGridRemovablePathingMapInstance;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.RenderCorner;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.Terrain;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.Splat;
import com.etheller.warsmash.viewer5.handlers.w3x.lightning.LightningEffectModel;
import com.etheller.warsmash.viewer5.handlers.w3x.lightning.LightningEffectModelHandler;
import com.etheller.warsmash.viewer5.handlers.w3x.lightning.LightningEffectNode;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderAttackInstant;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderDoodad;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderEffect;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderItem;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderItemType;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderItemTypeData;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderLightningEffect;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderShadowType;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderSpellEffect;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderUnitType;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderUnitTypeData;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.AbilityDataUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.AbilityUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.BuffUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.EffectAttachmentUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.EffectAttachmentUIMissile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitClassification;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidgetFilterFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackInstant;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CAbilityCollisionProjectileListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CAbilityProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CAbilityProjectileListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CAttackProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CAttackProjectileMissile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CCollisionProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CJassProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CPsuedoProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.War3MapConfig;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CAllianceType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CPlayerFogOfWar;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers.CTimer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.SimulationRenderComponent;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.SimulationRenderComponentLightning;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.SimulationRenderComponentLightningMovable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.SimulationRenderComponentModel;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.SimulationRenderController;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.TextTagConfigType;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.SettableCommandErrorListener;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.sound.KeyedSounds;
import mpq.MPQArchive;
import mpq.MPQException;

	public final class War3MapViewerMapLoader {
public final War3MapViewer outer;

		private final LinkedList<LoadMapTask> loadMapTasks = new LinkedList<>();
		private int startingTaskCount;

		private char tileset;
		private DataSource tilesetSource;

		private War3MapW3e terrainData;

		private War3MapWpm terrainPathing;

		private final War3Map war3Map;
		private final War3MapW3i w3iFile;
		final int localPlayerIndex;
		private final PathSolver wc3PathSolver;

		War3MapViewerMapLoader(final War3MapViewer outer, final War3Map war3Map, final War3MapW3i w3iFile, final int localPlayerIndex) {
		this.outer = outer;
			this.war3Map = war3Map;
			this.w3iFile = w3iFile;
			this.localPlayerIndex = localPlayerIndex;
			final PathSolver wc3PathSolver = this.outer.wc3PathSolver;
			this.wc3PathSolver = wc3PathSolver;

			this.loadMapTasks.add(new War3MapViewerMapLoaderTask(this, 1));

			this.loadMapTasks.add(new War3MapViewerMapLoaderTask(this, 2));
			this.loadMapTasks.add(new War3MapViewerMapLoaderTask(this, 3));
			this.loadMapTasks.add(new War3MapViewerMapLoaderTask(this, 4));

			this.loadMapTasks.add(new War3MapViewerMapLoaderTask(this, 5));

			this.loadMapTasks.add(new War3MapViewerMapLoaderTask(this, 6));

			this.loadMapTasks.add(new War3MapViewerMapLoaderTask(this, 7));

			this.loadMapTasks.add(new War3MapViewerMapLoaderTask(this, 8));

			this.loadMapTasks.add(new War3MapViewerMapLoaderTask(this, 9));

			this.loadMapTasks.add(new War3MapViewerMapLoaderTask(this, 10));

			this.loadMapTasks.add(new War3MapViewerMapLoaderTask(this, 11));
			this.loadMapTasks.add(new War3MapViewerMapLoaderTask(this, 12));

			this.loadMapTasks.add(new War3MapViewerMapLoaderTask(this, 13));

			this.loadMapTasks.add(new War3MapViewerMapLoaderTask(this, 14));

			this.loadMapTasks.add(new War3MapViewerMapLoaderTask(this, 15));

			this.startingTaskCount = this.loadMapTasks.size();
		}

		public boolean process() throws IOException {
			final LoadMapTask nextTask = this.loadMapTasks.pollFirst();
			nextTask.run();
			return this.loadMapTasks.isEmpty();
		}

		public void addLoadTask(final LoadMapTask task) {
			this.loadMapTasks.add(task);
		}

		public float getCompletionRatio() {
			return 1.0f - (this.loadMapTasks.size() / (float) this.startingTaskCount);
		}
	
	void runTask1() throws IOException {

				this.tileset = 'A';
				this.tileset = this.w3iFile.getTileset();
				int gameDataSet = this.w3iFile.getGameDataSet();

				try {
					// Slightly complex. Here's the theory:
					// 1.) Copy map into RAM
					// 2.) Setup a Data Source that will read assets
					// from either the map or the game, giving the map priority.
					SeekableByteChannel sbc;
					final DataSource compoundDataSource = this.war3Map.getCompoundDataSource();
					final List<DataSource> dataSources = new ArrayList<>();
					dataSources.add(compoundDataSource);
					if (WarsmashConstants.FIX_FLAT_FILES_TILESET_LOADING) {
						dataSources.add(new SubdirDataSource(compoundDataSource, this.tileset + ".mpq/"));
					}
					else {
						try (InputStream mapStream = compoundDataSource.getResourceAsStream(this.tileset + ".mpq")) {
							if (mapStream == null) {
								dataSources.add(new SubdirDataSource(compoundDataSource, this.tileset + ".mpq/"));
								dataSources.add(new SubdirDataSource(compoundDataSource,
										"_tilesets/" + this.tileset + ".w3mod/"));
							}
							else {
								final byte[] mapData = IOUtils.toByteArray(mapStream);
								sbc = new SeekableInMemoryByteChannel(mapData);
								final DataSource internalMpqContentsDataSource = new MpqDataSource(new MPQArchive(sbc),
										sbc);
								dataSources.add(internalMpqContentsDataSource);
							}
						}
						catch (final IOException exc) {
							dataSources.add(new SubdirDataSource(compoundDataSource, this.tileset + ".mpq/"));
							dataSources.add(
									new SubdirDataSource(compoundDataSource, "_tilesets/" + this.tileset + ".w3mod/"));
						}
					}
					if (gameDataSet <= 0) {
						gameDataSet = this.w3iFile.hasFlag(War3MapW3iFlags.MELEE_MAP) ? 2 : 1;
					}
					if (gameDataSet == 1) {
						// Custom data
						dataSources.add(new SubdirDataSource(compoundDataSource,
								"Custom_V" + WarsmashConstants.GAME_VERSION + "\\"));
					}
					else {
						// Melee data
						dataSources.add(new SubdirDataSource(compoundDataSource,
								"Melee_V" + WarsmashConstants.GAME_VERSION + "\\"));
					}
					this.tilesetSource = new CompoundDataSource(dataSources);
				}
				catch (final MPQException e) {
					throw new RuntimeException(e);
				}
				}

	void runTask2() throws IOException {

				this.outer.setDataSource(this.tilesetSource);
				this.outer.mapMpq.setDataSource(this.tilesetSource);
				}

	void runTask3() throws IOException {

				this.outer.worldEditStrings = new WorldEditStrings(this.outer.dataSource);
				}

	void runTask4() throws IOException {

				this.outer.loadSLKs(this.outer.worldEditStrings);
				}

	void runTask5() throws IOException {

				this.outer.solverParams.tileset = Character.toLowerCase(this.tileset);
				}

	void runTask6() throws IOException {

				this.terrainData = this.outer.mapMpq.readEnvironment();
				}

	void runTask7() throws IOException {

				this.terrainPathing = this.outer.mapMpq.readPathing();
				}

	void runTask8() throws IOException {

				this.outer.terrain = new Terrain(this.terrainData, this.terrainPathing, this.w3iFile,
						this.outer.webGL, this.outer.dataSource, this.outer.worldEditStrings,
						this.outer, this.outer.worldEditData);
				}

	void runTask9() throws IOException {

				final float[] centerOffset = this.terrainData.getCenterOffset();
				final int[] mapSize = this.terrainData.getMapSize();

				this.outer.terrainReady = true;
				this.outer.anyReady = true;
				this.outer.cliffsReady = true;

				// Override the grid based on the map.
				this.outer.worldScene.grid = new Grid(centerOffset[0], centerOffset[1],
						(mapSize[0] * 128) - 128, (mapSize[1] * 128) - 128, 16 * 128, 16 * 128);
				}

	void runTask10() throws IOException {

				final MdxModel confirmation = (MdxModel) this.outer.load("UI\\Feedback\\Confirmation\\Confirmation.mdx",
						PathSolver.DEFAULT, null);
				this.outer.confirmationInstance = (MdxComplexInstance) confirmation.addInstance();
				this.outer.confirmationInstance
						.setSequenceLoopMode(SequenceLoopMode.NEVER_LOOP_AND_HIDE_WHEN_DONE);
				this.outer.confirmationInstance.setSequence(0);
				this.outer.confirmationInstance.setScene(this.outer.worldScene);
				}

	void runTask11() throws IOException {

				if (this.outer.preloadedWTS != null) {
					this.outer.allObjectData = this.outer.mapMpq
							.readModifications(this.outer.preloadedWTS);
				}
				else {
					this.outer.allObjectData = this.outer.mapMpq.readModifications();
				}
				}

	void runTask12() throws IOException {

				this.outer.simulation = new CSimulation(this.outer.mapConfig, this.w3iFile.getVersion(),
						this.outer.miscData, this.outer.allObjectData.getUnits(),
						this.outer.allObjectData.getItems(),
						this.outer.allObjectData.getDestructibles(),
						this.outer.allObjectData.getAbilities(), this.outer.allObjectData.getUpgrades(),
						this.outer.allObjectData.getStandardUpgradeEffectMeta(),
						new War3MapViewerSimulationRenderController(this.outer, this), this.outer.terrain.pathingGrid, this.outer.terrain.getEntireMap(),
						this.outer.seededRandom, this.outer.commandErrorListener);
				}

	void runTask13() throws IOException {

				this.outer.walkableObjectsTree = new Quadtree<>(this.outer.terrain.getEntireMap());
				if (this.outer.doodadsAndDestructiblesLoaded) {
					this.outer.loadDoodadsAndDestructibles(this.outer.allObjectData, this.w3iFile);
				}
				else {
					throw new IllegalStateException(
							"transcription of JS has not loaded a map and has no JS async promises");
				}
				}

	void runTask14() throws IOException {

				this.outer.loadSounds();
				}

	void runTask15() throws IOException {

				this.outer.terrain.createWaves();
				}

	}
