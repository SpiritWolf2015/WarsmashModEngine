package com.etheller.warsmash.viewer5.handlers.w3x.ui;
import com.etheller.warsmash.viewer5.ViewerTextureRenderableGdxViewerTextureRenderable;
import static com.etheller.warsmash.viewer5.handlers.w3x.ui.MeleeUI.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Blending;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.graphics.glutils.PixmapTextureData;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.BoundingBox;
import com.badlogic.gdx.utils.TimeUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.datamodel.AnchorDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.parsers.fdf.datamodel.TextJustify;
import com.etheller.warsmash.parsers.fdf.datamodel.Vector4Definition;
import com.etheller.warsmash.parsers.fdf.frames.AbstractRenderableFrame;
import com.etheller.warsmash.parsers.fdf.frames.AbstractUIFrame;
import com.etheller.warsmash.parsers.fdf.frames.FilterModeTextureFrame;
import com.etheller.warsmash.parsers.fdf.frames.GlueTextButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.SetPoint;
import com.etheller.warsmash.parsers.fdf.frames.SimpleButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.SimpleFrame;
import com.etheller.warsmash.parsers.fdf.frames.SimpleStatusBarFrame;
import com.etheller.warsmash.parsers.fdf.frames.SingleStringFrame;
import com.etheller.warsmash.parsers.fdf.frames.SpriteFrame;
import com.etheller.warsmash.parsers.fdf.frames.SpriteFrame2;
import com.etheller.warsmash.parsers.fdf.frames.StringFrame;
import com.etheller.warsmash.parsers.fdf.frames.TextureFrame;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;
import com.etheller.warsmash.parsers.jass.RootFrameListener;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.util.FastNumberFormat;
import com.etheller.warsmash.util.ImageUtils;
import com.etheller.warsmash.util.RenderMathUtils;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.Bounds;
import com.etheller.warsmash.viewer5.Scene;
import com.etheller.warsmash.viewer5.ViewerTextureRenderable;
import com.etheller.warsmash.viewer5.gl.Extensions;
import com.etheller.warsmash.viewer5.handlers.mdx.Attachment;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxComplexInstance;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxModel;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxNode;
import com.etheller.warsmash.viewer5.handlers.mdx.ReplaceableIds;
import com.etheller.warsmash.viewer5.handlers.mdx.SequenceLoopMode;
import com.etheller.warsmash.viewer5.handlers.tga.TgaFile;
import com.etheller.warsmash.viewer5.handlers.w3x.AnimationTokens;
import com.etheller.warsmash.viewer5.handlers.w3x.PrimaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SecondaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SequenceUtils;
import com.etheller.warsmash.viewer5.handlers.w3x.SplatModel;
import com.etheller.warsmash.viewer5.handlers.w3x.SplatMover;
import com.etheller.warsmash.viewer5.handlers.w3x.TextTag;
import com.etheller.warsmash.viewer5.handlers.w3x.UnitSound;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.camera.CameraPreset;
import com.etheller.warsmash.viewer5.handlers.w3x.camera.CameraRates;
import com.etheller.warsmash.viewer5.handlers.w3x.camera.GameCameraManager;
import com.etheller.warsmash.viewer5.handlers.w3x.camera.PortraitCameraManager;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingFlags;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.Terrain;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderItem;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderUnitType;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.AbilityDataUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.IconUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.ItemUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.OrderButtonUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.UnitIconUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.commandbuttons.CommandButtonListener;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.commandbuttons.CommandCardActivationReceiverPreviewCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CGameplayConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItemType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CPlayerStateListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.QueueItemType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitClassification;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitStateListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUpgradeType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.UpgradeLevel;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidgetFilterFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityGenericDoNothing;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityMove;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityView;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.COrderButton;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.AbstractCAbilityBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityBuildInProgress;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityHumanBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityNagaBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityNeutralBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityNightElfBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityOrcBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityUndeadBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.cargohold.CAbilityCargoHold;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.combat.CAbilityColdArrows;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.GenericNoIconAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.GenericSingleIconActiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.GenericSingleIconPassiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.harvest.CAbilityReturnResources;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.hero.CAbilityHero;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.hero.CPrimaryAttribute;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.inventory.CAbilityInventory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.item.shop.CAbilityNeutralBuilding;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.item.shop.CAbilitySellItems;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.jass.CAbilityJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.mine.CAbilityGoldMinable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.mine.CAbilityOverlayedMine;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.nightelf.root.CAbilityRoot;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.queue.CAbilityQueue;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.queue.CAbilityRally;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.queue.CAbilityReviveHero;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.upgrade.CAbilityUpgrade;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.AbilityBuilderActiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CDefenseType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CUpgradeClass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CodeKeyType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissileLine;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissileSplash;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.data.CUnitRace;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.COrder;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.pathing.CBuildingPathingType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CAllianceType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerColor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerUnitOrderListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRace;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRaceManagerEntry;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers.CTimer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.JassGameEventsWar3;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.BuildOnBuildingIntersector;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.BooleanAbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.BooleanAbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CWidgetAbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CommandStringErrorKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.ExternStringMsgAbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.ExternStringMsgTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.MeleeUIAbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.PointAbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.ResourceType;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.AbstractClickableActionFrame;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.ClickableActionFrame;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.ClickableFrame;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.CommandCardCommandListener;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.CommandErrorListener;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.MultiSelectionIconListener;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.QueueIconListener;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog.CScriptDialog;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog.CScriptDialogButton;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog.CTimerDialog;
import com.hiveworkshop.rms.parsers.mdlx.MdlxLayerFilterMode2;

	public final class MeleeUICursorTargetSetupVisitor implements CAbilityVisitor<Void> {
public final MeleeUI outer;
	public MeleeUICursorTargetSetupVisitor(final MeleeUI outer) {
this.outer = outer;
}

		private int baseMouseX;
		private int baseMouseY;

		 MeleeUICursorTargetSetupVisitor reset(final int baseMouseX, final int baseMouseY) {
			this.baseMouseX = baseMouseX;
			this.baseMouseY = baseMouseY;
			return this;
		}

		@Override
		public Void accept(final CAbilityAttack ability) {
			if (this.outer.activeCommandOrderId == OrderIds.attackground) {
				float radius = 0;
				for (final CUnitAttack attack : this.outer.activeCommandUnit.getSimulationUnit()
						.getCurrentAttacks()) {
					if (attack.getWeaponType().isAttackGroundSupported()) {
						if (attack instanceof CUnitAttackMissileSplash) {
							final int areaOfEffectSmallDamage = ((CUnitAttackMissileSplash) attack)
									.getAreaOfEffectSmallDamage();
							radius = areaOfEffectSmallDamage;
						}
						else if (attack instanceof CUnitAttackMissileLine) {
							final float areaOfEffectSmallDamage = ((CUnitAttackMissileLine) attack)
									.getDamageSpillRadius();
							radius = areaOfEffectSmallDamage;
						}
					}
				}
				handlePlacementCursor(ability, radius);
			}
			else {
				handleTargetCursor(ability);
			}
			return null;
		}

		@Override
		public Void accept(final CAbilityMove ability) {
			handleTargetCursor(ability);
			return null;
		}

		@Override
		public Void accept(final CAbilityOrcBuild ability) {
			handleBuildCursor(ability);
			return null;
		}

		@Override
		public Void accept(final CAbilityHumanBuild ability) {
			handleBuildCursor(ability);
			return null;
		}

		@Override
		public Void accept(final CAbilityUndeadBuild ability) {
			handleBuildCursor(ability);
			return null;
		}

		@Override
		public Void accept(final CAbilityNightElfBuild ability) {
			handleBuildCursor(ability);
			return null;
		}

		@Override
		public Void accept(final CAbilityGenericDoNothing ability) {
			handleTargetCursor(ability);
			return null;
		}

		@Override
		public Void accept(final GenericSingleIconPassiveAbility ability) {
			handleTargetCursor(ability);
			return null;
		}

		@Override
		public Void accept(final CAbilityColdArrows ability) {
			handleTargetCursor(ability);
			return null;
		}

		@Override
		public Void accept(final CAbilityNagaBuild ability) {
			handleBuildCursor(ability);
			return null;
		}

		@Override
		public Void accept(final CAbilityNeutralBuild ability) {
			handleBuildCursor(ability);
			return null;
		}

		@Override
		public Void accept(final CAbilityBuildInProgress ability) {
			handleTargetCursor(ability);
			return null;
		}

		@Override
		public Void accept(final CAbilityQueue ability) {
			handleTargetCursor(ability);
			return null;
		}

		@Override
		public Void accept(final CAbilitySellItems ability) {
			handleTargetCursor(ability);
			return null;
		}

		@Override
		public Void accept(final CAbilityUpgrade ability) {
			handleTargetCursor(ability);
			return null;
		}

		@Override
		public Void accept(final CAbilityReviveHero ability) {
			handleTargetCursor(ability);
			return null;
		}

		@Override
		public Void accept(final AbilityBuilderActiveAbility ability) {
			final float uiAreaOfEffect = ability.getUIAreaOfEffect();
			if (Float.isNaN(uiAreaOfEffect)) {
				handleTargetCursor(ability);
			}
			else {
				handlePlacementCursor(ability, uiAreaOfEffect);
			}
			return null;
		}

		@Override
		public Void accept(final GenericSingleIconActiveAbility ability) {
			final float uiAreaOfEffect = ability.getUIAreaOfEffect();
			if (Float.isNaN(uiAreaOfEffect)) {
				handleTargetCursor(ability);
			}
			else {
				handlePlacementCursor(ability, uiAreaOfEffect);
			}
			return null;
		}

		@Override
		public Void accept(final GenericNoIconAbility ability) {
			// this should probably never happen
			handleTargetCursor(ability);
			return null;
		}

		@Override
		public Void accept(final CBuff ability) {
			// this should probably never happen
			return null;
		}

		@Override
		public Void accept(final CAbilityReturnResources ability) {
			// this should probably never happen
			handleTargetCursor(ability);
			return null;
		}

		@Override
		public Void accept(final CAbilityNeutralBuilding ability) {
			// this should probably never happen
			handleTargetCursor(ability);
			return null;
		}

		@Override
		public Void accept(final CAbilityRally ability) {
			handleTargetCursor(ability);
			return null;
		}

		@Override
		public Void accept(final CAbilityHero ability) {
			handleTargetCursor(ability);
			return null;
		}

		@Override
		public Void accept(final CAbilityRoot ability) {
			handleBuildCursor(null, this.outer.activeCommandUnit.getSimulationUnit().getTypeId().getValue());
			return null;
		}

		@Override
		public Void accept(final CAbilityJass ability) {
			// TODO getting icon from type is currently inefficient
			final COrderButton orderCommandCardIcon = ability.getOrderCommandCardIcon(
					this.outer.war3MapViewer.simulation, this.outer.selectedUnit.getSimulationUnit(),
					this.outer.activeCommandOrderId);
			final OrderButtonUI renderPeer = this.outer.war3MapViewer.getAbilityDataUI()
					.getRenderPeer(orderCommandCardIcon);
			if (renderPeer.getMouseTargetRadius() > 0) {
				handlePlacementCursor(ability, renderPeer.getMouseTargetRadius());
			}
			else if (renderPeer.getPreviewBuildUnitId() != null) {
				handleBuildCursor(null, renderPeer.getPreviewBuildUnitId().getValue());
			}
			else {
				handleTargetCursor(ability);
			}
			return null;
		}

		private void handleTargetCursor(final CAbility ability) {
			if (this.outer.cursorModelInstance != null) {
				this.outer.cursorModelInstance.detach();
				this.outer.cursorModelInstance = null;
				this.outer.cursorFrame.setVisible(true);
			}
			this.outer.cursorFrame.setSequence("Target");
		}

		private void handleBuildCursor(final AbstractCAbilityBuild ability) {
			handleBuildCursor(ability, this.outer.activeCommandOrderId);
		}

		private void handleBuildCursor(final AbstractCAbilityBuild ability, final int previewBuildUnitId) {
			boolean justLoaded = false;
			final War3MapViewer viewer = this.outer.war3MapViewer;
			if (this.outer.cursorModelInstance == null) {
				final War3ID buildingTypeId = new War3ID(previewBuildUnitId);
				this.outer.cursorBuildingUnitType = viewer.simulation.getUnitData().getUnitType(buildingTypeId);
				final MdxModel model = viewer.getUnitTypeData(buildingTypeId).getModel();
				this.outer.cursorModelInstance = (MdxComplexInstance) model.addInstance();
//				this.outer.cursorModelInstance.setVertexColor(new float[] { 1, 1, 1, 0.5f });
				final int playerColorIndex = viewer.simulation
						.getPlayer(this.outer.activeCommandUnit.getSimulationUnit().getPlayerIndex()).getColor();
				this.outer.cursorModelInstance.setTeamColor(playerColorIndex);
				this.outer.cursorModelInstance.rotate(RenderUnit.tempQuat.setFromAxis(RenderMathUtils.VEC3_UNIT_Z,
						viewer.simulation.getGameplayConstants().getBuildingAngle()));
				final float scalingValue = viewer.getUnitTypeData(buildingTypeId).getScalingValue();
				this.outer.cursorModelInstance.scale(new float[] { scalingValue, scalingValue, scalingValue });
				this.outer.cursorModelInstance.setAnimationSpeed(0f);
				justLoaded = true;
				final CUnitType buildingUnitType = this.outer.cursorBuildingUnitType;
				this.outer.cursorModelPathing = buildingUnitType.getBuildingPathingPixelMap();

				if (this.outer.cursorModelPathing != null) {
					this.outer.cursorModelUnderneathPathingRedGreenPixmap = new Pixmap(
							this.outer.cursorModelPathing.getWidth(), this.outer.cursorModelPathing.getHeight(),
							Format.RGBA8888);
					this.outer.cursorModelUnderneathPathingRedGreenPixmap.setBlending(Blending.None);
					this.outer.cursorModelUnderneathPathingRedGreenPixmapTextureData = new PixmapTextureData(
							this.outer.cursorModelUnderneathPathingRedGreenPixmap, Format.RGBA8888, false, false);
					this.outer.cursorModelUnderneathPathingRedGreenPixmapTexture = new Texture(
							this.outer.cursorModelUnderneathPathingRedGreenPixmapTextureData);
					final ViewerTextureRenderable greenPixmap = new ViewerTextureRenderableGdxViewerTextureRenderable(
							this.outer.cursorModelUnderneathPathingRedGreenPixmapTexture);
					this.outer.cursorModelUnderneathPathingRedGreenSplatModel = new SplatModel(Gdx.gl30, greenPixmap,
							new ArrayList<>(), viewer.terrain.centerOffset, new ArrayList<>(), true, false, true,
							false);
					this.outer.cursorModelUnderneathPathingRedGreenSplatModel.color[3] = 0.20f;
				}
			}
			viewer.getClickLocation(this.outer.clickLocationTemp, this.baseMouseX, Gdx.graphics.getHeight() - this.baseMouseY,
					false, false);
			if (this.outer.cursorModelPathing != null) {
				this.outer.clickLocationTemp.x = (float) Math.floor(this.outer.clickLocationTemp.x / 64f) * 64f;
				this.outer.clickLocationTemp.y = (float) Math.floor(this.outer.clickLocationTemp.y / 64f) * 64f;
				if (((this.outer.cursorModelPathing.getWidth() / 2) % 2) == 1) {
					this.outer.clickLocationTemp.x += 32f;
				}
				if (((this.outer.cursorModelPathing.getHeight() / 2) % 2) == 1) {
					this.outer.clickLocationTemp.y += 32f;
				}
				this.outer.clickLocationTemp.z = viewer.terrain.getGroundHeight(this.outer.clickLocationTemp.x, this.outer.clickLocationTemp.y);

				final int cursorWidthCells = this.outer.cursorModelPathing.getWidth();
				final int halfCursorWidthCells = cursorWidthCells / 2;
				final float halfRenderWidth = cursorWidthCells * 16;
				final int cursorHeightCells = this.outer.cursorModelPathing.getHeight();
				final int halfCursorHeightCells = cursorHeightCells / 2;
				final float halfRenderHeight = cursorHeightCells * 16;
				final PathingGrid pathingGrid = viewer.simulation.getPathingGrid();
				boolean blockAll = false;
				final int cellX = pathingGrid.getCellX(this.outer.clickLocationTemp.x);
				final int cellY = pathingGrid.getCellY(this.outer.clickLocationTemp.y);
				if ((cellX < halfCursorWidthCells) || (cellX > (pathingGrid.getWidth() - halfCursorWidthCells))
						|| (cellY < halfCursorHeightCells)
						|| (cellY > (pathingGrid.getHeight() - halfCursorHeightCells))) {
					blockAll = true;
				}
				final boolean canBeBuiltOnThem = this.outer.cursorBuildingUnitType.isCanBeBuiltOnThem();
				if (canBeBuiltOnThem) {
					viewer.simulation.getWorldCollision().enumBuildingsAtPoint(this.outer.clickLocationTemp.x, this.outer.clickLocationTemp.y,
							this.outer.buildOnBuildingIntersector.reset(this.outer.clickLocationTemp.x, this.outer.clickLocationTemp.y));
					blockAll = this.outer.buildOnBuildingIntersector.getUnitToBuildOn() == null;
				}
				if (blockAll) {
					for (int i = 0; i < this.outer.cursorModelUnderneathPathingRedGreenPixmap.getWidth(); i++) {
						for (int j = 0; j < this.outer.cursorModelUnderneathPathingRedGreenPixmap.getHeight(); j++) {
							this.outer.cursorModelUnderneathPathingRedGreenPixmap.drawPixel(i,
									this.outer.cursorModelUnderneathPathingRedGreenPixmap.getHeight() - 1 - j,
									Color.rgba8888(1, 0, 0, 1.0f));
						}
					}
				}
				else if (!canBeBuiltOnThem) {
					for (int i = 0; i < this.outer.cursorModelUnderneathPathingRedGreenPixmap.getWidth(); i++) {
						for (int j = 0; j < this.outer.cursorModelUnderneathPathingRedGreenPixmap.getHeight(); j++) {
							boolean blocked = false;
							final short pathing = pathingGrid.getPathing(
									(this.outer.clickLocationTemp.x + (i * 32)) - halfRenderWidth,
									(this.outer.clickLocationTemp.y + (j * 32)) - halfRenderHeight);
							for (final CBuildingPathingType preventedType : this.outer.cursorBuildingUnitType
									.getPreventedPathingTypes()) {
								if (PathingFlags.isPathingFlag(pathing, preventedType)) {
									blocked = true;
								}
							}
							for (final CBuildingPathingType requiredType : this.outer.cursorBuildingUnitType
									.getRequiredPathingTypes()) {
								if (!PathingFlags.isPathingFlag(pathing, requiredType)) {
									blocked = true;
								}
							}
							final int color = blocked ? Color.rgba8888(1, 0, 0, 1.0f) : Color.rgba8888(0, 1, 0, 1.0f);
							this.outer.cursorModelUnderneathPathingRedGreenPixmap.drawPixel(i,
									this.outer.cursorModelUnderneathPathingRedGreenPixmap.getHeight() - 1 - j, color);
						}
					}
				}
				else {
					for (int i = 0; i < this.outer.cursorModelUnderneathPathingRedGreenPixmap.getWidth(); i++) {
						for (int j = 0; j < this.outer.cursorModelUnderneathPathingRedGreenPixmap.getHeight(); j++) {
							this.outer.cursorModelUnderneathPathingRedGreenPixmap.drawPixel(i,
									this.outer.cursorModelUnderneathPathingRedGreenPixmap.getHeight() - 1 - j,
									Color.rgba8888(0, 1, 0, 1.0f));
						}
					}
				}
				this.outer.cursorModelUnderneathPathingRedGreenPixmapTexture
						.load(this.outer.cursorModelUnderneathPathingRedGreenPixmapTextureData);

				if (justLoaded) {
					viewer.terrain.addSplatBatchModel(this.outer.BUILDING_PATHING_PREVIEW_KEY,
							this.outer.cursorModelUnderneathPathingRedGreenSplatModel);
					this.outer.placementCursor = this.outer.cursorModelUnderneathPathingRedGreenSplatModel.add(
							this.outer.clickLocationTemp.x - halfRenderWidth, this.outer.clickLocationTemp.y - halfRenderHeight,
							this.outer.clickLocationTemp.x + halfRenderWidth, this.outer.clickLocationTemp.y + halfRenderHeight, 10,
							viewer.terrain.centerOffset);
				}
				this.outer.placementCursor.setLocation(this.outer.clickLocationTemp.x, this.outer.clickLocationTemp.y,
						viewer.terrain.centerOffset);
			}
			this.outer.cursorModelInstance.setLocation(this.outer.clickLocationTemp);
			SequenceUtils.randomSequence(this.outer.cursorModelInstance, PrimaryTag.STAND);
			this.outer.cursorFrame.setVisible(false);
			if (justLoaded) {
				this.outer.cursorModelInstance.setScene(viewer.worldScene);
			}
		}

		private void handlePlacementCursor(final CAbility ability, final float radius) {
			final War3MapViewer viewer = this.outer.war3MapViewer;
			viewer.getClickLocation(this.outer.clickLocationTemp, this.baseMouseX, Gdx.graphics.getHeight() - this.baseMouseY,
					false, true); // TODO change this to true once the placement cursor can draw over water, which
			// it should upgrade to do probs
			if (this.outer.placementCursor == null) {
				this.outer.placementCursor = viewer.terrain.addUberSplat(
						this.outer.rootFrame.getSkinField("PlacementCursor"), this.outer.clickLocationTemp.x,
						this.outer.clickLocationTemp.y, 10, radius, true, true, true, true);
			}
			this.outer.placementCursor.setLocation(this.outer.clickLocationTemp.x, this.outer.clickLocationTemp.y,
					viewer.terrain.centerOffset);
			this.outer.cursorFrame.setVisible(false);
		}
	}
