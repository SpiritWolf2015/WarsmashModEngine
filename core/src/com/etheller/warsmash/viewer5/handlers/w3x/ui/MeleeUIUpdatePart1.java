package com.etheller.warsmash.viewer5.handlers.w3x.ui;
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

public class MeleeUIUpdatePart1 {
	public Vector2 screenCoordsVector;
	public int mouseX;
	public float deltaTime;
	public int mouseY;
	public boolean up;
	public int baseMouseY;
	public boolean right;
	public boolean left;
	public int baseMouseX;
	public String BUILDING_PATHING_PREVIEW_KEY;
	public boolean down;
	public long WORLD_FRAME_MESSAGE_FADE_DURATION;
	public final MeleeUI outer;
	public MeleeUIUpdatePart1(final MeleeUI outer, final Vector2 screenCoordsVector, final int mouseX, final float deltaTime, final int mouseY) {
		this.outer = outer;
		this.WORLD_FRAME_MESSAGE_FADE_DURATION = WORLD_FRAME_MESSAGE_FADE_DURATION;

		this.up = up;
		this.baseMouseY = baseMouseY;
		this.right = right;
		this.left = left;
		this.baseMouseX = baseMouseX;
		this.BUILDING_PATHING_PREVIEW_KEY = BUILDING_PATHING_PREVIEW_KEY;
		this.down = down;

		this.screenCoordsVector = screenCoordsVector;
		this.mouseX = mouseX;
		this.deltaTime = deltaTime;
		this.mouseY = mouseY;

	}

	public void run() {

		if (!this.outer.allowDrag) {
			if ((this.outer.mouseOverUnit != null) && this.outer.isUnitSelectable(this.outer.mouseOverUnit)) {
				final SimpleStatusBarFrame simpleStatusBarFrame = this.outer.getHpBar();
				this.outer.positionHealthBar(simpleStatusBarFrame, this.outer.mouseOverUnit, 1.0f);
				if (this.outer.mouseOverUnit instanceof RenderUnit) {
					final RenderUnit renderUnit = (RenderUnit) this.outer.mouseOverUnit;
					if (renderUnit.getSimulationUnit().getMaximumMana() > 0) {
						final SimpleStatusBarFrame simpleStatusManaBarFrame = this.outer.getHpBar();
						this.outer.positionManaBar(simpleStatusManaBarFrame, renderUnit, 1.0f);
					}
				}
				final String hoverTipTextValue = this.outer.getWorldFrameHoverTipText(this.outer.war3MapViewer.simulation,
						this.outer.mouseOverUnit);
				this.outer.hovertipFrame.setVisible(hoverTipTextValue != null);
				if (hoverTipTextValue != null) {
					this.outer.rootFrame.setText(this.outer.hovertipText, hoverTipTextValue);
					final float predictedViewportHeight = this.outer.hovertipText.getPredictedViewportHeight()
							+ GameUI.convertY(this.outer.uiViewport, 0.009f);
					this.outer.hovertipFrame.setHeight(predictedViewportHeight);
					this.outer.hovertipFrame.setWidth(
							this.outer.hovertipText.getPredictedViewportWidth() + GameUI.convertX(this.outer.uiViewport, 0.012f));
					this.outer.hovertipFrame.positionBounds(this.outer.rootFrame, this.outer.uiViewport);
					this.outer.hovertipFrame.addSetPoint(new SetPoint(FramePoint.BOTTOM, simpleStatusBarFrame, FramePoint.TOP,
							0, GameUI.convertY(this.outer.uiViewport, 0.003f)));
				}
				if (this.outer.mouseOverUnit.getSimulationWidget().isInvulnerable()
						|| (this.outer.mouseOverUnit instanceof RenderItem)) {
					// this.outer is a bit silly, for now I'm using it to position the "Gold" text on gold
					// mines even though they are invulnerable
					simpleStatusBarFrame.setVisible(false);
				}
			}
			else {
				this.outer.hovertipFrame.setVisible(false);
			}
		}
		else if (this.outer.draggingMouseButton == Input.Buttons.LEFT) {
			final float minDragX = Math.min(this.outer.lastMouseClickLocation.x, this.outer.lastMouseDragStart.x);
			final float minDragY = Math.min(this.outer.lastMouseClickLocation.y, this.outer.lastMouseDragStart.y);
			final float maxDragX = Math.max(this.outer.lastMouseClickLocation.x, this.outer.lastMouseDragStart.x);
			final float maxDragY = Math.max(this.outer.lastMouseClickLocation.y, this.outer.lastMouseDragStart.y);
			this.outer.tempRect.set(minDragX, minDragY, maxDragX - minDragX, maxDragY - minDragY);
			this.outer.dragSelectPreviewUnitsUpcoming.clear();
			this.outer.war3MapViewer.simulation.getWorldCollision().enumUnitsInRect(this.outer.tempRect, new MeleeUIAnon202(this.outer));
			for (final RenderUnit unit : this.outer.dragSelectPreviewUnits) {
				if (!this.outer.dragSelectPreviewUnitsUpcoming.contains(unit)) {
					this.outer.war3MapViewer.clearUnitMouseOverHighlight(unit);
				}
			}
			final Set<RenderUnit> temp = this.outer.dragSelectPreviewUnits;
			this.outer.dragSelectPreviewUnits = this.outer.dragSelectPreviewUnitsUpcoming;
			this.outer.dragSelectPreviewUnitsUpcoming = temp;
		}
		if ((this.outer.selectedUnits != null) && false) {
			for (final RenderUnit unit : this.outer.selectedUnits) {
				final SimpleStatusBarFrame simpleStatusBarFrame = this.outer.getHpBar();
				this.outer.positionHealthBar(simpleStatusBarFrame, unit, 1.0f);
			}
		}
		for (int i = this.outer.hpBarFrameIndex; i < this.outer.hpBarFrames.size(); i++) {
			this.outer.hpBarFrames.get(i).setVisible(false);
		}
		if (this.outer.simpleProgressIndicator.isVisible() && (this.outer.simpleProgressIndicatorDurationRemaining > 0)) {
			// NOTE: this.outer is some approximation, not an accurate bar visual
			this.outer.simpleProgressIndicatorDurationRemaining -= deltaTime;
			this.outer.simpleProgressIndicator
					.setValue(this.outer.simpleProgressIndicatorDurationRemaining / this.outer.simpleProgressIndicatorDurationMax);
			;
		}

		screenCoordsVector.set(mouseX, mouseY);
		this.outer.uiViewport.unproject(screenCoordsVector);
		this.outer.cursorFrame.setFramePointX(FramePoint.LEFT, screenCoordsVector.x);
		this.outer.cursorFrame.setFramePointY(FramePoint.BOTTOM, screenCoordsVector.y);

		if (this.outer.activeCommand != null) {
			if (this.outer.draggingItem != null) {
				this.outer.setCursorState(MenuCursorState.HOLD_ITEM);
			}
			else {
				this.outer.setCursorState(MenuCursorState.TARGET_CURSOR);
				this.outer.activeCommand.visit(this.outer.cursorTargetSetupVisitor.reset(baseMouseX, baseMouseY));
			}
		}
		else {
			if (this.outer.cursorModelInstance != null) {
				this.outer.cursorModelInstance.detach();
				this.outer.cursorModelInstance = null;
				this.outer.cursorFrame.setVisible(true);
			}
			if (this.outer.placementCursor != null) {
				this.outer.placementCursor.destroy(Gdx.gl30, this.outer.war3MapViewer.terrain.centerOffset);
				this.outer.placementCursor = null;
				this.outer.cursorFrame.setVisible(true);
			}
			if (this.outer.cursorModelUnderneathPathingRedGreenSplatModel != null) {
				this.outer.war3MapViewer.terrain.removeSplatBatchModel(BUILDING_PATHING_PREVIEW_KEY);
				this.outer.cursorModelUnderneathPathingRedGreenSplatModel = null;
			}
			if (down) {
				if (left) {
					this.outer.setCursorState(MenuCursorState.SCROLL_DOWN_LEFT);
				}
				else if (right) {
					this.outer.setCursorState(MenuCursorState.SCROLL_DOWN_RIGHT);
				}
				else {
					this.outer.setCursorState(MenuCursorState.SCROLL_DOWN);
				}
			}
			else if (up) {
				if (left) {
					this.outer.setCursorState(MenuCursorState.SCROLL_UP_LEFT);
				}
				else if (right) {
					this.outer.setCursorState(MenuCursorState.SCROLL_UP_RIGHT);
				}
				else {
					this.outer.setCursorState(MenuCursorState.SCROLL_UP);
				}
			}
			else if (left) {
				this.outer.setCursorState(MenuCursorState.SCROLL_LEFT);
			}
			else if (right) {
				this.outer.setCursorState(MenuCursorState.SCROLL_RIGHT);
			}
			else if (this.outer.mouseOverUnit != null) {
				if (this.outer.mouseOverUnit instanceof RenderUnit) {
					final RenderUnit mouseOverUnitUnit = (RenderUnit) this.outer.mouseOverUnit;
					final int playerIndex = mouseOverUnitUnit.getSimulationUnit().getPlayerIndex();
					if (!this.outer.localPlayer.hasAlliance(playerIndex, CAllianceType.PASSIVE)) {
						this.outer.setCursorState(MenuCursorState.SELECT, Color.RED);
					}
					else if (this.outer.localPlayer.hasAlliance(playerIndex, CAllianceType.SHARED_CONTROL)) {
						this.outer.setCursorState(MenuCursorState.SELECT, Color.GREEN);
					}
					else {
						this.outer.setCursorState(MenuCursorState.SELECT, Color.YELLOW);
					}
				}
				else {
					this.outer.setCursorState(MenuCursorState.SELECT, Color.YELLOW);
				}
			}
			else {
				this.outer.setCursorState(MenuCursorState.NORMAL);
			}
		}
		if (this.outer.selectedUnit != null) {
			this.outer.updateBuildTimeIndicators();
		}

		final float groundHeight = Math.max(
				this.outer.war3MapViewer.terrain.getGroundHeight(this.outer.cameraManager.target.x, this.outer.cameraManager.target.y),
				this.outer.war3MapViewer.terrain.getWaterHeight(this.outer.cameraManager.target.x, this.outer.cameraManager.target.y));
		this.outer.cameraManager.updateTargetZ(groundHeight);
		this.outer.cameraManager.updateCamera();
		if (this.outer.allowDrag && (this.outer.draggingMouseButton == Input.Buttons.MIDDLE)) {
			// in case camera updates while dragging mouse, update where we think mouse is
			// in 3d
			this.outer.lastMouseDragCameraTargetStart.set(this.outer.cameraManager.target);
		}

		final long currentMillis = TimeUtils.millis();
		if (currentMillis > this.outer.lastErrorMessageExpireTime) {
			this.outer.errorMessageFrame.setVisible(false);
		}
		else if (currentMillis > this.outer.lastErrorMessageFadeTime) {
			final float fadeAlpha = (this.outer.lastErrorMessageExpireTime - currentMillis)
					/ (float) WORLD_FRAME_MESSAGE_FADE_DURATION;
			this.outer.errorMessageFrame.setAlpha(fadeAlpha);
		}
		final Iterator<GameMessage> iterator = this.outer.gameMessages.iterator();
		while (iterator.hasNext()) {
			final GameMessage gameMessage = iterator.next();
			if (currentMillis > gameMessage.lastGameMessageExpireTime) {
				this.outer.rootFrame.remove(gameMessage.stringFrame);
				iterator.remove();
			}
			else if (currentMillis > gameMessage.lastGameMessageFadeTime) {
				final float fadeAlpha = (gameMessage.lastGameMessageExpireTime - currentMillis)
						/ (float) (gameMessage.lastGameMessageExpireTime - gameMessage.lastGameMessageFadeTime);
				gameMessage.stringFrame.setAlpha(fadeAlpha);
			}
		}
		this.outer.musicPlayer.update();
	}
}
