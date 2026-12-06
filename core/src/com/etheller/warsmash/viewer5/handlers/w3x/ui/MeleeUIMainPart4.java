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

public class MeleeUIMainPart4 {
	public float infoPanelUnitDetailWidth;
	public float buildTimeIndicatorWidth;
	public float buildTimeIndicatorHeight;
	public CRace race;
	public final MeleeUI outer;
	public MeleeUIMainPart4(final MeleeUI outer, final CRace race) {
		this.outer = outer;
		this.race = race;

	}

	public void run() {

		final CRaceManagerEntry raceEntry = WarsmashConstants.RACE_MANAGER.get(race);
		final String racialSkinKey = raceEntry.getKey();
		final int racialCommandIndex = raceEntry.getRaceId() - 1;

		this.outer.rootFrame = new GameUI(this.outer.dataSource, GameUI.loadSkin(this.outer.dataSource, racialSkinKey), this.outer.uiViewport,
				this.outer.uiScene, this.outer.war3MapViewer, racialCommandIndex, this.outer.war3MapViewer.getAllObjectData().getWts());
		this.outer.rootFrameListener.onCreate(this.outer.rootFrame);
		try {
			this.outer.rootFrame.loadTOCFile("UI\\FrameDef\\FrameDef.toc");
		}
		catch (final IOException exc) {
			throw new IllegalStateException("Unable to load FrameDef.toc", exc);
		}
		try {
			this.outer.rootFrame.loadTOCFile("UI\\FrameDef\\SmashFrameDef.toc");
		}
		catch (final IOException exc) {
			throw new IllegalStateException("Unable to load SmashFrameDef.toc", exc);
		}
		this.outer.damageBackdrops = new InfoPanelIconBackdrops(CAttackType.values(), this.outer.rootFrame, "Damage", "");
		this.outer.defenseBackdrops = new InfoPanelIconBackdrops(CDefenseType.values(), this.outer.rootFrame, "Armor", "");
		this.outer.damageBackdropsNeutral = new InfoPanelIconBackdrops(CAttackType.values(), this.outer.rootFrame, "Damage",
				"Neutral");
		this.outer.defenseBackdropsNeutral = new InfoPanelIconBackdrops(CDefenseType.values(), this.outer.rootFrame, "Armor",
				"Neutral");

		// =================================
		// Load major UI components
		// =================================
		// Console UI is the background with the racial theme
		this.outer.consoleUI = this.outer.rootFrame.createSimpleFrame("ConsoleUI", this.outer.rootFrame, 0);
		this.outer.consoleUI.setSetAllPoints(true);

		// Resource bar is a 3 part bar with Gold, Lumber, and Food.
		// Its template does not specify where to put it, so we must
		// put it in the "TOPRIGHT" corner.
		this.outer.resourceBar = this.outer.rootFrame.createSimpleFrame("ResourceBarFrame", this.outer.consoleUI, 0);
		this.outer.resourceBar.addSetPoint(new SetPoint(FramePoint.TOPRIGHT, this.outer.consoleUI, FramePoint.TOPRIGHT, 0, 0));
		this.outer.resourceBarGoldText = (StringFrame) this.outer.rootFrame.getFrameByName("ResourceBarGoldText", 0);
		this.outer.goldChanged();
		this.outer.resourceBarLumberText = (StringFrame) this.outer.rootFrame.getFrameByName("ResourceBarLumberText", 0);
		this.outer.lumberChanged();
		this.outer.resourceBarSupplyText = (StringFrame) this.outer.rootFrame.getFrameByName("ResourceBarSupplyText", 0);
		this.outer.foodChanged();
		this.outer.resourceBarUpkeepText = (StringFrame) this.outer.rootFrame.getFrameByName("ResourceBarUpkeepText", 0);
		this.outer.upkeepChanged();
		this.outer.resourceBarSupplyText.setWidth(this.outer.resourceBarUpkeepText.getAssignedWidth());
		this.outer.resourceBarLumberText.setWidth(this.outer.resourceBarUpkeepText.getAssignedWidth());
		this.outer.resourceBarGoldText.setWidth(this.outer.resourceBarUpkeepText.getAssignedWidth());

		this.outer.upperButtonBar = this.outer.rootFrame.createSimpleFrame("UpperButtonBarFrame", this.outer.consoleUI, 0);
		this.outer.upperButtonBar.addSetPoint(new SetPoint(FramePoint.TOPLEFT, this.outer.consoleUI, FramePoint.TOPLEFT, 0, 0));

		this.outer.questsButton = (SimpleButtonFrame) this.outer.rootFrame.getFrameByName("UpperButtonBarQuestsButton", 0);
		this.outer.questsButton.setEnabled(false);
		this.outer.menuButton = (SimpleButtonFrame) this.outer.rootFrame.getFrameByName("UpperButtonBarMenuButton", 0);
		this.outer.alliesButton = (SimpleButtonFrame) this.outer.rootFrame.getFrameByName("UpperButtonBarAlliesButton", 0);
		this.outer.alliesButton.setEnabled(false);
		this.outer.chatButton = (SimpleButtonFrame) this.outer.rootFrame.getFrameByName("UpperButtonBarChatButton", 0);
		this.outer.chatButton.setEnabled(false);

		this.outer.smashEscMenu = (SimpleFrame) this.outer.rootFrame.createSimpleFrame("SmashEscMenu", this.outer.rootFrame, 0);
		this.outer.smashEscMenu.addAnchor(new AnchorDefinition(FramePoint.TOP, 0, GameUI.convertY(this.outer.uiViewport, -0.05f)));
		final UIFrame escMenuBackdrop = this.outer.rootFrame.createFrame("EscMenuBackdrop", this.outer.smashEscMenu, 0, 0);
		escMenuBackdrop.setVisible(false);
		final UIFrame escMenuMainPanel = this.outer.rootFrame.createFrame("EscMenuMainPanel", this.outer.smashEscMenu, 0, 0);
		escMenuMainPanel.setVisible(false);
		this.outer.smashEscMenu.add(escMenuBackdrop);
		this.outer.smashEscMenu.add(escMenuMainPanel);

		final UIFrame escMenuInnerMainPanel = this.outer.rootFrame.getFrameByName("MainPanel", 0);
		final GlueTextButtonFrame pauseButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("PauseButton", 0);
		pauseButton.setEnabled(false);
		final GlueTextButtonFrame saveGameButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("SaveGameButton",
				0);
		saveGameButton.setEnabled(false);
		final GlueTextButtonFrame loadGameButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("LoadGameButton",
				0);
		loadGameButton.setEnabled(false);
		final GlueTextButtonFrame optionsButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("OptionsButton",
				0);
		optionsButton.setEnabled(false);
		final GlueTextButtonFrame helpButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("HelpButton", 0);
		helpButton.setEnabled(false);
		final GlueTextButtonFrame tipsButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("TipsButton", 0);
		tipsButton.setEnabled(false);
		final GlueTextButtonFrame endGameButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("EndGameButton",
				0);
		final GlueTextButtonFrame returnButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("ReturnButton", 0);

		final UIFrame escMenuInnerEndGamePanel = this.outer.rootFrame.getFrameByName("EndGamePanel", 0);
		final GlueTextButtonFrame endGamePreviousButton = (GlueTextButtonFrame) this.outer.rootFrame
				.getFrameByName("PreviousButton", 0);
		final GlueTextButtonFrame endGameQuitButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("QuitButton",
				0);
		final GlueTextButtonFrame endGameRestartButton = (GlueTextButtonFrame) this.outer.rootFrame
				.getFrameByName("RestartButton", 0);
		endGameRestartButton.setEnabled(false);
		final GlueTextButtonFrame endGameExitButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("ExitButton",
				0);

		final UIFrame escMenuInnerConfirmQuitPanel = this.outer.rootFrame.getFrameByName("ConfirmQuitPanel", 0);
		final GlueTextButtonFrame confirmQuitCancelButton = (GlueTextButtonFrame) this.outer.rootFrame
				.getFrameByName("ConfirmQuitCancelButton", 0);
		final GlueTextButtonFrame confirmQuitQuitButton = (GlueTextButtonFrame) this.outer.rootFrame
				.getFrameByName("ConfirmQuitQuitButton", 0);
		final UIFrame escMenuInnerHelpPanel = this.outer.rootFrame.getFrameByName("HelpPanel", 0);
		final UIFrame escMenuInnerTipsPanel = this.outer.rootFrame.getFrameByName("TipsPanel", 0);
		escMenuInnerMainPanel.setVisible(false);
		escMenuInnerEndGamePanel.setVisible(false);
		escMenuInnerConfirmQuitPanel.setVisible(false);
		escMenuInnerHelpPanel.setVisible(false);
		escMenuInnerTipsPanel.setVisible(false);

		this.outer.menuButton.setOnClick(new MeleeUIRunnable107(this.outer, escMenuBackdrop, escMenuInnerMainPanel, escMenuMainPanel));
		returnButton.setOnClick(new MeleeUIRunnable106(this.outer, escMenuBackdrop, escMenuInnerMainPanel, escMenuMainPanel));
		endGameButton.setOnClick(new MeleeUIRunnable105(this.outer, escMenuBackdrop, escMenuInnerEndGamePanel, escMenuInnerMainPanel, escMenuMainPanel));
		endGamePreviousButton.setOnClick(new MeleeUIRunnable104(this.outer, escMenuBackdrop, escMenuInnerEndGamePanel, escMenuInnerMainPanel, escMenuMainPanel));
		endGameQuitButton.setOnClick(new MeleeUIRunnable103(this.outer, escMenuInnerEndGamePanel));
		endGameExitButton.setOnClick(new MeleeUIRunnable102(this.outer, escMenuBackdrop, escMenuInnerConfirmQuitPanel, escMenuInnerEndGamePanel, escMenuMainPanel));
		confirmQuitCancelButton.setOnClick(new MeleeUIRunnable101(this.outer, escMenuBackdrop, escMenuInnerConfirmQuitPanel, escMenuInnerEndGamePanel, escMenuMainPanel));
		confirmQuitQuitButton.setOnClick(new MeleeUIRunnable1(this.outer));

		// Create the Time Indicator (clock)
		this.outer.timeIndicator = (SpriteFrame) this.outer.rootFrame.createFrame("TimeOfDayIndicator", this.outer.rootFrame, 0, 0);
		this.outer.timeIndicator.setSequence(0); // play the stand
		this.outer.timeIndicator.setAnimationSpeed(0.0f); // do not advance automatically

		// Create the unit portrait stuff
		this.outer.portrait = new Portrait(this.outer.war3MapViewer, this.outer.portraitScene);
		this.outer.unitPortrait = (SimpleFrame) this.outer.rootFrame.createSimpleFrame("UnitPortrait", this.outer.consoleUI, 0);
		final SimpleFrame unitPortraitModel = (SimpleFrame) this.outer.rootFrame.getFrameByName("UnitPortraitModel", 0);
		this.outer.clickablePortrait = new MeleeUIClickablePortrait(this.outer, "SmashClickablePortrait", unitPortraitModel);
		this.outer.clickablePortrait.setSetAllPoints(true);
		unitPortraitModel.add(this.outer.clickablePortrait);

		this.outer.unitLifeText = (StringFrame) this.outer.rootFrame.getFrameByName("UnitPortraitHitPointText", 0);
		this.outer.unitManaText = (StringFrame) this.outer.rootFrame.getFrameByName("UnitPortraitManaPointText", 0);

		infoPanelUnitDetailWidth = GameUI.convertY(this.outer.uiViewport, 0.180f);
		final float infoPanelUnitDetailHeight = GameUI.convertY(this.outer.uiViewport, 0.120f);
		this.outer.smashSimpleInfoPanel = (SimpleFrame) this.outer.rootFrame.createSimpleFrame("SmashSimpleInfoPanel",
				this.outer.rootFrame, 0);
		this.outer.smashSimpleInfoPanel
				.addAnchor(new AnchorDefinition(FramePoint.BOTTOM, 0, GameUI.convertY(this.outer.uiViewport, 0.0f)));
		this.outer.smashSimpleInfoPanel.setWidth(infoPanelUnitDetailWidth);
		this.outer.smashSimpleInfoPanel.setHeight(infoPanelUnitDetailHeight);

		// Create Simple Info Unit Detail
		this.outer.simpleInfoPanelUnitDetail = (SimpleFrame) this.outer.rootFrame.createSimpleFrame("SimpleInfoPanelUnitDetail",
				this.outer.smashSimpleInfoPanel, 0);
		this.outer.simpleNameValue = (StringFrame) this.outer.rootFrame.getFrameByName("SimpleNameValue", 0);
		this.outer.simpleClassValue = (StringFrame) this.outer.rootFrame.getFrameByName("SimpleClassValue", 0);
		this.outer.simpleBuildingActionLabel = (StringFrame) this.outer.rootFrame.getFrameByName("SimpleBuildingActionLabel", 0);
		this.outer.simpleBuildTimeIndicator = (SimpleStatusBarFrame) this.outer.rootFrame.getFrameByName("SimpleBuildTimeIndicator",
				0);
		final TextureFrame simpleBuildTimeIndicatorBar = this.outer.simpleBuildTimeIndicator.getBarFrame();
		simpleBuildTimeIndicatorBar.setTexture("SimpleBuildTimeIndicator", this.outer.rootFrame);
		final TextureFrame simpleBuildTimeIndicatorBorder = this.outer.simpleBuildTimeIndicator.getBorderFrame();
		simpleBuildTimeIndicatorBorder.setTexture("SimpleBuildTimeIndicatorBorder", this.outer.rootFrame);
		buildTimeIndicatorWidth = GameUI.convertX(this.outer.uiViewport, 0.10538f);
		buildTimeIndicatorHeight = GameUI.convertY(this.outer.uiViewport, 0.0103f);
		this.outer.simpleBuildTimeIndicator.setWidth(buildTimeIndicatorWidth);
		this.outer.simpleBuildTimeIndicator.setHeight(buildTimeIndicatorHeight);

		this.outer.simpleHeroLevelBar = (SimpleStatusBarFrame) this.outer.rootFrame.getFrameByName("SimpleHeroLevelBar", 0);
		final TextureFrame simpleHeroLevelBarBar = this.outer.simpleHeroLevelBar.getBarFrame();
		simpleHeroLevelBarBar.setTexture("SimpleXpBarConsole", this.outer.rootFrame);
		simpleHeroLevelBarBar.setColor(new Color(138f / 255f, 0, 131f / 255f, 1f));
		final TextureFrame simpleHeroLevelBarBorder = this.outer.simpleHeroLevelBar.getBorderFrame();
		simpleHeroLevelBarBorder.setTexture("SimpleXpBarBorder", this.outer.rootFrame);
		this.outer.simpleHeroLevelBar.setWidth(infoPanelUnitDetailWidth);

		this.outer.simpleProgressIndicator = (SimpleStatusBarFrame) this.outer.rootFrame.getFrameByName("SimpleProgressIndicator",
				0);
		final TextureFrame simpleProgressIndicatorBar = this.outer.simpleProgressIndicator.getBarFrame();
		simpleProgressIndicatorBar.setTexture("SimpleProgressBarConsole", this.outer.rootFrame);
		simpleProgressIndicatorBar.setColor(new Color(0.254902f, 0.509804f, 0.823529f, 1f));
		// 0.823529, 0.509804, 0.254902
		final TextureFrame simpleProgressIndicatorBorder = this.outer.simpleProgressIndicator.getBorderFrame();
		simpleProgressIndicatorBorder.setTexture("SimpleProgressBarBorder", this.outer.rootFrame);
		this.outer.simpleProgressIndicator.setWidth(infoPanelUnitDetailWidth);
		this.outer.simpleProgressIndicator.setVisible(false);

		this.outer.smashBuffStatusBar = this.outer.rootFrame.createStringFrame("SmashBuffStatusBar", this.outer.simpleInfoPanelUnitDetail,
				Color.WHITE, TextJustify.LEFT, TextJustify.MIDDLE, 0.01f);
	}
}
