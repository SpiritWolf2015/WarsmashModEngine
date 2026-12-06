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

public class MeleeUIMainPart3 {
	public int BUFF_DISPLAY_MAX;
	public float buildTimeIndicatorWidth;
	public float infoPanelUnitDetailWidth;
	public float buildTimeIndicatorHeight;
	public final MeleeUI outer;
	public MeleeUIMainPart3(final MeleeUI outer, final int BUFF_DISPLAY_MAX, final float buildTimeIndicatorWidth, final float infoPanelUnitDetailWidth, final float buildTimeIndicatorHeight) {
		this.outer = outer;
		this.BUFF_DISPLAY_MAX = BUFF_DISPLAY_MAX;
		this.buildTimeIndicatorWidth = buildTimeIndicatorWidth;
		this.infoPanelUnitDetailWidth = infoPanelUnitDetailWidth;
		this.buildTimeIndicatorHeight = buildTimeIndicatorHeight;

	}

	public void run() {

		this.outer.rootFrame.remove(this.outer.smashBuffStatusBar);
		this.outer.simpleInfoPanelUnitDetail.add(this.outer.smashBuffStatusBar);
		this.outer.smashBuffStatusBar.setHeight(GameUI.convertY(this.outer.uiViewport, 0.01f));
		this.outer.smashBuffStatusBar.addAnchor(new AnchorDefinition(FramePoint.BOTTOMLEFT,
				GameUI.convertX(this.outer.uiViewport, 0.03f), GameUI.convertY(this.outer.uiViewport, 0.003f)));
		this.outer.smashBuffStatusBar.setWidth(GameUI.convertX(this.outer.uiViewport, 0.035f));
		this.outer.rootFrame.setDecoratedText(this.outer.smashBuffStatusBar, "COLON_STATUS");
		UIFrame buffBarPreviousFrame = this.outer.smashBuffStatusBar;
		for (int i = 0; i < BUFF_DISPLAY_MAX; i++) {
			final BuffBarIcon buffBarIcon = new BuffBarIcon("SmashBuffStatusBarIcon" + i,
					this.outer.simpleInfoPanelUnitDetail);
			buffBarIcon.setWidth(GameUI.convertX(this.outer.uiViewport, 0.015f));
			buffBarIcon.setHeight(GameUI.convertY(this.outer.uiViewport, 0.015f));
			final TextureFrame barIconTex = new TextureFrame("SmashBuffStatusBarIcon" + i + "Texture", buffBarIcon,
					false, TextureFrame.DEFAULT_TEX_COORDS);
			barIconTex.setSetAllPoints(true);
			buffBarIcon.setIconFrame(barIconTex);
			this.outer.simpleInfoPanelUnitDetail.add(buffBarIcon);
//			this.outer.rootFrame.add(buffBarIcon);
			buffBarIcon.addSetPoint(new SetPoint(FramePoint.LEFT, buffBarPreviousFrame, FramePoint.RIGHT,
					GameUI.convertX(this.outer.uiViewport, 0.001f), 0));
			buffBarPreviousFrame = buffBarIcon;
			this.outer.buffBarIcons[i] = buffBarIcon;
		}

		// Create Simple Info Panel Building Detail
		this.outer.simpleInfoPanelBuildingDetail = this.outer.rootFrame.createSimpleFrame("SimpleInfoPanelBuildingDetail",
				this.outer.smashSimpleInfoPanel, 0);
		this.outer.simpleBuildingNameValue = (StringFrame) this.outer.rootFrame.getFrameByName("SimpleBuildingNameValue", 0);
		this.outer.simpleBuildingDescriptionValue = (StringFrame) this.outer.rootFrame
				.getFrameByName("SimpleBuildingDescriptionValue", 0);
		this.outer.simpleBuildingBuildingActionLabel = (StringFrame) this.outer.rootFrame
				.getFrameByName("SimpleBuildingActionLabel", 0);
		this.outer.simpleBuildingBuildTimeIndicator = (SimpleStatusBarFrame) this.outer.rootFrame
				.getFrameByName("SimpleBuildTimeIndicator", 0);
		final TextureFrame simpleBuildingBuildTimeIndicatorBar = this.outer.simpleBuildingBuildTimeIndicator.getBarFrame();
		simpleBuildingBuildTimeIndicatorBar.setTexture("SimpleBuildTimeIndicator", this.outer.rootFrame);
		final TextureFrame simpleBuildingBuildTimeIndicatorBorder = this.outer.simpleBuildingBuildTimeIndicator
				.getBorderFrame();
		simpleBuildingBuildTimeIndicatorBorder.setTexture("SimpleBuildTimeIndicatorBorder", this.outer.rootFrame);
		this.outer.simpleBuildingBuildTimeIndicator.setWidth(buildTimeIndicatorWidth);
		this.outer.simpleBuildingBuildTimeIndicator.setHeight(buildTimeIndicatorHeight);
		this.outer.simpleInfoPanelBuildingDetail.setVisible(false);
		this.outer.simpleBuildQueueBackdrop = (TextureFrame) this.outer.rootFrame.getFrameByName("SimpleBuildQueueBackdrop", 0);
		this.outer.simpleBuildQueueBackdrop.setWidth(infoPanelUnitDetailWidth);
		this.outer.simpleBuildQueueBackdrop.setHeight(infoPanelUnitDetailWidth * 0.5f);
		this.outer.simpleBuildQueueBackdrop.setVisible(false);

		// Create Simple Info Panel Item Detail
		this.outer.simpleInfoPanelItemDetail = this.outer.rootFrame.createSimpleFrame("SimpleInfoPanelItemDetail",
				this.outer.smashSimpleInfoPanel, 0);
		this.outer.simpleItemNameValue = (StringFrame) this.outer.rootFrame.getFrameByName("SimpleItemNameValue", 0);
		this.outer.simpleItemDescriptionValue = (StringFrame) this.outer.rootFrame.getFrameByName("SimpleItemDescriptionValue", 0);
		this.outer.simpleInfoPanelItemDetail.setVisible(false);

		// Create Simple Info Panel Destructable Detail
		this.outer.simpleInfoPanelDestructableDetail = this.outer.rootFrame.createSimpleFrame("SimpleInfoPanelDestructableDetail",
				this.outer.smashSimpleInfoPanel, 0);
		this.outer.simpleDestructableNameValue = (StringFrame) this.outer.rootFrame.getFrameByName("SimpleDestructableNameValue",
				0);
		this.outer.simpleInfoPanelDestructableDetail.setVisible(false);

		this.outer.queueIconFrames[0] = new QueueIcon("SmashBuildQueueIcon0", this.outer.smashSimpleInfoPanel, this.outer, 0);
		final TextureFrame queueIconFrameBackdrop0 = new TextureFrame("SmashBuildQueueIcon0Backdrop",
				this.outer.queueIconFrames[0], false, new Vector4Definition(0, 1, 0, 1));
		queueIconFrameBackdrop0
				.addSetPoint(new SetPoint(FramePoint.CENTER, this.outer.queueIconFrames[0], FramePoint.CENTER, 0, 0));
		this.outer.queueIconFrames[0].set(queueIconFrameBackdrop0);
		this.outer.queueIconFrames[0]
				.addSetPoint(new SetPoint(FramePoint.CENTER, this.outer.smashSimpleInfoPanel, FramePoint.BOTTOMLEFT,
						(infoPanelUnitDetailWidth * (15 + 19f)) / 256, (infoPanelUnitDetailWidth * (66 + 19f)) / 256));
		this.outer.frontQueueIconWidth = (infoPanelUnitDetailWidth * 38) / 256;
		this.outer.queueIconFrames[0].setWidth(this.outer.frontQueueIconWidth);
		this.outer.queueIconFrames[0].setHeight(this.outer.frontQueueIconWidth);
		queueIconFrameBackdrop0.setWidth(this.outer.frontQueueIconWidth);
		queueIconFrameBackdrop0.setHeight(this.outer.frontQueueIconWidth);
		this.outer.smashSimpleInfoPanel.add(this.outer.queueIconFrames[0]);

		for (int i = 1; i < this.outer.queueIconFrames.length; i++) {
			this.outer.queueIconFrames[i] = new QueueIcon("SmashBuildQueueIcon" + i, this.outer.smashSimpleInfoPanel, this.outer, i);
			final TextureFrame queueIconFrameBackdrop = new TextureFrame("SmashBuildQueueIcon" + i + "Backdrop",
					this.outer.queueIconFrames[i], false, new Vector4Definition(0, 1, 0, 1));
			this.outer.queueIconFrames[i].set(queueIconFrameBackdrop);
			queueIconFrameBackdrop
					.addSetPoint(new SetPoint(FramePoint.CENTER, this.outer.queueIconFrames[i], FramePoint.CENTER, 0, 0));
			this.outer.queueIconFrames[i].addSetPoint(new SetPoint(FramePoint.CENTER, this.outer.smashSimpleInfoPanel,
					FramePoint.BOTTOMLEFT, (infoPanelUnitDetailWidth * (13 + 14.5f + (40 * (i - 1)))) / 256,
					(infoPanelUnitDetailWidth * (24 + 14.5f)) / 256));
			final float queueIconWidth = (infoPanelUnitDetailWidth * 29) / 256;
			this.outer.queueIconFrames[i].setWidth(queueIconWidth);
			this.outer.queueIconFrames[i].setHeight(queueIconWidth);
			queueIconFrameBackdrop.setWidth(queueIconWidth);
			queueIconFrameBackdrop.setHeight(queueIconWidth);
			this.outer.smashSimpleInfoPanel.add(this.outer.queueIconFrames[i]);
		}
		this.outer.selectWorkerInsideFrame = new QueueIcon("SmashBuildQueueWorkerIcon", this.outer.smashSimpleInfoPanel, this.outer, 1);
		final TextureFrame selectWorkerInsideIconFrameBackdrop = new TextureFrame("SmashBuildQueueWorkerIconBackdrop",
				this.outer.selectWorkerInsideFrame, false, new Vector4Definition(0, 1, 0, 1));
		this.outer.selectWorkerInsideFrame.set(selectWorkerInsideIconFrameBackdrop);
		selectWorkerInsideIconFrameBackdrop
				.addSetPoint(new SetPoint(FramePoint.CENTER, this.outer.selectWorkerInsideFrame, FramePoint.CENTER, 0, 0));
		this.outer.selectWorkerInsideFrame
				.addSetPoint(new SetPoint(FramePoint.TOPLEFT, this.outer.queueIconFrames[1], FramePoint.TOPLEFT, 0, 0));
		this.outer.selectWorkerInsideFrame.setWidth(this.outer.frontQueueIconWidth);
		this.outer.selectWorkerInsideFrame.setHeight(this.outer.frontQueueIconWidth);
		selectWorkerInsideIconFrameBackdrop.setWidth(this.outer.frontQueueIconWidth);
		selectWorkerInsideIconFrameBackdrop.setHeight(this.outer.frontQueueIconWidth);
		this.outer.smashSimpleInfoPanel.add(this.outer.selectWorkerInsideFrame);

		final int halfSelectionMaxSize = this.outer.selectedUnitFrames.length / 3;
		for (int i = 0; i < this.outer.selectedUnitFrames.length; i++) {
			{
				final FilterModeTextureFrame selectedSubgroupHighlightBackdrop = new FilterModeTextureFrame(
						"SmashMultiSelectUnitIconHighlightBackdrop", this.outer.smashSimpleInfoPanel, true,
						new Vector4Definition(0, 1, 0, 1));
				selectedSubgroupHighlightBackdrop.setFilterMode(MdlxLayerFilterMode2.ADDITIVE);
				this.outer.selectedUnitHighlightBackdrop[i] = selectedSubgroupHighlightBackdrop;
				selectedSubgroupHighlightBackdrop.setTexture("SelectedSubgroupHighlight", this.outer.rootFrame);
				selectedSubgroupHighlightBackdrop.setWidth(this.outer.frontQueueIconWidth * 1.37f);
				selectedSubgroupHighlightBackdrop.setHeight(this.outer.frontQueueIconWidth * 1.75f);
				selectedSubgroupHighlightBackdrop.setColor(1.0f, 1.0f, 0.0f, 1.0f);
				this.outer.smashSimpleInfoPanel.add(selectedSubgroupHighlightBackdrop);
				selectedSubgroupHighlightBackdrop
						.addSetPoint(new SetPoint(FramePoint.TOPLEFT, this.outer.smashSimpleInfoPanel, FramePoint.TOPLEFT,
								((-this.outer.frontQueueIconWidth * .37f) / 2) + (this.outer.frontQueueIconWidth * .10f)
										+ (this.outer.frontQueueIconWidth * 1.10f * (i % halfSelectionMaxSize)),
								(((this.outer.frontQueueIconWidth * .37f) / 2) + (this.outer.frontQueueIconWidth * -.75f))
										- (this.outer.frontQueueIconWidth * 1.5f * (i / halfSelectionMaxSize))));
			}
			{
				final TextureFrame cargoBackdrop = new TextureFrame("SmashCargoBackdrop", this.outer.smashSimpleInfoPanel,
						true, new Vector4Definition(0, 1, 0, 1));
				cargoBackdrop.setVisible(false);
				this.outer.cargoBackdrop[i] = cargoBackdrop;
				cargoBackdrop.setTexture("CargoBackdrop", this.outer.rootFrame);
				cargoBackdrop.setWidth(this.outer.frontQueueIconWidth * 1.37f);
				cargoBackdrop.setHeight(this.outer.frontQueueIconWidth * 1.75f);
				cargoBackdrop.setColor(1.0f, 1.0f, 0.0f, 1.0f);
				this.outer.smashSimpleInfoPanel.add(cargoBackdrop);
				cargoBackdrop
						.addSetPoint(new SetPoint(FramePoint.TOPLEFT, this.outer.smashSimpleInfoPanel, FramePoint.TOPLEFT,
								((-this.outer.frontQueueIconWidth * .37f) / 2) + (this.outer.frontQueueIconWidth * .0f)
										+ (this.outer.frontQueueIconWidth * 1.20f * (i % halfSelectionMaxSize)),
								(((this.outer.frontQueueIconWidth * .37f) / 2) + (this.outer.frontQueueIconWidth * -.75f))
										- (this.outer.frontQueueIconWidth * 1.5f * (i / halfSelectionMaxSize))));
			}
		}
		this.outer.cargoClickListener = new MeleeUIAnon702(this.outer);
		this.outer.multiSelectClickListener = new MeleeUIAnon701(this.outer);
		for (int i = 0; i < this.outer.selectedUnitFrames.length; i++) {
			this.outer.selectedUnitFrames[i] = new MultiSelectionIcon("SmashMultiSelectUnitIcon", this.outer.smashSimpleInfoPanel,
					this.outer.multiSelectClickListener, i);
			final TextureFrame multiSelectUnitIconFrameBackdrop = new TextureFrame("SmashMultiSelectUnitIconBackdrop",
					this.outer.selectedUnitFrames[i], false, new Vector4Definition(0, 1, 0, 1));

			final SimpleStatusBarFrame hpBarFrame = new SimpleStatusBarFrame(
					"SmashMultiSelectHpBar" + this.outer.hpBarFrameIndex, this.outer.smashSimpleInfoPanel, true, true, 3.0f);
			hpBarFrame.getBarFrame().setTexture("SimpleHpBarConsole", this.outer.rootFrame);
			hpBarFrame.getBorderFrame().setTexture("Textures\\Black32.blp", this.outer.rootFrame);
			hpBarFrame.setWidth(this.outer.frontQueueIconWidth);
			hpBarFrame.setHeight(this.outer.frontQueueIconWidth * MultiSelectionIcon.HP_BAR_HEIGHT_RATIO);
			hpBarFrame.addSetPoint(new SetPoint(FramePoint.TOP, multiSelectUnitIconFrameBackdrop, FramePoint.BOTTOM, 0,
					-this.outer.frontQueueIconWidth * MultiSelectionIcon.HP_BAR_SPACING_RATIO));

			final SimpleStatusBarFrame manaBarFrame = new SimpleStatusBarFrame(
					"SmashMultiSelectManaBar" + this.outer.hpBarFrameIndex, this.outer.smashSimpleInfoPanel, true, true, 3.0f);
			manaBarFrame.getBarFrame().setTexture("SimpleManaBarConsole", this.outer.rootFrame);
			manaBarFrame.getBorderFrame().setTexture("Textures\\Black32.blp", this.outer.rootFrame);
			manaBarFrame.setWidth(this.outer.frontQueueIconWidth);
			manaBarFrame.setHeight(this.outer.frontQueueIconWidth * MultiSelectionIcon.HP_BAR_HEIGHT_RATIO);
			manaBarFrame.addSetPoint(new SetPoint(FramePoint.TOP, hpBarFrame, FramePoint.BOTTOM, 0,
					-this.outer.frontQueueIconWidth * MultiSelectionIcon.HP_BAR_SPACING_RATIO));
			manaBarFrame.getBarFrame().setColor(0f, 0f, 1f, 1f);

			this.outer.selectedUnitFrames[i].set(multiSelectUnitIconFrameBackdrop, hpBarFrame, manaBarFrame);
			multiSelectUnitIconFrameBackdrop
					.addSetPoint(new SetPoint(FramePoint.CENTER, this.outer.selectedUnitFrames[i], FramePoint.CENTER, 0, 0));
			this.outer.selectedUnitFrames[i]
					.addSetPoint(new SetPoint(FramePoint.TOPLEFT, this.outer.smashSimpleInfoPanel, FramePoint.TOPLEFT,
							(this.outer.frontQueueIconWidth * .10f)
									+ (this.outer.frontQueueIconWidth * 1.10f * (i % halfSelectionMaxSize)),
							(this.outer.frontQueueIconWidth * -.75f)
									- (this.outer.frontQueueIconWidth * 1.5f * (i / halfSelectionMaxSize))));
			this.outer.selectedUnitFrames[i].setWidth(this.outer.frontQueueIconWidth);
			this.outer.selectedUnitFrames[i].setHeight(this.outer.frontQueueIconWidth);
			multiSelectUnitIconFrameBackdrop.setWidth(this.outer.frontQueueIconWidth);
			multiSelectUnitIconFrameBackdrop.setHeight(this.outer.frontQueueIconWidth);
			this.outer.smashSimpleInfoPanel.add(this.outer.selectedUnitFrames[i]);

			this.outer.selectedUnitFrames[i].setVisible(false);
		}
		new MeleeUIMainPart2(this.outer, this.outer.COMMAND_CARD_HEIGHT, this.outer.INVENTORY_WIDTH, this.outer.COMMAND_CARD_WIDTH, this.outer.INVENTORY_HEIGHT, this.outer.LOGGER, this.outer.DEFAULT_INVENTORY_ICON_WIDTH, this.outer.DEFAULT_COMMAND_CARD_ICON_WIDTH, halfSelectionMaxSize).run();
	}
}
