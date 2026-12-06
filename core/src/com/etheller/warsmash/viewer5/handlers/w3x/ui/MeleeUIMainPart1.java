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

public class MeleeUIMainPart1 {
	public int COMMAND_CARD_WIDTH;
	public Logger LOGGER;
	public int COMMAND_CARD_HEIGHT;
	public int commandButtonIndex;
	public float DEFAULT_COMMAND_CARD_ICON_WIDTH;
	public final MeleeUI outer;
	public MeleeUIMainPart1(final MeleeUI outer, final int COMMAND_CARD_WIDTH, final Logger LOGGER, final int COMMAND_CARD_HEIGHT, final int commandButtonIndex, final float DEFAULT_COMMAND_CARD_ICON_WIDTH) {
		this.outer = outer;
		this.COMMAND_CARD_WIDTH = COMMAND_CARD_WIDTH;
		this.LOGGER = LOGGER;
		this.COMMAND_CARD_HEIGHT = COMMAND_CARD_HEIGHT;
		this.commandButtonIndex = commandButtonIndex;
		this.DEFAULT_COMMAND_CARD_ICON_WIDTH = DEFAULT_COMMAND_CARD_ICON_WIDTH;

	}

	public void run() {

		this.outer.rootFrame.setText(this.outer.inventoryTitleFrame, this.outer.rootFrame.getTemplates().getDecoratedString("INVENTORY"));
		this.outer.inventoryTitleFrame
				.addSetPoint(new SetPoint(FramePoint.TOPLEFT, this.outer.inventoryBarFrame, FramePoint.TOPLEFT,
						GameUI.convertX(this.outer.uiViewport, 0.004f), GameUI.convertY(this.outer.uiViewport, 0.0165625f)));
		this.outer.inventoryTitleFrame.setWidth(
				GameUI.convertX(this.outer.uiViewport, WarsmashConstants.USE_NINE_ITEM_INVENTORY ? 0.101f : 0.071f));
		this.outer.inventoryTitleFrame.setHeight(GameUI.convertX(this.outer.uiViewport, 0.01125f));
		this.outer.inventoryTitleFrame.setFontShadowColor(new Color(0f, 0f, 0f, 0.9f));
		this.outer.inventoryTitleFrame.setFontShadowOffsetX(GameUI.convertX(this.outer.uiViewport, 0.001f));
		this.outer.inventoryTitleFrame.setFontShadowOffsetY(GameUI.convertY(this.outer.uiViewport, -0.001f));
		try {
			this.outer.consoleInventoryNoCapacityTexture = ImageUtils.getAnyExtensionTexture(this.outer.dataSource,
					this.outer.rootFrame.getSkinField("ConsoleInventoryNoCapacity"));
		}
		catch (final Exception exc) {
			LOGGER.catching(exc);
		}

		this.outer.inventoryCover = this.outer.rootFrame.createSimpleFrame("SmashConsoleInventoryCover", this.outer.rootFrame, 0);

		final Element fontHeights = this.outer.war3MapViewer.miscData.get("FontHeights");
		final float worldFrameMessageFontHeight = fontHeights.getFieldFloatValue("WorldFrameMessage");
		this.outer.errorMessageFrame = this.outer.rootFrame.createStringFrame("SmashErrorMessageFrame", this.outer.rootFrame,
				new Color(0xFFCC00FF), TextJustify.LEFT, TextJustify.MIDDLE, worldFrameMessageFontHeight);
		this.outer.errorMessageFrame.addAnchor(new AnchorDefinition(FramePoint.BOTTOMLEFT,
				GameUI.convertX(this.outer.uiViewport, 0.212f), GameUI.convertY(this.outer.uiViewport, 0.182f)));
		this.outer.errorMessageFrame.setWidth(GameUI.convertX(this.outer.uiViewport, 0.35f));
		this.outer.errorMessageFrame.setHeight(GameUI.convertY(this.outer.uiViewport, worldFrameMessageFontHeight));

		this.outer.errorMessageFrame.setFontShadowColor(new Color(0f, 0f, 0f, 0.9f));
		this.outer.errorMessageFrame.setFontShadowOffsetX(GameUI.convertX(this.outer.uiViewport, 0.001f));
		this.outer.errorMessageFrame.setFontShadowOffsetY(GameUI.convertY(this.outer.uiViewport, -0.001f));
		this.outer.errorMessageFrame.setVisible(false);

		this.outer.worldFrameUnitMessageFontHeight = fontHeights.getFieldFloatValue("WorldFrameUnitMessage");

		commandButtonIndex = 0;
		final BitmapFont commandCardNumberOverlayFont = this.outer.rootFrame
				.generateFont(DEFAULT_COMMAND_CARD_ICON_WIDTH * 0.25f);
		this.outer.smashCommandButtons = (SimpleFrame) this.outer.rootFrame.createFrameByType("SIMPLEFRAME", "SmashCommandButtons",
				this.outer.rootFrame, "", 0);
		for (int j = 0; j < COMMAND_CARD_HEIGHT; j++) {
			for (int i = 0; i < COMMAND_CARD_WIDTH; i++) {
				final CommandCardIcon commandCardIcon = new CommandCardIcon("SmashCommandButton_" + commandButtonIndex,
						this.outer.rootFrame, this.outer);
				this.outer.smashCommandButtons.add(commandCardIcon);
				final TextureFrame iconFrame = new TextureFrame("SmashCommandButton_" + commandButtonIndex + "_Icon",
						this.outer.rootFrame, false, null);
				final FilterModeTextureFrame activeHighlightFrame = new FilterModeTextureFrame(
						"SmashCommandButton_" + commandButtonIndex + "_ActiveHighlight", this.outer.rootFrame, true, null);
				activeHighlightFrame.setFilterMode(MdlxLayerFilterMode2.ADDALPHA);
				final TextureFrame numberOverlayFrame = new TextureFrame(
						"SmashCommandButton_" + commandButtonIndex + "_NumberOverlay", this.outer.rootFrame, true, null);
				final SpriteFrame cooldownFrame = (SpriteFrame) this.outer.rootFrame.createFrameByType("SPRITE",
						"SmashCommandButton_" + commandButtonIndex + "_Cooldown", this.outer.rootFrame, "", 0);
				final SpriteFrame autocastFrame = (SpriteFrame) this.outer.rootFrame.createFrameByType("SPRITE",
						"SmashCommandButton_" + commandButtonIndex + "_Autocast", this.outer.rootFrame, "", 0);
				commandCardIcon.addAnchor(new AnchorDefinition(FramePoint.BOTTOMLEFT,
						GameUI.convertX(this.outer.uiViewport,
								0.6175f + (WarsmashConstants.USE_NINE_ITEM_INVENTORY ? 0.0405f : 0.0f) + (0.0434f * i)),
						GameUI.convertY(this.outer.uiViewport, 0.095f - (0.044f * j))));
				commandCardIcon.setWidth(GameUI.convertX(this.outer.uiViewport, DEFAULT_COMMAND_CARD_ICON_WIDTH));
				commandCardIcon.setHeight(GameUI.convertY(this.outer.uiViewport, DEFAULT_COMMAND_CARD_ICON_WIDTH));
				iconFrame.addSetPoint(new SetPoint(FramePoint.CENTER, commandCardIcon, FramePoint.CENTER, 0, 0));
				iconFrame.setWidth(GameUI.convertX(this.outer.uiViewport, DEFAULT_COMMAND_CARD_ICON_WIDTH));
				iconFrame.setHeight(GameUI.convertY(this.outer.uiViewport, DEFAULT_COMMAND_CARD_ICON_WIDTH));
				iconFrame.setTexture(ImageUtils.DEFAULT_ICON_PATH, this.outer.rootFrame);
				activeHighlightFrame
						.addSetPoint(new SetPoint(FramePoint.CENTER, commandCardIcon, FramePoint.CENTER, 0, 0));
				activeHighlightFrame.setWidth(GameUI.convertX(this.outer.uiViewport, DEFAULT_COMMAND_CARD_ICON_WIDTH));
				activeHighlightFrame.setHeight(GameUI.convertY(this.outer.uiViewport, DEFAULT_COMMAND_CARD_ICON_WIDTH));
				activeHighlightFrame.setTexture("CommandButtonActiveHighlight", this.outer.rootFrame);

				numberOverlayFrame.addSetPoint(
						new SetPoint(FramePoint.BOTTOMRIGHT, commandCardIcon, FramePoint.BOTTOMRIGHT, 0, 0));
				numberOverlayFrame.setWidth(GameUI.convertX(this.outer.uiViewport, DEFAULT_COMMAND_CARD_ICON_WIDTH) * 0.4f);
				numberOverlayFrame.setHeight(GameUI.convertY(this.outer.uiViewport, DEFAULT_COMMAND_CARD_ICON_WIDTH) * 0.4f);
				numberOverlayFrame.setTexture("CommandButtonNumberOverlay", this.outer.rootFrame);
				final SingleStringFrame numberOverlayStringFrame = new SingleStringFrame(
						"SmashCommandButton_NumberOverlayText", numberOverlayFrame, Color.WHITE, TextJustify.CENTER,
						TextJustify.BOTTOM, commandCardNumberOverlayFont);
//				numberOverlayStringFrame.addAnchor(new AnchorDefinition(FramePoint.CENTER, 0, 0));
				numberOverlayStringFrame.setSetAllPoints(true);
				cooldownFrame.addSetPoint(new SetPoint(FramePoint.CENTER, commandCardIcon, FramePoint.CENTER, 0, 0));
				this.outer.rootFrame.setSpriteFrameModel(cooldownFrame, this.outer.rootFrame.getSkinField("CommandButtonCooldown"));
				cooldownFrame.setWidth(GameUI.convertX(this.outer.uiViewport, DEFAULT_COMMAND_CARD_ICON_WIDTH));
				cooldownFrame.setHeight(GameUI.convertY(this.outer.uiViewport, DEFAULT_COMMAND_CARD_ICON_WIDTH));
				autocastFrame.addSetPoint(new SetPoint(FramePoint.CENTER, commandCardIcon, FramePoint.CENTER, 0, 0));
				this.outer.rootFrame.setSpriteFrameModel(autocastFrame, this.outer.rootFrame.getSkinField("CommandButtonAutocast"));
				autocastFrame.setWidth(GameUI.convertX(this.outer.uiViewport, DEFAULT_COMMAND_CARD_ICON_WIDTH));
				autocastFrame.setHeight(GameUI.convertY(this.outer.uiViewport, DEFAULT_COMMAND_CARD_ICON_WIDTH));
				commandCardIcon.set(iconFrame, activeHighlightFrame, cooldownFrame, autocastFrame, numberOverlayFrame,
						numberOverlayStringFrame);
				this.outer.commandCard[j][i] = commandCardIcon;
				commandCardIcon.clear();
				commandButtonIndex++;
			}
		}

		this.outer.tooltipFrame = this.outer.rootFrame.createFrame("SmashToolTip", this.outer.rootFrame, 0, 0);
		this.outer.tooltipFrame.addAnchor(new AnchorDefinition(FramePoint.BOTTOMRIGHT, GameUI.convertX(this.outer.uiViewport, 0.f),
				GameUI.convertY(this.outer.uiViewport, 0.176f)));
		this.outer.tooltipFrame.setWidth(GameUI.convertX(this.outer.uiViewport, 0.280f));
		this.outer.tooltipText = (StringFrame) this.outer.rootFrame.getFrameByName("SmashToolTipText", 0);
		this.outer.tooltipText.setWidth(GameUI.convertX(this.outer.uiViewport, 0.274f));
		this.outer.tooltipText.addAnchor(new AnchorDefinition(FramePoint.TOPLEFT, GameUI.convertX(this.outer.uiViewport, 0.003f),
				GameUI.convertY(this.outer.uiViewport, -0.003f)));
		this.outer.tooltipFrame.setVisible(false);

		this.outer.hovertipFrame = this.outer.rootFrame.createFrame("SmashHoverTip", this.outer.rootFrame, 0, 0);
		this.outer.hovertipText = (StringFrame) this.outer.rootFrame.getFrameByName("SmashHoverTipText", 0);
		this.outer.hovertipText.setWidth(GameUI.convertX(this.outer.uiViewport, 0.274f));
		this.outer.hovertipText.addAnchor(new AnchorDefinition(FramePoint.TOPLEFT, GameUI.convertX(this.outer.uiViewport, 0.006f),
				GameUI.convertY(this.outer.uiViewport, -0.006f)));
		this.outer.hovertipFrame.setVisible(false);

		this.outer.tooltipUberTipText = (StringFrame) this.outer.rootFrame.getFrameByName("SmashUberTipText", 0);
		this.outer.tooltipUberTipText.setWidth(GameUI.convertX(this.outer.uiViewport, 0.274f));
		this.outer.uberTipNoResourcesSetPoint = new SetPoint(FramePoint.TOPLEFT, this.outer.tooltipText, FramePoint.BOTTOMLEFT, 0,
				GameUI.convertY(this.outer.uiViewport, -0.004f));
		this.outer.uberTipWithResourcesSetPoint = new SetPoint(FramePoint.TOPLEFT, this.outer.tooltipText, FramePoint.BOTTOMLEFT, 0,
				GameUI.convertY(this.outer.uiViewport, -0.014f));
		this.outer.tooltipUberTipText.addSetPoint(this.outer.uberTipNoResourcesSetPoint);
		this.outer.tooltipResourceFrames = new UIFrame[ResourceType.VALUES.length];
		this.outer.tooltipResourceIconFrames = new TextureFrame[ResourceType.VALUES.length];
		this.outer.tooltipResourceTextFrames = new StringFrame[ResourceType.VALUES.length];
		for (int i = 0; i < this.outer.tooltipResourceFrames.length; i++) {
			this.outer.tooltipResourceFrames[i] = this.outer.rootFrame.createFrame("SmashToolTipIconResource", this.outer.tooltipFrame, 0,
					i);
			this.outer.tooltipResourceIconFrames[i] = (TextureFrame) this.outer.rootFrame
					.getFrameByName("SmashToolTipIconResourceBackdrop", i);
			this.outer.tooltipResourceTextFrames[i] = (StringFrame) this.outer.rootFrame
					.getFrameByName("SmashToolTipIconResourceLabel", i);
			this.outer.tooltipResourceFrames[i].addSetPoint(new SetPoint(FramePoint.TOPLEFT, this.outer.tooltipText,
					FramePoint.BOTTOMLEFT, GameUI.convertX(this.outer.uiViewport, 0.004f + (0.032f * i)),
					GameUI.convertY(this.outer.uiViewport, -0.001f)));
			// have we really no better API than the below???
			((AbstractUIFrame) this.outer.tooltipFrame).add(this.outer.tooltipResourceFrames[i]);
			this.outer.rootFrame.remove(this.outer.tooltipResourceFrames[i]);
		}

		this.outer.cinematicPanel = this.outer.rootFrame.createFrame("CinematicPanel", this.outer.rootFrame, 0, 0);
		this.outer.cinematicPanel.setVisible(false);
		this.outer.cinematicSpeakerText = (StringFrame) this.outer.rootFrame.getFrameByName("CinematicSpeakerText", 0);
		this.outer.rootFrame.setText(this.outer.cinematicSpeakerText, "");
		this.outer.cinematicDialogueText = (StringFrame) this.outer.rootFrame.getFrameByName("CinematicDialogueText", 0);
		this.outer.rootFrame.setText(this.outer.cinematicDialogueText, "");
		this.outer.cinematicScenePanel = this.outer.rootFrame.getFrameByName("CinematicScenePanel", 0);
		final SpriteFrame2 cinematicPortraitSprite = (SpriteFrame2) this.outer.rootFrame.getFrameByName("CinematicPortrait",
				0);
		this.outer.cinematicPortrait = new CinematicPortrait(cinematicPortraitSprite, this.outer.cinematicScenePanel);
		this.outer.positionPortrait();

		// this.outer.tooltipFrame = this.outer.rootFrame.createFrameByType("BACKDROP",
		// "SmashToolTipBackdrop", this.outer.rootFrame, "", 0);

		this.outer.cursorFrame = (SpriteFrame) this.outer.rootFrame.createFrameByType("SPRITE", "SmashCursorFrame", this.outer.rootFrame,
				"", 0);
		this.outer.rootFrame.setSpriteFrameModel(this.outer.cursorFrame, this.outer.rootFrame.getSkinField("Cursor"));
		this.outer.cursorFrame.setSequence("Normal");
		this.outer.cursorFrame.setZDepth(1.0f);
		if (WarsmashConstants.CATCH_CURSOR) {
			Gdx.input.setCursorCatched(true);
		}
		this.outer.includeFrames = new String[] { "EscMenuBackdrop", "ScriptDialog", "SmashHoverTip", "SmashHpBar" };
		this.outer.ignoreFrames = new String[] { "SmashHoverTip", "SmashHpBar", "SmashGameMessageFrame" };

		this.outer.meleeUIMinimap = this.outer.createMinimap(this.outer.war3MapViewer);

		this.outer.meleeUIAbilityActivationReceiver = new MeleeUIAbilityActivationReceiver(
				this.outer.war3MapViewer.getLocalPlayerIndex(), new MeleeUIUiSoundLookup(this.outer));

		final MdxModel rallyModel = this.outer.war3MapViewer.loadModelMdx(this.outer.rootFrame.getSkinField("RallyIndicatorDst"));
		this.outer.rallyPointInstance = (MdxComplexInstance) rallyModel.addInstance();
		this.outer.rallyPointInstance.rotate(RenderUnit.tempQuat.setFromAxis(RenderMathUtils.VEC3_UNIT_Z,
				this.outer.war3MapViewer.simulation.getGameplayConstants().getBuildingAngle()));
		this.outer.rallyPointInstance.setSequenceLoopMode(SequenceLoopMode.ALWAYS_LOOP);
		SequenceUtils.randomStandSequence(this.outer.rallyPointInstance);
		this.outer.rallyPointInstance.hide();
		this.outer.waypointModel = this.outer.war3MapViewer.loadModelMdx(this.outer.rootFrame.getSkinField("WaypointIndicator"));

		this.outer.rootFrame.positionBounds(this.outer.rootFrame, this.outer.uiViewport);

		this.outer.selectUnit(null);
	}
}
