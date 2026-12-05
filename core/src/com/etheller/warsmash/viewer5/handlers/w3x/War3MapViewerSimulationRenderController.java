package com.etheller.warsmash.viewer5.handlers.w3x;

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
import com.etheller.warsmash.units.manager.MutableObjectData.WorldEditorDataType;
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
import com.etheller.warsmash.viewer5.handlers.mdx.MdxHandler.ShaderEnvironmentType;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxModel;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxNode;
import com.etheller.warsmash.viewer5.handlers.mdx.SequenceLoopMode;
import com.etheller.warsmash.viewer5.handlers.tga.TgaFile;
import com.etheller.warsmash.viewer5.handlers.w3x.AnimationTokens.SecondaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SplatModel.SplatMover;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.BuildingShadow;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.GroundTexture;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid.PathingType;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid.RemovablePathingMapInstance;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.RenderCorner;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.Terrain;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.Terrain.Splat;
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

public class War3MapViewerSimulationRenderController implements SimulationRenderController {
	private final War3MapViewer outer;
	private final War3MapViewer.MapLoader mapLoader;

	public War3MapViewerSimulationRenderController(final War3MapViewer outer, final War3MapViewer.MapLoader mapLoader) {
		this.outer = outer;
		this.mapLoader = mapLoader;
	}

							private final Map<String, UnitSound> keyToCombatSound = new HashMap<>();

							@Override
							public CAttackProjectile createAttackProjectile(final CSimulation simulation,
									final float launchX, final float launchY, final float launchFacing,
									final CUnit source, final CUnitAttackMissile unitAttack, final AbilityTarget target,
									final float damage, final int bounceIndex,
									final CUnitAttackListener attackListener) {
								final War3ID typeId = source.getTypeId();
								final int projectileSpeed = unitAttack.getProjectileSpeed();
								final float projectileArc = unitAttack.getProjectileArc();
								final String missileArt = unitAttack.getProjectileArt();
								final float projectileLaunchX = simulation.getUnitData().getProjectileLaunchX(typeId);
								final float projectileLaunchY = simulation.getUnitData().getProjectileLaunchY(typeId);
								final float projectileLaunchZ = simulation.getUnitData().getProjectileLaunchZ(typeId);

								final float facing = launchFacing;
								final float sinFacing = (float) Math.sin(facing);
								final float cosFacing = (float) Math.cos(facing);
								final float x = launchX + (projectileLaunchY * cosFacing)
										+ (projectileLaunchX * sinFacing);
								final float y = (launchY + (projectileLaunchY * sinFacing))
										- (projectileLaunchX * cosFacing);

								final float height = this.outer.terrain.getGroundHeight(x, y)
										+ source.getFlyHeight() + projectileLaunchZ;
								final CAttackProjectile simulationAttackProjectile = new CAttackProjectileMissile(x, y,
										projectileSpeed, target, source, damage, unitAttack, bounceIndex,
										attackListener);

								final MdxModel model = this.outer.loadModelMdx(missileArt);
								if (model != null) {
									final MdxComplexInstance modelInstance = (MdxComplexInstance) model.addInstance();
									modelInstance.setTeamColor(this.outer.getRenderPeer(source).playerIndex);
									modelInstance.setScene(this.outer.worldScene);
									if (bounceIndex == 0) {
										SequenceUtils.randomBirthSequence(modelInstance);
									}
									else {
										SequenceUtils.randomStandSequence(modelInstance);
									}
									modelInstance.setLocation(x, y, height);
									final RenderProjectile renderAttackProjectile = new RenderProjectile(
											simulationAttackProjectile, modelInstance, height, projectileArc,
											this.outer);

									this.outer.projectiles.add(renderAttackProjectile);
								}

								return simulationAttackProjectile;
							}

							@Override
							public CAbilityProjectile createProjectile(final CSimulation cSimulation,
									final float launchX, final float launchY, final float launchFacing,
									final float projectileSpeed, final boolean homing, final CUnit source,
									final War3ID spellAlias, final AbilityTarget target,
									final CAbilityProjectileListener projectileListener) {
								final War3ID typeId = source.getTypeId();
								final AbilityUI spellDataUI = this.outer.abilityDataUI.getUI(spellAlias);
								final EffectAttachmentUIMissile abilityMissileArt = spellDataUI.getMissileArt(0);
								final String modelPath = abilityMissileArt == null ? ""
										: abilityMissileArt.getModelPath();
								final float projectileArc = abilityMissileArt == null ? 0 : abilityMissileArt.getArc();
								final String missileArt = abilityMissileArt == null ? ""
										: abilityMissileArt.getModelPath();
								final float projectileLaunchX = this.outer.simulation.getUnitData()
										.getProjectileLaunchX(typeId);
								final float projectileLaunchY = this.outer.simulation.getUnitData()
										.getProjectileLaunchY(typeId);
								final float projectileLaunchZ = this.outer.simulation.getUnitData()
										.getProjectileLaunchZ(typeId);

								final float facing = launchFacing;
								final float sinFacing = (float) Math.sin(facing);
								final float cosFacing = (float) Math.cos(facing);
								final float x = launchX + (projectileLaunchY * cosFacing)
										+ (projectileLaunchX * sinFacing);
								final float y = (launchY + (projectileLaunchY * sinFacing))
										- (projectileLaunchX * cosFacing);

								final float height = this.outer.terrain.getGroundHeight(x, y)
										+ source.getFlyHeight() + projectileLaunchZ;
								final CAbilityProjectile simulationAbilityProjectile = new CAbilityProjectile(x, y,
										projectileSpeed, target, homing, source, projectileListener);

								final MdxModel model = this.outer.loadModelMdx(missileArt);
								final MdxComplexInstance modelInstance = (MdxComplexInstance) model.addInstance();

								final RenderUnit renderPeer = this.outer.getRenderPeer(source);
								modelInstance.setTeamColor(renderPeer.playerIndex);
								modelInstance.setScene(this.outer.worldScene);
								SequenceUtils.randomBirthSequence(modelInstance);
								modelInstance.setLocation(x, y, height);
								final RenderProjectile renderProjectile = new RenderProjectile(
										simulationAbilityProjectile, modelInstance, height, projectileArc,
										this.outer);

								this.outer.projectiles.add(renderProjectile);

								return simulationAbilityProjectile;
							}

							@Override
							public CJassProjectile createJassProjectile(final CSimulation cSimulation,
									final float launchX, final float launchY, final float launchFacing,
									final float projectileSpeed, final boolean homing, final CUnit source,
									final War3ID spellAlias, final AbilityTarget target) {
								final War3ID typeId = source.getTypeId();
								final AbilityUI spellDataUI = this.outer.abilityDataUI.getUI(spellAlias);
								final EffectAttachmentUIMissile abilityMissileArt = spellDataUI.getMissileArt(0);
								final float projectileArc = abilityMissileArt == null ? 0 : abilityMissileArt.getArc();
								final String missileArt = abilityMissileArt == null ? ""
										: abilityMissileArt.getModelPath();
								final float projectileLaunchX = this.outer.simulation.getUnitData()
										.getProjectileLaunchX(typeId);
								final float projectileLaunchY = this.outer.simulation.getUnitData()
										.getProjectileLaunchY(typeId);
								final float projectileLaunchZ = this.outer.simulation.getUnitData()
										.getProjectileLaunchZ(typeId);

								final float facing = launchFacing;
								final float sinFacing = (float) Math.sin(facing);
								final float cosFacing = (float) Math.cos(facing);
								final float x = launchX + (projectileLaunchY * cosFacing)
										+ (projectileLaunchX * sinFacing);
								final float y = (launchY + (projectileLaunchY * sinFacing))
										- (projectileLaunchX * cosFacing);

								final float height = this.outer.terrain.getGroundHeight(x, y)
										+ source.getFlyHeight() + projectileLaunchZ;
								final CJassProjectile simulationAbilityProjectile = new CJassProjectile(x, y,
										projectileSpeed, target, homing, source);

								final MdxModel model = this.outer.loadModelMdx(missileArt);
								final MdxComplexInstance modelInstance = (MdxComplexInstance) model.addInstance();

								final RenderUnit renderPeer = this.outer.getRenderPeer(source);
								modelInstance.setTeamColor(renderPeer.playerIndex);
								modelInstance.setScene(this.outer.worldScene);
								SequenceUtils.randomBirthSequence(modelInstance);
								modelInstance.setLocation(x, y, height);
								final RenderProjectile renderProjectile = new RenderProjectile(
										simulationAbilityProjectile, modelInstance, height, projectileArc,
										this.outer);

								this.outer.projectiles.add(renderProjectile);

								return simulationAbilityProjectile;
							}

							@Override
							public CCollisionProjectile createCollisionProjectile(final CSimulation cSimulation,
									final float launchX, final float launchY, final float launchFacing,
									final float projectileSpeed, final boolean homing, final CUnit source,
									final War3ID spellAlias, final AbilityTarget target, final int maxHits,
									final int hitsPerTarget, final float startingRadius, final float finalRadius,
									final float collisionInterval,
									final CAbilityCollisionProjectileListener projectileListener,
									final boolean provideCounts) {
								final War3ID typeId = source.getTypeId();
								final AbilityUI spellDataUI = this.outer.abilityDataUI.getUI(spellAlias);
								final EffectAttachmentUIMissile abilityMissileArt = spellDataUI.getMissileArt(0);
								final float projectileArc = abilityMissileArt == null ? 0 : abilityMissileArt.getArc();
								final String missileArt = abilityMissileArt == null ? ""
										: abilityMissileArt.getModelPath();
								final float projectileLaunchX = this.outer.simulation.getUnitData()
										.getProjectileLaunchX(typeId);
								final float projectileLaunchY = this.outer.simulation.getUnitData()
										.getProjectileLaunchY(typeId);
								final float projectileLaunchZ = this.outer.simulation.getUnitData()
										.getProjectileLaunchZ(typeId);

								final float facing = launchFacing;
								final float sinFacing = (float) Math.sin(facing);
								final float cosFacing = (float) Math.cos(facing);
								final float x = launchX + (projectileLaunchY * cosFacing)
										+ (projectileLaunchX * sinFacing);
								final float y = (launchY + (projectileLaunchY * sinFacing))
										- (projectileLaunchX * cosFacing);

								final float height = this.outer.terrain.getGroundHeight(x, y)
										+ source.getFlyHeight() + projectileLaunchZ;
								final CCollisionProjectile simulationAbilityProjectile = new CCollisionProjectile(x, y,
										projectileSpeed, target, homing, source, maxHits, hitsPerTarget, startingRadius,
										finalRadius, collisionInterval, projectileListener, provideCounts);

								final MdxModel model = this.outer.loadModelMdx(missileArt);
								if (model != null) {
									final MdxComplexInstance modelInstance = (MdxComplexInstance) model.addInstance();

									final RenderUnit renderPeer = this.outer.getRenderPeer(source);
									modelInstance.setTeamColor(renderPeer.playerIndex);
									modelInstance.setScene(this.outer.worldScene);
									SequenceUtils.randomBirthSequence(modelInstance);
									modelInstance.setLocation(x, y, height);
									final RenderProjectile renderProjectile = new RenderProjectile(
											simulationAbilityProjectile, modelInstance, height, projectileArc,
											this.outer);

									this.outer.projectiles.add(renderProjectile);
								}

								return simulationAbilityProjectile;
							}

							@Override
							public CPsuedoProjectile createPseudoProjectile(final CSimulation cSimulation,
									final float launchX, final float launchY, final float launchFacing,
									final float projectileSpeed, final float projectileStepInterval,
									final int projectileArtSkip, final boolean homing, final CUnit source,
									final War3ID spellAlias, final CEffectType effectType, final int effectArtIndex,
									final AbilityTarget target, final int maxHits, final int hitsPerTarget,
									final float startingRadius, final float finalRadius,
									final CAbilityCollisionProjectileListener projectileListener,
									final boolean provideCounts) {

								final War3ID typeId = source.getTypeId();
								final float projectileLaunchX = this.outer.simulation.getUnitData()
										.getProjectileLaunchX(typeId);
								final float projectileLaunchY = this.outer.simulation.getUnitData()
										.getProjectileLaunchY(typeId);

								final float facing = launchFacing;
								final float sinFacing = (float) Math.sin(facing);
								final float cosFacing = (float) Math.cos(facing);
								final float x = launchX + (projectileLaunchY * cosFacing)
										+ (projectileLaunchX * sinFacing);
								final float y = (launchY + (projectileLaunchY * sinFacing))
										- (projectileLaunchX * cosFacing);

								final CPsuedoProjectile simulationAbilityProjectile = new CPsuedoProjectile(x, y,
										projectileSpeed, projectileStepInterval, projectileArtSkip, target, homing,
										source, spellAlias, effectType, effectArtIndex, maxHits, hitsPerTarget,
										startingRadius, finalRadius, projectileListener, provideCounts);

								return simulationAbilityProjectile;
							}

							@Override
							public void createInstantAttackEffect(final CSimulation cSimulation, final CUnit source,
									final CUnitAttackInstant unitAttack, final CWidget target) {
								final War3ID typeId = source.getTypeId();

								final String missileArt = unitAttack.getProjectileArt();
								final float projectileLaunchX = this.outer.simulation.getUnitData()
										.getProjectileLaunchX(typeId);
								final float projectileLaunchY = this.outer.simulation.getUnitData()
										.getProjectileLaunchY(typeId);
								final float facing = (float) Math.toRadians(source.getFacing());
								final float sinFacing = (float) Math.sin(facing);
								final float cosFacing = (float) Math.cos(facing);
								final float x = source.getX() + (projectileLaunchY * cosFacing)
										+ (projectileLaunchX * sinFacing);
								final float y = (source.getY() + (projectileLaunchY * sinFacing))
										- (projectileLaunchX * cosFacing);

								final float targetX = target.getX();
								final float targetY = target.getY();
								final float angleToTarget = (float) Math.atan2(targetY - y, targetX - x);

								final float height = this.outer.terrain.getGroundHeight(targetX, targetY)
										+ target.getFlyHeight() + target.getImpactZ();

								final MdxModel model = this.outer.loadModelMdx(missileArt);
								final MdxComplexInstance modelInstance = (MdxComplexInstance) model.addInstance();
								modelInstance.setTeamColor(source.getPlayerIndex());
								SequenceUtils.randomBirthSequence(modelInstance);
								modelInstance.setLocation(targetX, targetY, height);
								modelInstance.setScene(this.outer.worldScene);
								this.outer.projectiles
										.add(new RenderAttackInstant(modelInstance, this.outer, angleToTarget));
							}

							@Override
							public SimulationRenderComponentLightning createLightning(final CSimulation simulation,
									final War3ID lightningId, final CUnit source, final CUnit target) {
								final RenderUnit renderPeerSource = this.outer.getRenderPeer(source);
								final RenderWidget renderPeerTarget = this.outer.getRenderPeer(target);
								return this.outer.createLightning(lightningId, renderPeerSource,
										renderPeerTarget);
							}

							@Override
							public SimulationRenderComponentLightning createLightning(final CSimulation simulation,
									final War3ID lightningId, final CUnit source, final CUnit target,
									final Float duration) {
								final RenderUnit renderPeerSource = this.outer.getRenderPeer(source);
								final RenderWidget renderPeerTarget = this.outer.getRenderPeer(target);
								return this.outer.createLightning(lightningId, renderPeerSource,
										renderPeerTarget, duration);
							}

							@Override
							public SimulationRenderComponentLightning createAbilityLightning(
									final CSimulation simulation, final War3ID lightningId, final CUnit source,
									final CUnit target, final int index) {
								final RenderUnit renderPeerSource = this.outer.getRenderPeer(source);
								final RenderWidget renderPeerTarget = this.outer.getRenderPeer(target);
								final List<War3ID> lightnings = this.outer.getLightningEffectList(lightningId);
								return this.outer.createLightning(lightnings.get(index), renderPeerSource,
										renderPeerTarget);
							}

							@Override
							public SimulationRenderComponentLightning createAbilityLightning(
									final CSimulation simulation, final War3ID lightningId, final CUnit source,
									final CUnit target, final int index, final Float duration) {
								final RenderUnit renderPeerSource = this.outer.getRenderPeer(source);
								final RenderWidget renderPeerTarget = this.outer.getRenderPeer(target);
								final List<War3ID> lightnings = this.outer.getLightningEffectList(lightningId);
								return this.outer.createLightning(lightnings.get(index), renderPeerSource,
										renderPeerTarget, duration);
							}

							@Override
							public void spawnDamageSound(final CWidget damagedDestructable, final String weaponSound,
									final String armorType) {
								final RenderWidget damagedWidget = this.outer
										.getRenderPeer(damagedDestructable);
								if (damagedWidget == null) {
									return;
								}
								final String key = weaponSound + armorType;
								UnitSound combatSound = this.keyToCombatSound.get(key);
								if (combatSound == null) {
									combatSound = UnitSound.create(this.outer.dataSource,
											this.outer.unitCombatSoundsTable, weaponSound, armorType);
									this.keyToCombatSound.put(key, combatSound);
								}
								combatSound.play(this.outer.worldScene.audioContext, damagedDestructable.getX(),
										damagedDestructable.getY(), damagedWidget.getZ());
							}

							@Override
							public void spawnUnitConstructionSound(final CUnit constructingUnit,
									final CUnit constructedStructure) {
								final UnitSound constructingBuilding = this.outer.uiSounds
										.getSound(this.outer.gameUI.getSkinField("ConstructingBuilding"));
								if (constructingBuilding != null) {
									constructingBuilding.playUnitResponse(this.outer.worldScene.audioContext,
											this.outer.unitToRenderPeer.get(constructedStructure));
								}
							}

							@Override
							public void unitUpgradingEvent(final CUnit unit, final War3ID upgradeIdType) {
//						final RenderUnit renderUnit = this.outer.unitToRenderPeer.get(unit);
								final EnumSet<SecondaryTag> originalRequiredAnimationNames = this.outer.renderUnitTypeData
										.get(unit.getTypeId()).getRequiredAnimationNames();
								boolean changedAnimationProperties = false;
								for (final SecondaryTag secondaryTag : originalRequiredAnimationNames) {
									if (unit.getUnitAnimationListener().removeSecondaryTag(secondaryTag)) {
										changedAnimationProperties = true;
									}
								}
								final EnumSet<SecondaryTag> requiredAnimationNames = this.outer.renderUnitTypeData
										.get(upgradeIdType).getRequiredAnimationNames();
								for (final SecondaryTag secondaryTag : requiredAnimationNames) {
									if (unit.getUnitAnimationListener().addSecondaryTag(secondaryTag)) {
										changedAnimationProperties = true;
									}
								}

								if (changedAnimationProperties) {
									unit.getUnitAnimationListener().forceResetCurrentAnimation();
								}
							}

							@Override
							public void unitCancelUpgradingEvent(final CUnit unit, final War3ID upgradeIdType) {
								final EnumSet<SecondaryTag> requiredAnimationNames = this.outer.renderUnitTypeData
										.get(upgradeIdType).getRequiredAnimationNames();
								boolean changedAnimationProperties = false;
								for (final SecondaryTag secondaryTag : requiredAnimationNames) {
									if (unit.getUnitAnimationListener().removeSecondaryTag(secondaryTag)) {
										changedAnimationProperties = true;
									}
								}
								final EnumSet<SecondaryTag> originalRequiredAnimationNames = this.outer.renderUnitTypeData
										.get(unit.getTypeId()).getRequiredAnimationNames();
								for (final SecondaryTag secondaryTag : originalRequiredAnimationNames) {
									if (unit.getUnitAnimationListener().addSecondaryTag(secondaryTag)) {
										changedAnimationProperties = true;
									}
								}

								if (changedAnimationProperties) {
									unit.getUnitAnimationListener().forceResetCurrentAnimation();
								}
							}

							@Override
							public void removeUnit(final CUnit unit) {
								final RenderUnit renderUnit = this.outer.unitToRenderPeer.remove(unit);
								if (renderUnit == null) {
									War3MapViewer.LOGGER.error("Attempted to remove a null unit!");
									return;
								}
								this.outer.widgets.remove(renderUnit);
								this.outer.units.remove(renderUnit);
								this.outer.worldScene.removeInstance(renderUnit.instance);
								renderUnit.onRemove(this.outer);
							}

							@Override
							public void removeDestructable(final CDestructable dest) {
								final RenderDestructable renderPeer = this.outer.destructableToRenderPeer
										.remove(dest);
								this.outer.worldScene.removeInstance(renderPeer.instance);
								if (renderPeer.walkableBounds != null) {
									this.outer.walkableObjectsTree.remove(
											(MdxComplexInstance) renderPeer.instance, renderPeer.walkableBounds);
								}
							}

							@Override
							public BufferedImage getBuildingPathingPixelMap(final War3ID rawcode) {
								return this.outer.renderUnitTypeData.get(rawcode).getBuildingPathingPixelMap();
							}

							@Override
							public BufferedImage getDestructablePathingDeathPixelMap(final War3ID rawcode) {
								return this.outer.getDestructablePathingDeathPixelMap(
										this.outer.allObjectData.getDestructibles().get(rawcode));
							}

							@Override
							public BufferedImage getDestructablePathingPixelMap(final War3ID rawcode) {
								return this.outer.getDestructablePathingPixelMap(
										this.outer.allObjectData.getDestructibles().get(rawcode));
							}

							@Override
							public void spawnUnitConstructionFinishSound(final CUnit constructedStructure) {
								final UnitSound constructingBuilding = this.outer.uiSounds
										.getSound(this.outer.gameUI.getSkinField("JobDoneSound"));
								final RenderUnit renderUnit = this.outer.unitToRenderPeer
										.get(constructedStructure);
								if ((constructingBuilding != null) && (renderUnit.getSimulationUnit()
										.getPlayerIndex() == this.outer.localPlayerIndex)) {
									constructingBuilding.play(this.outer.worldScene.audioContext,
											constructedStructure.getX(), constructedStructure.getY(),
											renderUnit.getZ());
								}
							}

							@Override
							public void spawnUnitUpgradeFinishSound(final CUnit constructedStructure) {
								final UnitSound constructingBuilding = this.outer.uiSounds
										.getSound(this.outer.gameUI.getSkinField("UpgradeComplete"));
								final RenderUnit renderUnit = this.outer.unitToRenderPeer
										.get(constructedStructure);
								if ((constructingBuilding != null) && (renderUnit.getSimulationUnit()
										.getPlayerIndex() == this.outer.localPlayerIndex)) {
									constructingBuilding.play(this.outer.worldScene.audioContext,
											constructedStructure.getX(), constructedStructure.getY(),
											renderUnit.getZ());
								}
							}

							@Override
							public CUnit createUnit(final CSimulation simulation, final War3ID typeId,
									final int playerIndex, final float x, final float y, final float facing) {
								return (CUnit) this.outer.createNewUnit(this.outer.allObjectData, typeId, x, y,
										playerIndex, playerIndex, (float) Math.toRadians(facing));
							}

							@Override
							public CDestructable createDestructable(final War3ID typeId, final float x, final float y,
									final float facing, final float scale, final int variation) {
								return this.createDestructableZ(typeId, x, y,
										Math.max(this.outer.getWalkableRenderHeight(x, y),
												this.outer.terrain.getGroundHeight(x, y)),
										facing, scale, variation);
							}

							@Override
							public CDestructable createDestructableZ(final War3ID typeId, final float x, final float y,
									final float z, final float facing, final float scale, final int variation) {
								final GameObject row = this.outer.allObjectData.getDestructibles().get(typeId);
								final float[] location3d = { x, y, z };
								final float[] scale3d = { scale, scale, scale };
								final RenderDestructable newDestructable = this.outer.createNewDestructable(typeId, row, variation,
										location3d, (float) Math.toRadians(facing), (short) 100, scale3d);
								return newDestructable.getSimulationDestructable();
							}

							@Override
							public CItem createItem(final CSimulation simulation, final War3ID typeId, final float x,
									final float y) {
								return (CItem) this.outer.createNewUnit(this.outer.allObjectData, typeId, x, y, -1, -1,
										(float) Math.toRadians(this.outer.simulation.getGameplayConstants()
												.getBuildingAngle()));
							}

							@Override
							public void spawnDeathExplodeEffect(final CUnit source,
									final War3ID explodesOnDeathBuffId) {
								final RenderUnit renderUnit = this.outer.unitToRenderPeer.get(source);
								MdxComplexInstance modelInstance = null;
								if (explodesOnDeathBuffId != null) {
									final EffectAttachmentUI effectAttachmentUI = this.outer.getEffectAttachmentUI(
											explodesOnDeathBuffId, CEffectType.EFFECT, 0);
									final String modelPath = effectAttachmentUI.getModelPath();
									final MdxModel spawnedEffectModel = this.outer.loadModelMdx(modelPath);
									if (spawnedEffectModel != null) {
										modelInstance = (MdxComplexInstance) spawnedEffectModel.addInstance();
									}
								}
								if ((modelInstance == null) && (renderUnit.specialArtModel != null)) {
									modelInstance = (MdxComplexInstance) renderUnit.specialArtModel.addInstance();
								}
								if (modelInstance != null) {
									modelInstance.setTeamColor(source.getPlayerIndex());
									modelInstance.setLocation(renderUnit.location);
									modelInstance.setScene(this.outer.worldScene);
									SequenceUtils.randomBirthSequence(modelInstance);
									this.outer.projectiles.add(new RenderAttackInstant(modelInstance,
											this.outer,
											(float) Math.toRadians(renderUnit.getSimulationUnit().getFacing())));
								}
							}

							@Override
							public void spawnGainLevelEffect(final CUnit source) {
								final AbilityUI heroUI = this.outer.abilityDataUI.getUI(War3MapViewer.ABILITY_HERO_RAWCODE);
								final RenderUnit renderUnit = this.outer.unitToRenderPeer.get(source);
								final String heroLevelUpArt = heroUI.getCasterArt(0).getModelPath();
								// TODO use addSpellEffectTarget
								this.outer.spawnFxOnOrigin(renderUnit, heroLevelUpArt);
							}

							@Override
							public void heroRevived(final CUnit source) {
								final AbilityUI reviveUI = this.outer.abilityDataUI
										.getUI(War3MapViewer.ABILITY_REVIVE_RAWCODE);
								final RenderUnit renderUnit = this.outer.unitToRenderPeer.get(source);
								renderUnit.instance.additiveOverrideMeshMode = false;
								renderUnit.instance.setVertexAlpha(1.0f);
								final CPlayer player = this.outer.simulation.getPlayer(source.getPlayerIndex());
								final String heroReviveArt = reviveUI.getTargetArt(player.getRace().ordinal())
										.getModelPath();
								// TODO use addSpellEffectTarget, maybe?
								this.outer.spawnFxOnOrigin(renderUnit, heroReviveArt);

								// Recreate unit shadow.... is needed here
								renderUnit.shadow = this.outer.createUnitShadow(renderUnit.getTypeData().getRenderShadowType(),
										source.getX(), source.getY());
							}

							@Override
							public void heroDeathEvent(final CUnit source) {
								final RenderUnit renderUnit = this.outer.unitToRenderPeer.get(source);
								renderUnit.instance.additiveOverrideMeshMode = true;
							}

							@Override
							public void spawnEffectOnUnit(final CUnit unit, final String effectPath) {
								final RenderSpellEffect spellEffect = this.outer.addSpecialEffectTarget(effectPath, unit, "");
								if (spellEffect != null) {
									spellEffect.setKillWhenDone(true);
								}
							}

							@Override
							public void spawnTemporarySpellEffectOnUnit(final CUnit unit, final War3ID alias,
									final CEffectType effectType) {
								final RenderSpellEffect spellEffect = this.outer.spawnSpellEffectOnUnitEx(unit, alias, effectType,
										0);
								if (spellEffect != null) {
									spellEffect.setKillWhenDone(true);
								}
							}

							@Override
							public SimulationRenderComponentModel spawnPersistentSpellEffectOnUnit(final CUnit unit,
									final War3ID alias, final CEffectType effectType) {
								final List<RenderSpellEffect> specialEffects = this.outer.spawnSpellEffectOnUnitEx(unit, alias,
										effectType);
								if ((specialEffects == null) || specialEffects.isEmpty()) {
									return SimulationRenderComponentModel.DO_NOTHING;
								}
								return new War3MapViewerAnon703(this.outer, specialEffects);
							}

							@Override
							public SimulationRenderComponentModel spawnPersistentSpellEffectOnUnit(final CUnit unit,
									final War3ID alias, final CEffectType effectType, final int index) {
								final RenderSpellEffect specialEffect = this.outer.spawnSpellEffectOnUnitEx(unit, alias,
										effectType, index);
								if (specialEffect == null) {
									return SimulationRenderComponentModel.DO_NOTHING;
								}
								return new War3MapViewerAnon702(this.outer, specialEffect);
							}

							@Override
							public SimulationRenderComponentModel createSpellEffectOverDestructable(final CUnit source,
									final CDestructable target, final War3ID alias, final float artAttachmentHeight) {
								final AbilityUI abilityUI = this.outer.abilityDataUI.getUI(alias);
								final String effectPath = abilityUI.getTargetArt(0).getModelPath();
								// TODO use addSpellEffectTarget maybe?
								final RenderDestructable renderDestructable = this.outer.destructableToRenderPeer
										.get(target);
								final MdxModel spawnedEffectModel = this.outer.loadModelMdx(effectPath);
								if (spawnedEffectModel != null) {
									final MdxComplexInstance modelInstance = (MdxComplexInstance) spawnedEffectModel
											.addInstance();
									modelInstance.setTeamColor(this.outer.simulation
											.getPlayer(source.getPlayerIndex()).getColor());
									final float startingHeight = renderDestructable.getZ() + artAttachmentHeight;
									modelInstance.setLocation(renderDestructable.getX(), renderDestructable.getY(),
											startingHeight);
									modelInstance.setScene(this.outer.worldScene);
									final RenderSpellEffect renderAttackInstant = new RenderSpellEffect(modelInstance,
											this.outer, 0, RenderSpellEffect.STAND_ONLY, SequenceUtils.EMPTY);
									renderAttackInstant.setAnimations(RenderSpellEffect.STAND_ONLY, false);
									this.outer.projectiles.add(renderAttackInstant);
									return new War3MapViewerSpellEffectModel(this.outer, renderAttackInstant, startingHeight);
								}
								return null;
							}

							@Override
							public SimulationRenderComponentModel spawnSpellEffectOnPoint(final float x, final float y,
									final float facing, final War3ID alias, final CEffectType effectType,
									final int index) {
								final RenderSpellEffect specialEffect = this.outer.spawnSpellEffectEx(x, y, facing, alias,
										effectType, index);
								if (specialEffect == null) {
									return SimulationRenderComponentModel.DO_NOTHING;
								}
								return new War3MapViewerAnon701(this.outer, specialEffect, x, y);
							}

							@Override
							public void spawnTemporarySpellEffectOnPoint(final float x, final float y,
									final float facing, final War3ID alias, final CEffectType effectType,
									final int index) {
								final RenderSpellEffect specialEffect = this.outer.spawnSpellEffectEx(x, y, facing, alias,
										effectType, index);
								if (specialEffect != null) {
									specialEffect.setKillWhenDone(true);
								}
							}

							@Override
							public void spawnUnitReadySound(final CUnit trainedUnit) {
								if (trainedUnit.getPlayerIndex() == this.outer.localPlayerIndex) {
									final RenderUnit renderPeer = this.outer.unitToRenderPeer.get(trainedUnit);
									renderPeer.soundset.ready
											.playUnitResponse(this.outer.worldScene.audioContext, renderPeer);
								}
							}

							@Override
							public void unitRepositioned(final CUnit cUnit) {
								final RenderUnit renderPeer = this.outer.unitToRenderPeer.get(cUnit);
								renderPeer.repositioned(this.outer);
							}

							@Override
							public void unitUpdatedType(final CUnit simulationUnit, final War3ID typeId) {
								final RenderUnit renderPeer = this.outer.unitToRenderPeer.get(simulationUnit);

								final RenderUnitType typeData = this.outer.getUnitTypeData(typeId);
								final int customTeamColor = this.outer.simulation
										.getPlayer(simulationUnit.getPlayerIndex()).getColor();
								final float unitX = simulationUnit.getX();
								final float unitY = simulationUnit.getY();
								final float unitZ = Math.max(this.outer.getWalkableRenderHeight(unitX, unitY),
										this.outer.terrain.getGroundHeight(unitX, unitY))
										+ simulationUnit.getFlyHeight();

								BuildingShadow buildingShadowInstance = null;
								final String buildingShadow = typeData.getBuildingShadow();
								if (buildingShadow != null) {
									buildingShadowInstance = this.outer.terrain.addShadow(buildingShadow, unitX,
											unitY);
								}

								if (renderPeer.shadow != null) {
									renderPeer.shadow.destroy(Gdx.gl30, this.outer.terrain.centerOffset);
									renderPeer.shadow = null;
								}
								renderPeer.shadow = this.outer.createUnitShadow(typeData.getRenderShadowType(), unitX, unitY);

								renderPeer.resetRenderUnit(this.outer, unitX, unitY, unitZ,
										customTeamColor /* renderPeer.playerIndex */, simulationUnit, typeData,
										buildingShadowInstance, this.outer.selectionCircleScaleFactor,
										typeData.getAnimationWalkSpeed(), typeData.getAnimationRunSpeed(),
										typeData.getScalingValue());
							}

							@Override
							public void changeUnitColor(final CUnit unit, final int playerIndex) {
								final RenderUnit renderPeer = this.outer.unitToRenderPeer.get(unit);
								renderPeer.setPlayerColor(
										this.outer.simulation.getPlayer(playerIndex).getColor());
							}

							@Override
							public void changeUnitVertexColor(final CUnit unit, final Color color) {
								final RenderUnit renderPeer = this.outer.unitToRenderPeer.get(unit);
								renderPeer.setVertexColoring(this.outer, color);
							}

							@Override
							public void changeUnitVertexColor(final CUnit unit, final float r, final float g,
									final float b) {
								final RenderUnit renderPeer = this.outer.unitToRenderPeer.get(unit);
								renderPeer.setVertexColoring(this.outer, r, g, b);
							}

							@Override
							public void changeUnitVertexColor(final CUnit unit, final float r, final float g,
									final float b, final float a) {
								final RenderUnit renderPeer = this.outer.unitToRenderPeer.get(unit);
								renderPeer.setVertexColoring(this.outer, r, g, b, a);
							}

							@Override
							public float[] getUnitVertexColor(final CUnit unit) {
								final RenderUnit renderPeer = this.outer.unitToRenderPeer.get(unit);
								return renderPeer.getVertexColoring();
							}

							@Override
							public TextTag spawnTextTag(final CUnit unit, final TextTagConfigType configType,
									final int displayAmount) {
								String text;
																{
									final Object _sw45 = configType;
										if ((((Enum<?>) _sw45).name().equals("GOLD")) || (((Enum<?>) _sw45).name().equals("GOLD_BOUNTY")) || (((Enum<?>) _sw45).name().equals("LUMBER")) || (((Enum<?>) _sw45).name().equals("LUMBER_BOUNTY")) || (((Enum<?>) _sw45).name().equals("XP"))) {
											 {
																				text = "+" + displayAmount;

																			}

										}
										else if ((((Enum<?>) _sw45).name().equals("MISS_TEXT"))) {

																				text = "miss!";


										}
										else if ((((Enum<?>) _sw45).name().equals("MANA_BURN")) || (((Enum<?>) _sw45).name().equals("CRITICAL_STRIKE")) || (((Enum<?>) _sw45).name().equals("SHADOW_STRIKE")) || (((Enum<?>) _sw45).name().equals("BASH"))) {
											 {
																				text = displayAmount + "!";

																			}

										}
										else {
											 {
																				text = displayAmount + "!";

																			}

										}
								}
								return this.spawnTextTag(unit, configType, text);
							}

							@Override
							public TextTag spawnTextTag(final CUnit unit, final TextTagConfigType configType,
									final String message) {
								final RenderUnit renderPeer = this.outer.unitToRenderPeer.get(unit);
								final TextTagConfig textTagConfig = this.outer.getTextTagConfig(configType.getKey());
								final Vector3 unitPosition;
								if (renderPeer != null) {
									unitPosition = new Vector3(renderPeer.location);
								}
								else if (unit != null) {
									// try to fudge it and spawn in place of stale unit
									unitPosition = new Vector3(unit.getX(), unit.getY(),
											this.outer.terrain.getGroundHeight(unit.getX(), unit.getY()));
								}
								else {
									unitPosition = new Vector3(0, 0, 0);
								}
								final TextTag textTag = new TextTag(unitPosition, new Vector2(0, 60f), message,
										textTagConfig.getColor(), textTagConfig.getLifetime(),
										textTagConfig.getFadeStart(), textTagConfig.getHeight(),
										War3MapViewer.BUILTIN_TEXT_TAG_REPORTED_HANDLE_ID);
								this.outer.textTags.add(textTag);
								return textTag;
							}

							int nextUserTextTagId = 0;

							@Override
							public TextTag createTextTag() {
								// Read online in the jassdoc that the API expects us
								// to be limited to 100 text tags, and that they return
								// from 0 to 99 as their handle ID. At the moment,
								// we're using the same class for builtins and user tags,
								// so they are async and would be desync prone in jass.
								// Please don't rely on TextTag handle ID in Warsmash,
								// but if you attempt to do so, builtins report -1 and
								// custom tags report an ever-increasing unique number
								// for now (see below)
								final TextTag genericTextTag = new TextTag(new Vector3(Vector3.Zero), new Vector2(0, 0),
										"", Color.WHITE, 100, 0, War3MapViewer.DEFAULT_TEXT_TAG_HEIGHT, this.nextUserTextTagId++);
								genericTextTag.setPermanent(true);
								this.outer.textTags.add(genericTextTag);
								return genericTextTag;
							}

							@Override
							public void destroyTextTag(final TextTag textTag) {
								this.outer.textTags.remove(textTag);
							}

							@Override
							public void spawnUIUnitGetItemSound(final CUnit cUnit, final CItem item) {
								final RenderUnit renderPeer = this.outer.unitToRenderPeer.get(cUnit);
								if (this.mapLoader.localPlayerIndex == renderPeer.getSimulationUnit().getPlayerIndex()) {
									this.outer.uiSounds.getSound("ItemGet").play(
											this.outer.worldScene.audioContext, renderPeer.getX(),
											renderPeer.getY(), renderPeer.getZ());
								}
							}

							@Override
							public void spawnUIUnitDropItemSound(final CUnit cUnit, final CItem item) {
								final RenderUnit renderPeer = this.outer.unitToRenderPeer.get(cUnit);
								if (this.mapLoader.localPlayerIndex == renderPeer.getSimulationUnit().getPlayerIndex()) {
									this.outer.uiSounds.getSound("ItemDrop").play(
											this.outer.worldScene.audioContext, renderPeer.getX(),
											renderPeer.getY(), renderPeer.getZ());
								}
							}

							@Override
							public SimulationRenderComponent spawnAbilitySoundEffect(final CUnit caster,
									final War3ID alias) {
								final RenderUnit renderPeer = this.outer.unitToRenderPeer.get(caster);
								final AbilityUI abilityUi = this.outer.abilityDataUI.getUI(alias);
								if ((abilityUi == null) || (abilityUi.getEffectSound() == null)) {
									return SimulationRenderComponent.DO_NOTHING;
								}
								final long soundId = this.outer.uiSounds.getSound(abilityUi.getEffectSound())
										.play(this.outer.worldScene.audioContext, renderPeer.getX(),
												renderPeer.getY(), renderPeer.getZ());
								if (soundId == -1) {
									return SimulationRenderComponent.DO_NOTHING;
								}
								return new War3MapViewerAnon202(this.outer, abilityUi, soundId);
							}

							@Override
							public SimulationRenderComponent loopAbilitySoundEffect(final CUnit caster,
									final War3ID alias) {
								final RenderUnit renderPeer = this.outer.unitToRenderPeer.get(caster);
								final AbilityUI abilityUi = this.outer.abilityDataUI.getUI(alias);
								if ((abilityUi == null) || (abilityUi.getEffectSound() == null)) {
									return SimulationRenderComponent.DO_NOTHING;
								}
								final long soundId = this.outer.uiSounds
										.getSound(abilityUi.getEffectSoundLooped())
										.play(this.outer.worldScene.audioContext, renderPeer.getX(),
												renderPeer.getY(), renderPeer.getZ(), true);
								if (soundId == -1) {
									return SimulationRenderComponent.DO_NOTHING;
								}
								return new War3MapViewerAnon201(this.outer, abilityUi, soundId);
							}

							@Override
							public void stopAbilitySoundEffect(final CUnit caster, final War3ID alias) {
								final RenderUnit renderPeer = this.outer.unitToRenderPeer.get(caster);
								final AbilityUI abilityUi = this.outer.abilityDataUI.getUI(alias);
								if (abilityUi.getEffectSoundLooped() != null) {
									// TODO below this probably stops all instances of the sound, which is silly
									// and busted. Would be better to keep a notion of sound instance
									this.outer.uiSounds.getSound(abilityUi.getEffectSoundLooped()).stop();
								}
							}

							@Override
							public void unitPreferredSelectionReplacement(final CUnit oldUnit, final CUnit newUnit) {
								final RenderUnit oldRenderPeer = this.outer.unitToRenderPeer.get(oldUnit);
								final RenderUnit newRenderPeer = this.outer.unitToRenderPeer.get(newUnit);
								oldRenderPeer.setPreferredSelectionReplacement(newRenderPeer);

							}

							@Override
							public void setBlight(final float x, final float y, final float radius,
									final boolean blighted) {
								this.outer.setBlight(x, y, radius, blighted);
							}

							@Override
							public int getTerrainHeight(final float x, final float y) {
								final RenderCorner corner = this.outer.terrain.getCorner(x, y);
								return corner == null ? 999 : corner.getLayerHeight();
							}

							@Override
							public boolean isTerrainRomp(final float x, final float y) {
								final RenderCorner corner = this.outer.terrain.getCorner(x, y);
								return corner == null ? false : corner.romp;
							}

							@Override
							public boolean isTerrainWater(final float x, final float y) {
								final RenderCorner corner = this.outer.terrain.getCorner(x, y);
								return corner == null ? false : corner.getWater() != 0;
							}

							@Override
							public void changeUnitPlayerColor(CUnit unit, int previousColor, int newColor) {
								final RenderUnit renderUnit = this.outer.getRenderPeer(unit);
								if (renderUnit.playerIndex == previousColor) {
									renderUnit.setPlayerColor(newColor);
								}

							}
						}
