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

public class MeleeUI implements CUnitStateListener, CommandButtonListener, CommandCardCommandListener,
		QueueIconListener, CommandErrorListener, CPlayerStateListener, WarsmashUI, WarsmashToggleableUI {
	 static final Logger LOGGER = LogManager.getLogger(MeleeUI.class);

	private static final long WORLD_FRAME_MESSAGE_FADEOUT_MILLIS = TimeUnit.SECONDS.toMillis(9);
	private static final long WORLD_FRAME_MESSAGE_EXPIRE_MILLIS = TimeUnit.SECONDS.toMillis(10);
	private static final long WORLD_FRAME_MESSAGE_FADE_DURATION = WORLD_FRAME_MESSAGE_EXPIRE_MILLIS
			- WORLD_FRAME_MESSAGE_FADEOUT_MILLIS;
	 static final String BUILDING_PATHING_PREVIEW_KEY = "buildingPathingPreview";
	public static final float DEFAULT_COMMAND_CARD_ICON_WIDTH = 0.039f;
	public static final float DEFAULT_INVENTORY_ICON_WIDTH = 0.03125f;
	 static final int COMMAND_CARD_WIDTH = 4;
	 static final int COMMAND_CARD_HEIGHT = 3;
	 static final int INVENTORY_WIDTH = WarsmashConstants.USE_NINE_ITEM_INVENTORY ? 3 : 2;
	 static final int INVENTORY_HEIGHT = 3;

	private static final Vector2 screenCoordsVector = new Vector2();
	 static final Vector3 clickLocationTemp = new Vector3();
	private static final AbilityPointTarget clickLocationTemp2 = new AbilityPointTarget();
	private static final int BUFF_DISPLAY_MAX = 10;
	 final DataSource dataSource;
	  ExtendViewport uiViewport;
	  Scene uiScene;
	  Scene portraitScene;
	  GameCameraManager cameraManager;
	 War3MapViewer war3MapViewer;
	  RootFrameListener rootFrameListener;
	 GameUI rootFrame;
	 UIFrame consoleUI;
	 UIFrame resourceBar;
	 StringFrame resourceBarGoldText;
	 StringFrame resourceBarLumberText;
	 StringFrame resourceBarSupplyText;
	 StringFrame resourceBarUpkeepText;
	 SpriteFrame timeIndicator;
	 SimpleFrame unitPortrait;
	 StringFrame unitLifeText;
	 StringFrame unitManaText;
	 Portrait portrait;
	 final Rectangle tempRect = new Rectangle();
	 final Vector2 projectionTemp1 = new Vector2();
	 final Vector2 projectionTemp2 = new Vector2();

	// tooltip
	 UIFrame tooltipFrame;
	 StringFrame tooltipText;
	 StringFrame tooltipUberTipText;
	 UIFrame[] tooltipResourceFrames;
	 TextureFrame[] tooltipResourceIconFrames;
	 StringFrame[] tooltipResourceTextFrames;

	// hovertip
	 UIFrame hovertipFrame;
	 StringFrame hovertipText;

	 SimpleFrame simpleInfoPanelUnitDetail;
	 StringFrame simpleNameValue;
	 StringFrame simpleClassValue;
	 StringFrame simpleBuildingActionLabel;
	 SimpleStatusBarFrame simpleBuildTimeIndicator;
	 SimpleStatusBarFrame simpleHeroLevelBar;
	 SimpleStatusBarFrame simpleProgressIndicator;

	 final BuffBarIcon[] buffBarIcons = new BuffBarIcon[BUFF_DISPLAY_MAX];
	private int currentBuffBarIconIndex = 0;

	 UIFrame simpleInfoPanelBuildingDetail;
	 StringFrame simpleBuildingNameValue;
	 StringFrame simpleBuildingDescriptionValue;
	 StringFrame simpleBuildingBuildingActionLabel;
	 SimpleStatusBarFrame simpleBuildingBuildTimeIndicator;
	 TextureFrame simpleBuildQueueBackdrop;
	 final QueueIcon[] queueIconFrames = new QueueIcon[WarsmashConstants.BUILD_QUEUE_SIZE];
	 QueueIcon selectWorkerInsideFrame;
	 final UIFrame[] selectedUnitHighlightBackdrop = new UIFrame[WarsmashConstants.MAX_SELECTION_SIZE];
	 final MultiSelectionIcon[] selectedUnitFrames = new MultiSelectionIcon[WarsmashConstants.MAX_SELECTION_SIZE];
	 final UIFrame[] cargoBackdrop = new UIFrame[WarsmashConstants.MAX_SELECTION_SIZE];
	 final MultiSelectionIcon[] cargoUnitFrames = new MultiSelectionIcon[WarsmashConstants.MAX_SELECTION_SIZE];

	 UIFrame attack1Icon;
	 TextureFrame attack1IconBackdrop;
	 StringFrame attack1InfoPanelIconValue;
	 StringFrame attack1InfoPanelIconLevel;
	 UIFrame attack2Icon;
	 TextureFrame attack2IconBackdrop;
	 StringFrame attack2InfoPanelIconValue;
	 StringFrame attack2InfoPanelIconLevel;
	 UIFrame armorIcon;
	 TextureFrame armorIconBackdrop;
	 StringFrame armorInfoPanelIconValue;
	 StringFrame armorInfoPanelIconLevel;
	 InfoPanelIconBackdrops damageBackdrops;
	 InfoPanelIconBackdrops defenseBackdrops;
	 InfoPanelIconBackdrops damageBackdropsNeutral;
	 InfoPanelIconBackdrops defenseBackdropsNeutral;

	 UIFrame heroInfoPanel;

	 SimpleFrame inventoryBarFrame;
	 StringFrame inventoryTitleFrame;
	 final CommandCardIcon[][] inventoryIcons = new CommandCardIcon[INVENTORY_HEIGHT][INVENTORY_WIDTH];
	 Texture consoleInventoryNoCapacityTexture;

	 final CommandCardIcon[][] commandCard = new CommandCardIcon[COMMAND_CARD_HEIGHT][COMMAND_CARD_WIDTH];

	RenderUnit selectedUnit;
	 final List<Integer> subMenuOrderIdStack = new ArrayList<>();

	// TODO remove this & replace with FDF
	  Texture activeButtonTexture;
	 UIFrame inventoryCover;
	 SpriteFrame cursorFrame;
	 MeleeUIMinimap meleeUIMinimap;
	 CPlayerUnitOrderListener unitOrderListener;
	 StringFrame errorMessageFrame;
	 final ArrayDeque<GameMessage> gameMessages = new ArrayDeque<>();
	 long lastErrorMessageExpireTime;
	 long lastErrorMessageFadeTime;

	private MenuCursorState cursorState;
	private Color cursorColor;
	CAbilityView activeCommand;
	 int activeCommandOrderId;
	 RenderUnit activeCommandUnit;
	 MdxComplexInstance cursorModelInstance = null;
	 MdxComplexInstance rallyPointInstance = null;
	 BufferedImage cursorModelPathing;
	 Pixmap cursorModelUnderneathPathingRedGreenPixmap;
	 Texture cursorModelUnderneathPathingRedGreenPixmapTexture;
	 PixmapTextureData cursorModelUnderneathPathingRedGreenPixmapTextureData;
	 SplatModel cursorModelUnderneathPathingRedGreenSplatModel;
	 CUnitType cursorBuildingUnitType;
	 SplatMover placementCursor = null;
	  MeleeUICursorTargetSetupVisitor cursorTargetSetupVisitor;

	 int selectedSoundCount = 0;
	  MeleeUIActiveCommandUnitTargetFilter activeCommandUnitTargetFilter;

	// TODO these corrections are used for old hardcoded UI stuff, we should
	// probably remove them later
	  float widthRatioCorrection;
	  float heightRatioCorrection;
	 ClickableFrame mouseDownUIFrame;
	 ClickableFrame mouseOverUIFrame;
	 SimpleFrame smashSimpleInfoPanel;
	 SimpleFrame smashAttack1IconWrapper;
	 SimpleFrame smashAttack2IconWrapper;
	 SimpleFrame smashArmorIconWrapper;
	  MeleeUIRallyPositioningVisitor rallyPositioningVisitor;
	  CPlayer localPlayer;
	 MeleeUIAbilityActivationReceiver meleeUIAbilityActivationReceiver;
	 MdxModel waypointModel;
	 final List<MdxComplexInstance> waypointModelInstances = new ArrayList<>();
	List<RenderUnit> selectedUnits = Collections.emptyList();
	Set<RenderUnit> dragSelectPreviewUnits = new HashSet<>();
	Set<RenderUnit> dragSelectPreviewUnitsUpcoming = new HashSet<>();
	 final FreeTypeFontParameter textTagFontParam = new FreeTypeFontParameter();
	 SetPoint uberTipNoResourcesSetPoint;
	 SetPoint uberTipWithResourcesSetPoint;
	 TextureFrame primaryAttributeIcon;
	 StringFrame strengthValue;
	 StringFrame agilityValue;
	 StringFrame intelligenceValue;
	 SimpleFrame smashHeroInfoPanelWrapper;

	private final StringBuilder recycleStringBuilder = new StringBuilder();
	 CItem draggingItem;
	  MeleeUIItemCommandCardCommandListener itemCommandCardCommandListener;
	 SimpleButtonFrame questsButton;
	 SimpleButtonFrame menuButton;
	 SimpleButtonFrame alliesButton;
	 SimpleButtonFrame chatButton;
	 Runnable exitGameRunnable;
	SimpleFrame smashEscMenu;
	 RenderWidget mouseOverUnit;
	private RenderWidget currentHoverTipUnit;
	 final Vector3 lastMouseDragStart = new Vector3();
	 final Vector3 lastMouseDragCameraTargetStart = new Vector3();
	 final Vector3 lastMouseClickLocation = new Vector3();

	 final List<SimpleStatusBarFrame> hpBarFrames = new ArrayList<>();
	 int hpBarFrameIndex = 0;
	 boolean allowDrag;
	 int currentlyDraggingPointer = -1;
	 String[] includeFrames;
	 String[] ignoreFrames;
	 final ShapeRenderer shapeRenderer = new ShapeRenderer();
	 final List<MeleeUIMultiSelectUnitStateListener> multiSelectUnitStateListeners = new ArrayList<>();
	 long lastUnitClickTime = 0;
	 RenderWidget lastClickUnit;
	 MultiSelectionIconListener multiSelectClickListener;
	 MultiSelectionIconListener cargoClickListener;
	 float frontQueueIconWidth;
	 int draggingMouseButton;
	 MusicPlayer musicPlayer;
	private final List<CTimerDialog> timerDialogs = new ArrayList<>();
	  MeleeUIAnyClickableUnitFilter anyClickableUnitFilter;
	  MeleeUIAnyTargetableUnitFilter anyTargetableUnitFilter;
	  DataTable musicSLK;

	 final BuildOnBuildingIntersector buildOnBuildingIntersector = new BuildOnBuildingIntersector();

	public int[][] commandCardGridHotkeys = { { Input.Keys.Q, Input.Keys.W, Input.Keys.E, Input.Keys.R },
			{ Input.Keys.A, Input.Keys.S, Input.Keys.D, Input.Keys.F },
			{ Input.Keys.Z, Input.Keys.X, Input.Keys.C, Input.Keys.V } };
	 MeleeUIClickablePortrait clickablePortrait;
	 float simpleProgressIndicatorDurationRemaining;
	 float simpleProgressIndicatorDurationMax;
	 StringFrame smashBuffStatusBar;

	 boolean showing;
	private final CommandCardActivationReceiverPreviewCallback activationReceiverPreviewCallback = new CommandCardActivationReceiverPreviewCallback();
	 float worldFrameUnitMessageFontHeight;
	 UIFrame upperButtonBar;
	 UIFrame cinematicPanel;
	 StringFrame cinematicSpeakerText;
	 StringFrame cinematicDialogueText;
	 UIFrame simpleInfoPanelItemDetail;
	 StringFrame simpleItemNameValue;
	 StringFrame simpleItemDescriptionValue;
	 UIFrame simpleInfoPanelDestructableDetail;
	 StringFrame simpleDestructableNameValue;
	 SimpleFrame smashCommandButtons;
	 boolean userControlEnabled = true;
	private boolean subtitleDisplayOverride;
	 UIFrame cinematicScenePanel;
	 CinematicPortrait cinematicPortrait;

	public MeleeUI( DataSource dataSource, final ExtendViewport uiViewport, final Scene uiScene,
			 Scene portraitScene, final CameraPreset[] cameraPresets, final CameraRates cameraRates,
			 War3MapViewer war3MapViewer, final RootFrameListener rootFrameListener,
			 CPlayerUnitOrderListener unitOrderListener, final Runnable exitGameRunnable) {
		this.dataSource = dataSource; MeleeUIMeleeUIPart1 _s45h = new MeleeUIMeleeUIPart1(this, uiViewport, rootFrameListener, war3MapViewer, portraitScene, uiScene, exitGameRunnable, cameraPresets, unitOrderListener, cameraRates);
_s45h.run();
String musicSLKPath = _s45h.musicSLKPath;
		if (war3MapViewer.dataSource.has(musicSLKPath)) {
			try (InputStream miscDataTxtStream = war3MapViewer.dataSource.getResourceAsStream(musicSLKPath)) {
				this.musicSLK.readSLK(miscDataTxtStream);
			}
			catch (final IOException e) {
				LOGGER.catching(e);
			}
		}

		if (WarsmashConstants.ENABLE_MUSIC) {
			this.musicPlayer = new MusicPlayerLibGDX(dataSource, this.musicSLK);
		}
		else {
			this.musicPlayer = MusicPlayer.DO_NOTHING;
		}
	}

	 MeleeUIMinimap createMinimap( War3MapViewer war3MapViewer) {
		 Rectangle minimapDisplayArea = new Rectangle(18.75f * this.widthRatioCorrection,
				13.75f * this.heightRatioCorrection, 278.75f * this.widthRatioCorrection,
				276.25f * this.heightRatioCorrection);
		Texture minimapTexture = null;
		if (war3MapViewer.dataSource.has("war3mapMap.tga")) {
			try {
				minimapTexture = ImageUtils.getTextureNoColorCorrection(TgaFile.readTGA("war3mapMap.tga",
						war3MapViewer.dataSource.getResourceAsStream("war3mapMap.tga")));
			}
			catch (final IOException e) {
				LOGGER.error("Could not load minimap TGA file");
				LOGGER.catching(e);
			}
		}
		else if (war3MapViewer.dataSource.has("war3mapMap.blp")) {
			minimapTexture = ImageUtils.getAnyExtensionTexture(war3MapViewer.dataSource, "war3mapMap.blp");
		}
		final Texture[] teamColors = new Texture[WarsmashConstants.MAX_PLAYERS];
		for (int i = 0; i < teamColors.length; i++) {
			teamColors[i] = ImageUtils.getAnyExtensionTexture(war3MapViewer.dataSource,
					"ReplaceableTextures\\" + ReplaceableIds.getPathString(1) + ReplaceableIds.getIdString(i) + ".blp");
		}
		final Texture[] specialIcons = new Texture[5];
		specialIcons[0] = ImageUtils.getAnyExtensionTexture(war3MapViewer.mapMpq, "UI\\MiniMap\\minimap-gold.blp");
		specialIcons[1] = ImageUtils.getAnyExtensionTexture(war3MapViewer.mapMpq,
				"UI\\MiniMap\\minimap-neutralbuilding.blp");
		specialIcons[2] = ImageUtils.getAnyExtensionTexture(war3MapViewer.mapMpq, "UI\\MiniMap\\minimap-hero.blp");
		specialIcons[3] = ImageUtils.getAnyExtensionTexture(war3MapViewer.mapMpq,
				"UI\\MiniMap\\minimap-gold-entangled.blp");
		specialIcons[4] = ImageUtils.getAnyExtensionTexture(war3MapViewer.mapMpq,
				"UI\\MiniMap\\minimap-gold-haunted.blp");
		 Rectangle playableMapArea = war3MapViewer.terrain.getPlayableMapArea();
		return new MeleeUIMinimap(minimapDisplayArea, playableMapArea, minimapTexture, teamColors, specialIcons);
	}

	/**
	 * Called "main" because this was originally written in JASS so that maps could
	 * override it, and I may convert it back to the JASS at some point.
	 */
	@Override
	public void main() {
		// =================================
		// Load skins and templates
		// =================================
		 CRace race = this.localPlayer.getRace();final MeleeUIMainPart4 _s45h = new MeleeUIMainPart4(this, race);
_s45h.run();
float infoPanelUnitDetailWidth = _s45h.infoPanelUnitDetailWidth;float buildTimeIndicatorWidth = _s45h.buildTimeIndicatorWidth;float buildTimeIndicatorHeight = _s45h.buildTimeIndicatorHeight;new MeleeUIMainPart3(this, BUFF_DISPLAY_MAX, buildTimeIndicatorWidth, infoPanelUnitDetailWidth, buildTimeIndicatorHeight).run();

	}

	void updateEscMenuCurrentPanel(final UIFrame escMenuBackdrop, final UIFrame escMenuMainPanel,
			final UIFrame escMenuInnerMainPanel) {
		this.smashEscMenu.setWidth(escMenuInnerMainPanel.getAssignedWidth());new MeleeUIUpdateEscMenuCurrentPanelPart1(this, escMenuInnerMainPanel, escMenuBackdrop).run();

	}

	@Override
	public void onClick(final int abilityHandleId, final int orderId, final boolean rightClick) {
new MeleeUIMethodsPart2(this).run(abilityHandleId, orderId, rightClick);
}

	@Override
	public void openMenu(final int orderId) {
		if (orderId == 0) {
			this.subMenuOrderIdStack.clear();new MeleeUIOpenMenuPart1(this).run();
		}
		else {
			this.subMenuOrderIdStack.add(orderId);
		}
		clearAndRepopulateCommandCard();
	}

	@Override
	public void showInterfaceError(final int playerIndex, final String externStringKey) {
		if (playerIndex == this.war3MapViewer.getLocalPlayerIndex()) {
			showLocalCommandErrorString(playerIndex, externStringKey);new MeleeUIShowInterfaceErrorPart1(this, externStringKey).run();
		}
	}

	UnitSound getUiSoundForError(final String externStringKey) {
		String sound = "InterfaceError";final MeleeUIGetUiSoundForErrorPart1 _s45h = new MeleeUIGetUiSoundForErrorPart1(this, externStringKey);
_s45h.run();
String soundKey = _s45h.soundKey;
		if (this.rootFrame.hasSkinField(soundKey)) {
			sound = this.rootFrame.getSkinField(soundKey);
		}
		return this.war3MapViewer.getUiSounds().getSound(sound);
	}

	@Override
	public void showCommandErrorWithoutSound(final int playerIndex, final String message) {
		if (playerIndex == this.war3MapViewer.getLocalPlayerIndex()) {
			showLocalCommandErrorString(playerIndex, message);
		}
	}

	private void showLocalCommandErrorString(final int playerIndex, final String message) {
		String errorString = this.rootFrame.getErrorString(message);new MeleeUIShowLocalCommandErrorStringPart1(this, errorString, message, playerIndex).run();
	}

	 void innerShowLocalCommandErrorString(final int playerIndex, final String message) {
		this.rootFrame.setText(this.errorMessageFrame, message);new MeleeUIInnerShowLocalCommandErrorStringPart1(this, WORLD_FRAME_MESSAGE_FADEOUT_MILLIS, WORLD_FRAME_MESSAGE_EXPIRE_MILLIS).run();
	}



	public void showGameMessage(final String message, final float expireTime) {
		final StringFrame gameMessagesFrame = this.rootFrame.createStringFrame("SmashGameMessageFrame", this.rootFrame,
				Color.WHITE, TextJustify.LEFT, TextJustify.MIDDLE, this.worldFrameUnitMessageFontHeight);new MeleeUIShowGameMessagePart1(this, gameMessagesFrame, message, expireTime).run();
	}

	@Override
	public void showUpgradeCompleteAlert(final int playerIndex, final War3ID queuedRawcode, final int level) {
		if (playerIndex == this.war3MapViewer.getLocalPlayerIndex()) {
			String upgradeName;new MeleeUIShowUpgradeCompleteAlertPart1(this, level, queuedRawcode, playerIndex).run();
		}
	}

	@Override
	public void update(final float deltaTime) {
		this.portrait.update(deltaTime);final MeleeUIUpdatePart2 _s45h = new MeleeUIUpdatePart2(this, deltaTime);
_s45h.run();
int mouseY = _s45h.mouseY;int mouseX = _s45h.mouseX;new MeleeUIUpdatePart1(this, screenCoordsVector, mouseX, deltaTime, mouseY).run();
		for (final CTimerDialog timerDialog : this.timerDialogs) {
			timerDialog.update(this.rootFrame, this.war3MapViewer.simulation);
		}
	}

	 void updateBuildTimeIndicators() {
		if (this.simpleBuildTimeIndicator.isVisible()) {
			this.simpleBuildTimeIndicator
					.setValue(Math.min(this.selectedUnit.getSimulationUnit().getConstructionProgress()
							/ this.selectedUnit.getSimulationUnit().getUnitType().getBuildTime(), 0.99f));
		}
		if (this.simpleBuildingBuildTimeIndicator.isVisible()) {
			this.simpleBuildingBuildTimeIndicator
					.setValue(Math.min(
							this.selectedUnit.getSimulationUnit().getConstructionProgress() / this.selectedUnit
									.getSimulationUnit().getBuildQueueTimeRemaining(this.war3MapViewer.simulation),
							0.99f));
		}
	}

	 boolean isUnitSelectable(final RenderWidget mouseOverUnit) {
		return mouseOverUnit.isSelectable(this.war3MapViewer.simulation, this.war3MapViewer.getLocalPlayerIndex())
				&& !mouseOverUnit.getSimulationWidget().isDead();
	}

	 String getWorldFrameHoverTipText(final CSimulation game, final RenderWidget whichUnit) {
		if (whichUnit instanceof RenderUnit) {
			final RenderUnit renderUnit = (RenderUnit) whichUnit;
			final CUnit simulationUnit = renderUnit.getSimulationUnit();
			final CAbilityHero heroData = simulationUnit.getHeroData();
			if (heroData != null) {
				final String level = this.rootFrame.getTemplates().getDecoratedString("LEVEL");
				return heroData.getProperName() + "|n" + level + " " + heroData.getHeroLevel();
			}
			else {
				final int simulationUnitPlayerIndex = simulationUnit.getPlayerIndex();
				final boolean neutralHostile = simulationUnitPlayerIndex == (WarsmashConstants.MAX_PLAYERS - 4);
				final boolean neutralPassive = simulationUnitPlayerIndex == (WarsmashConstants.MAX_PLAYERS - 1);
				String returnValue = "";
				if ((simulationUnitPlayerIndex != this.localPlayer.getId())
						&& (simulationUnitPlayerIndex < (WarsmashConstants.MAX_PLAYERS - 4))) {
					 boolean ally = simulationUnit.isUnitAlly(this.localPlayer);
					final CPlayer unitPlayer = game.getPlayer(simulationUnitPlayerIndex);
					final String name = unitPlayer.getName();
					if (name != null) {
						if (ally) {
							if (unitPlayer.hasAlliance(this.localPlayer.getId(), CAllianceType.SHARED_CONTROL)) {
								returnValue = "|CFF00FF00" + name;
							}
							else {
								returnValue = "|CFFFFFF00" + name;
							}
						}
						else {
							returnValue = "|CFFFF0000" + name;
						}
					}
				}
				final CAbilityGoldMinable goldMineData = simulationUnit.getGoldMineData();
				final CAbilityOverlayedMine blightedGoldMineData = simulationUnit.getOverlayedGoldMineData();
				final boolean neutral = (neutralPassive && simulationUnit.isBuilding()) || neutralHostile
						|| (goldMineData != null) || (blightedGoldMineData != null);
				if (neutral) {
					if (!returnValue.isEmpty()) {
						returnValue += "|n";
					}
					returnValue += simulationUnit.getUnitType().getName();
					if (goldMineData != null) {
						final String colonGold = this.rootFrame.getTemplates().getDecoratedString("COLON_GOLD");
						returnValue += "|n" + colonGold + " " + goldMineData.getGold();
					}
					else {
						if (blightedGoldMineData != null) {
							final String colonGold = this.rootFrame.getTemplates().getDecoratedString("COLON_GOLD");
							returnValue += "|n" + colonGold + " " + blightedGoldMineData.getGold();
						}
					}
					final int creepLevel = simulationUnit.getUnitType().getLevel();
					if (neutralHostile && (creepLevel > 0)) {
						final String level = this.rootFrame.getTemplates().getDecoratedString("LEVEL");
						returnValue += "|n" + level + " " + creepLevel;
					}
				}
				if (!returnValue.isEmpty()) {
					return returnValue;
				}
			}
		}
		else if (whichUnit instanceof RenderItem) {
			final RenderItem renderItem = (RenderItem) whichUnit;
			 ItemUI itemUI = this.war3MapViewer.getAbilityDataUI()
					.getItemUI(renderItem.getSimulationItem().getTypeId());
			return itemUI.getName();
		}
		else if (whichUnit instanceof RenderDestructable) {
			final RenderDestructable renderDest = (RenderDestructable) whichUnit;
			final String name = renderDest.getSimulationDestructable().getDestType().getName();
			return name;
		}
		return null;
	}

	void positionHealthBar(final SimpleStatusBarFrame simpleStatusBarFrame, final RenderWidget unit,
			final float alpha) {
		simpleStatusBarFrame.setVisible(true);new MeleeUIPositionHealthBarPart1(this, alpha, simpleStatusBarFrame, clickLocationTemp, screenCoordsVector, unit).run();
	}

	 void positionManaBar(final SimpleStatusBarFrame simpleStatusBarFrame, final RenderUnit unit,
			final float alpha) {
		simpleStatusBarFrame.setVisible(true);
		clickLocationTemp.x = unit.getX();
		clickLocationTemp.y = unit.getY();
		clickLocationTemp.z = unit.getZ();
		final Bounds unitBounds = unit.getInstance().getBounds();
		if (unitBounds != null) {
			final BoundingBox unitBoundsBox = unitBounds.getBoundingBox();
			if (unitBoundsBox != null) {
				clickLocationTemp.z += unitBoundsBox.max.z;
			}
		}
		this.war3MapViewer.worldScene.camera.worldToScreen(screenCoordsVector, clickLocationTemp);
		simpleStatusBarFrame.getBarFrame().setTexture("SimpleHpBarConsole", this.rootFrame);
		simpleStatusBarFrame.getBorderFrame().setTexture("Textures\\Black32.blp", this.rootFrame);
		simpleStatusBarFrame.getBorderFrame().setColor(0f, 0f, 0f, alpha);
		final float lifeRatioRemaining = unit.getSimulationUnit().getMana() / unit.getSimulationUnit().getMaximumMana();
		simpleStatusBarFrame.getBarFrame().setColor(0, 0, 1, alpha);
		 Vector2 unprojected = this.uiViewport.unproject(screenCoordsVector);
		simpleStatusBarFrame.setWidth((unit.getSelectionScale() * 1.5f * Gdx.graphics.getWidth()) / 2560);
		simpleStatusBarFrame.setHeight(16);
		simpleStatusBarFrame.addSetPoint(new SetPoint(FramePoint.CENTER, this.rootFrame, FramePoint.BOTTOMLEFT,
				unprojected.x, unprojected.y - 16f));
		simpleStatusBarFrame.setValue(lifeRatioRemaining);
		simpleStatusBarFrame.positionBounds(this.rootFrame, this.uiViewport);
	}

	SimpleStatusBarFrame getHpBar() {
		SimpleStatusBarFrame simpleStatusBarFrame;final MeleeUIGetHpBarPart1 _s45hp = new MeleeUIGetHpBarPart1(this);
_s45hp.run();
simpleStatusBarFrame = _s45hp.simpleStatusBarFrame;
		return simpleStatusBarFrame;
	}

	 UIFrame getHoveredFrame(final AbstractUIFrame startFrame, final float screenX, final float screenY,
			final String[] includeParent, final String[] ignoreFrame) {
		UIFrame outFrame = null;
		if (startFrame.isVisible()) {
			final ListIterator<UIFrame> curIterator = startFrame.getChildIterator();
			while (curIterator.hasPrevious()) {
				final UIFrame child = curIterator.previous();
				boolean found = false;

				if (child instanceof AbstractUIFrame) {
					if (checkFrameInArray(child, includeParent)) {
						final AbstractRenderableFrame renderFrame = (AbstractRenderableFrame) child;
						found = renderFrame.getRenderBounds().contains(screenX, screenY) && renderFrame.isVisible();
						if (found) {
							outFrame = renderFrame;
						}
					}
					else {
						outFrame = getHoveredFrame((AbstractUIFrame) child, screenX, screenY, includeParent,
								ignoreFrame);
						found = outFrame != null;
					}
				}
				else {
					final AbstractRenderableFrame renderFrame = (AbstractRenderableFrame) child;
					found = renderFrame.getRenderBounds().contains(screenX, screenY) && renderFrame.isVisible();
					if (found) {
						outFrame = renderFrame;
					}
				}

				if ((outFrame != null) && !checkFrameInArray(outFrame, ignoreFrame)) {
					return outFrame;
				}
			}
		}
		return outFrame;
	}

	private boolean checkFrameInArray(final UIFrame frame, final String[] targetFrames) {
		if ((targetFrames == null) || (frame == null)) {
			return false;
		}
		else {
			if (frame.getName() == null) {
				return false;
			}

			for (int ind = 0; ind < targetFrames.length; ind++) {
				if (frame.getName().startsWith(targetFrames[ind])) {
					return true;
				}
			}
			return false;
		}
	}

	 void setCursorState(final MenuCursorState state, final Color color) {
		if (state != this.cursorState) {
			if (state.getAnimationName() != null) {
				this.cursorFrame.setSequence(state.getAnimationName());
			}
		}
		if (color != this.cursorColor) {
			this.cursorFrame.setVertexColor(color);
		}
		this.cursorState = state;
	}

	 void setCursorState(final MenuCursorState state) {
		setCursorState(state, Color.WHITE);
	}

	@Override
	public void render(final SpriteBatch batch, final GlyphLayout glyphLayout) {
		final BitmapFont font = this.rootFrame.getFont();new MeleeUIRenderPart2(this, glyphLayout, batch, font).run();
		for ( TextTag textTag : this.war3MapViewer.textTags) {
			if (textTag.isVisible()) {
				this.war3MapViewer.worldScene.camera.worldToScreen(screenCoordsVector, textTag.getPosition());
				if (this.war3MapViewer.worldScene.camera.rect.contains(screenCoordsVector.x,
						(Gdx.graphics.getHeight() - screenCoordsVector.y))) {
					 Vector2 unprojected = this.uiViewport.unproject(screenCoordsVector);new MeleeUIRenderPart1(this, glyphLayout, unprojected, batch, textTag).run();
				}
			}
		}
		if (this.draggingMouseButton == Input.Buttons.LEFT) {
			batch.end();new MeleeUIRenderPart3(this, batch, screenCoordsVector).run();
		}
	}

	public void portraitTalk(final UnitSound us) {
		this.portrait.talk(us, 0);
	}















	public void setDraggingItem(final CItem itemInSlot) {
		this.draggingItem = itemInSlot;
		if (itemInSlot != null) {
			 String iconPath = this.war3MapViewer.getAbilityDataUI().getItemUI(itemInSlot.getTypeId())
					.getItemIconPathForDragging();final MeleeUISetDraggingItemPart3 _s45h = new MeleeUISetDraggingItemPart3(this, iconPath);
_s45h.run();
CAbilityInventory inventory = _s45h.inventory;int index = _s45h.index;
			for (int i = 0; i < INVENTORY_HEIGHT; i++) {
				for (int j = 0; j < INVENTORY_WIDTH; j++) {
					final CommandCardIcon inventoryIcon = this.inventoryIcons[i][j];new MeleeUISetDraggingItemPart1(this, inventoryIcon, inventory, index).run();
				}
			}
		}
		else {
			if (this.selectedUnit != null) {
				final CAbilityInventory inventory = this.selectedUnit.getSimulationUnit().getInventoryData();
				if (inventory != null) {
					int index = 0;
					for (int i = 0; i < INVENTORY_HEIGHT; i++) {
						for (int j = 0; j < INVENTORY_WIDTH; j++) {
							final CommandCardIcon inventoryIcon = this.inventoryIcons[i][j];new MeleeUISetDraggingItemPart2(this, inventoryIcon, inventory, index).run();
						}
					}
				}
			}

		}
	}

	public void selectUnit(RenderUnit unit) {
		this.subMenuOrderIdStack.clear();new MeleeUISelectUnitPart2(this, unit).run();
		if (unit == null) {
			clearCommandCard();new MeleeUISelectUnitPart1(this).run();
		}
		else {
			unit.getSimulationUnit().addStateListener(this);new MeleeUISelectUnitPart3(this, unit).run();
		}
	}

	@Override
	public void rallyPointChanged() {
		if (this.selectedUnit != null) {
			final CUnit simulationUnit = this.selectedUnit.getSimulationUnit();new MeleeUIRallyPointChangedPart1(this, simulationUnit).run();
		}
	}

	 void repositionRallyPoint(final CUnit simulationUnit) {
		final AbilityTarget rallyPoint = simulationUnit.getRallyPoint();
		if ((rallyPoint != null) && (simulationUnit.getFirstAbilityOfType(CAbilityRally.class) != null)) {
			this.rallyPointInstance
					.setTeamColor(this.war3MapViewer.simulation.getPlayer(simulationUnit.getPlayerIndex()).getColor());new MeleeUIRepositionRallyPointPart1(this, rallyPoint).run();
		}
		else {
			this.rallyPointInstance.hide();new MeleeUIRepositionRallyPointPart2(this).run();
		}
	}

	@Override
	public void waypointsChanged() {
		if (this.selectedUnit != null) {
			final CUnit simulationUnit = this.selectedUnit.getSimulationUnit();new MeleeUIWaypointsChangedPart1(this, simulationUnit).run();
		}
		else {
			repositionWaypointFlags(null);
		}
	}

	 void repositionWaypointFlags(final CUnit simulationUnit) {
		Iterator<COrder> iterator;final MeleeUIRepositionWaypointFlagsPart4 _s45h = new MeleeUIRepositionWaypointFlagsPart4(this);
_s45h.run();
int orderIndex = _s45h.orderIndex;
		if (simulationUnit != null) {
			final Queue<COrder> orderQueue = simulationUnit.getOrderQueue();final MeleeUIRepositionWaypointFlagsPart3 _s45hA = new MeleeUIRepositionWaypointFlagsPart3(this, orderQueue, simulationUnit);
_s45hA.run();
iterator = _s45hA.iterator;COrder order = _s45hA.order;
			if ((order != null) && order.isQueued()) {
				final MdxComplexInstance waypointModelInstance = getOrCreateWaypointIndicator(orderIndex);final MeleeUIRepositionWaypointFlagsPart1 _s45hB = new MeleeUIRepositionWaypointFlagsPart1(this, order, waypointModelInstance, orderIndex);
_s45hB.run();
AbilityTarget target = _s45hB.target;
			}
		}
		else {
			iterator = Collections.emptyIterator();
		}
		for (; (orderIndex < this.waypointModelInstances.size()) || iterator.hasNext(); orderIndex++) {
			final MdxComplexInstance waypointModelInstance = getOrCreateWaypointIndicator(orderIndex);
			if (iterator.hasNext()) {
				final COrder order = iterator.next();
				if (order != null) {
					 AbilityTarget target = order.getTarget(this.war3MapViewer.simulation);
					if (target != null) {
						waypointModelInstance.show();new MeleeUIRepositionWaypointFlagsPart2(this, waypointModelInstance, target).run();
					}
					else {
						waypointModelInstance.hide();new MeleeUIRepositionWaypointFlagsPart5(this, waypointModelInstance).run();
					}
				}
				else {
					waypointModelInstance.hide();new MeleeUIRepositionWaypointFlagsPart6(this, waypointModelInstance).run();
				}
			}
			else {
				waypointModelInstance.hide();new MeleeUIRepositionWaypointFlagsPart7(this, waypointModelInstance).run();
			}
		}
	}

	private MdxComplexInstance getOrCreateWaypointIndicator(final int index) {
		while (index >= this.waypointModelInstances.size()) {
			final MdxComplexInstance waypointModelInstance = (MdxComplexInstance) this.waypointModel.addInstance();new MeleeUIGetOrCreateWaypointIndicatorPart1(this, waypointModelInstance).run();
		}
		return this.waypointModelInstances.get(index);
	}

	 void reloadSelectedUnitUI(final RenderUnit unit) {
		if (unit == null) {
			return;
		}
		final CUnit simulationUnit = unit.getSimulationUnit();
		final float lifeRatioRemaining = simulationUnit.getLife() / simulationUnit.getMaxLife();
		this.rootFrame.setText(this.unitLifeText, FastNumberFormat.formatWholeNumber(simulationUnit.getLife()) + " / "
				+ FastNumberFormat.formatWholeNumber(simulationUnit.getMaxLife()));
		this.unitLifeText.setColor(new Color(Math.min(1.0f, 2.0f - (lifeRatioRemaining * 2)),
				Math.min(1.0f, lifeRatioRemaining * 2), 0, 1.0f));
		final int maximumMana = simulationUnit.getMaximumMana();
		if (maximumMana > 0) {
			this.rootFrame.setText(this.unitManaText,
					FastNumberFormat.formatWholeNumber(simulationUnit.getMana()) + " / " + maximumMana);
		}
		else {
			this.rootFrame.setText(this.unitManaText, "");
		}
		final boolean multiSelect = this.selectedUnits.size() > 1;
		repositionRallyPoint(simulationUnit);
		repositionWaypointFlags(simulationUnit);
		if (!multiSelect) {
			for (int i = 0; i < this.selectedUnitFrames.length; i++) {
				this.selectedUnitFrames[i].setVisible(false);
				this.selectedUnitHighlightBackdrop[i].setVisible(false);
			}
		}
		for (int i = 0; i < this.cargoUnitFrames.length; i++) {
			this.cargoUnitFrames[i].setVisible(false);
			this.cargoBackdrop[i].setVisible(false);
		}
		this.simpleProgressIndicator.setVisible(false);
		if ((simulationUnit.getBuildQueue()[0] != null)
				&& (simulationUnit.getPlayerIndex() == this.war3MapViewer.getLocalPlayerIndex()) && !multiSelect) {
			for (int i = 0; i < this.queueIconFrames.length; i++) {
				final QueueItemType queueItemType = simulationUnit.getBuildQueueTypes()[i];
				if ((queueItemType == null)
						|| ((i > 0) && QueueItemType.SACRIFICE.equals(simulationUnit.getBuildQueueTypes()[0]))) {
					this.queueIconFrames[i].setVisible(false);
				}
				else {
					this.queueIconFrames[i].setVisible(true);
										{
						final Object _sw116 = queueItemType;
							if ((((Enum<?>) _sw116).name().equals("RESEARCH"))) {

														final War3ID rawcode = simulationUnit.getBuildQueue()[i];
														 IconUI upgradeUI = this.war3MapViewer.getAbilityDataUI().getUpgradeUI(rawcode,
																this.war3MapViewer.simulation.getPlayer(simulationUnit.getPlayerIndex())
																		.getTechtreeUnlocked(rawcode));
														this.queueIconFrames[i].setTexture(upgradeUI.getIcon());
														this.queueIconFrames[i].setToolTip(upgradeUI.getToolTip());
														this.queueIconFrames[i].setUberTip(upgradeUI.getUberTip());


							}
							else if ((((Enum<?>) _sw116).name().equals("HERO_REVIVE"))) {
								 {
														final War3ID handleIdEncoded = simulationUnit.getBuildQueue()[i];
														 CUnit hero = this.war3MapViewer.simulation.getUnit(handleIdEncoded.getValue());
														 UnitIconUI unitUI = this.war3MapViewer.getAbilityDataUI().getUnitUI(hero.getTypeId());
														this.queueIconFrames[i].setTexture(unitUI.getIcon());
														this.queueIconFrames[i]
																.setToolTip(unitUI.getReviveTip() + " - " + hero.getHeroData().getProperName());
														this.queueIconFrames[i].setUberTip(unitUI.getUberTip());

													}

							}
							else if ((((Enum<?>) _sw116).name().equals("UNIT"))) {
								 {
														 IconUI unitUI = this.war3MapViewer.getAbilityDataUI()
																.getUnitUI(simulationUnit.getBuildQueue()[i]);
														this.queueIconFrames[i].setTexture(unitUI.getIcon());
														this.queueIconFrames[i].setToolTip(unitUI.getToolTip());
														this.queueIconFrames[i].setUberTip(unitUI.getUberTip());

													}

							}
							else {
								 {
														 IconUI unitUI = this.war3MapViewer.getAbilityDataUI()
																.getUnitUI(simulationUnit.getBuildQueue()[i]);
														this.queueIconFrames[i].setTexture(unitUI.getIcon());
														this.queueIconFrames[i].setToolTip(unitUI.getToolTip());
														this.queueIconFrames[i].setUberTip(unitUI.getUberTip());

													}

							}
					}
				}
			}
			this.simpleInfoPanelBuildingDetail.setVisible(!multiSelect);
			this.simpleInfoPanelItemDetail.setVisible(false);
			this.simpleInfoPanelDestructableDetail.setVisible(false);
			this.simpleBuildQueueBackdrop.setVisible(true);
			this.simpleInfoPanelUnitDetail.setVisible(false);
			this.rootFrame.setText(this.simpleBuildingNameValue, simulationUnit.getUnitType().getName());
			this.rootFrame.setText(this.simpleBuildingDescriptionValue, "");

			this.simpleBuildingBuildTimeIndicator.setVisible(true);
			this.simpleBuildTimeIndicator.setVisible(false);
			this.simpleHeroLevelBar.setVisible(false);
			if (simulationUnit.getBuildQueueTypes()[0] == QueueItemType.UNIT) {
				this.rootFrame.setText(this.simpleBuildingBuildingActionLabel,
						this.rootFrame.getTemplates().getDecoratedString("TRAINING"));
			}
			else if (simulationUnit.getBuildQueueTypes()[0] == QueueItemType.SACRIFICE) {
				this.rootFrame.setText(this.simpleBuildingBuildingActionLabel,
						this.rootFrame.getTemplates().getDecoratedString("TRAINING"));
				this.simpleBuildQueueBackdrop.setVisible(false);
			}
			else if (simulationUnit.getBuildQueueTypes()[0] == QueueItemType.HERO_REVIVE) {
				this.rootFrame.setText(this.simpleBuildingBuildingActionLabel,
						this.rootFrame.getTemplates().getDecoratedString("REVIVING"));
			}
			else {
				this.rootFrame.setText(this.simpleBuildingBuildingActionLabel,
						this.rootFrame.getTemplates().getDecoratedString("RESEARCHING"));
			}
			this.attack1Icon.setVisible(false);
			this.attack2Icon.setVisible(false);
			this.armorIcon.setVisible(false);
			this.heroInfoPanel.setVisible(false);
			this.selectWorkerInsideFrame.setVisible(false);
			this.smashBuffStatusBar.setVisible(false);
		}
		else if (multiSelect) {
			for (int i = 0; i < this.queueIconFrames.length; i++) {
				this.queueIconFrames[i].setVisible(false);
			}
			for (int i = 0; i < this.selectedUnitFrames.length; i++) {
				final boolean useIcon = i < this.selectedUnits.size();
				this.selectedUnitFrames[i].setVisible(useIcon);
				final boolean focused = useIcon && this.selectedUnits.get(i).groupsWith(this.selectedUnit);
				this.selectedUnitHighlightBackdrop[i].setVisible(focused);
				if (useIcon) {
					final CUnit multiSelectedUnit = this.selectedUnits.get(i).getSimulationUnit();
					final CUnitType unitType = multiSelectedUnit.getUnitType();
					 IconUI unitUI = this.war3MapViewer.getAbilityDataUI().getUnitUI(unitType.getTypeId());
					this.selectedUnitFrames[i].setTexture(unitUI.getIcon());
					this.selectedUnitFrames[i].setToolTip(unitUI.getToolTip());
					this.selectedUnitFrames[i].setUberTip(unitUI.getUberTip());
					this.selectedUnitFrames[i]
							.setLifeRatioRemaining(multiSelectedUnit.getLife() / multiSelectedUnit.getMaximumLife());
					final boolean useManaBar = multiSelectedUnit.getMaximumMana() > 0;
					this.selectedUnitFrames[i].setManaBarVisible(useManaBar);
					if (useManaBar) {
						this.selectedUnitFrames[i].setManaRatioRemaining(
								multiSelectedUnit.getMana() / multiSelectedUnit.getMaximumMana());
					}
					if (focused) {
						this.selectedUnitFrames[i].showFocused(this.rootFrame, this.uiViewport);
						if (useManaBar) {
							this.selectedUnitHighlightBackdrop[i].setHeight(this.frontQueueIconWidth * 1.75f);
						}
						else {
							this.selectedUnitHighlightBackdrop[i].setHeight(this.frontQueueIconWidth * 1.55f);
						}
						this.selectedUnitHighlightBackdrop[i].positionBounds(this.rootFrame, this.uiViewport);
					}
					else {
						this.selectedUnitFrames[i].showUnFocused(this.rootFrame, this.uiViewport);
					}
				}
			}
			this.simpleInfoPanelBuildingDetail.setVisible(false);
			this.simpleInfoPanelItemDetail.setVisible(false);
			this.simpleInfoPanelDestructableDetail.setVisible(false);
			this.simpleInfoPanelUnitDetail.setVisible(false);
			this.simpleBuildingBuildTimeIndicator.setVisible(false);
			this.simpleBuildTimeIndicator.setVisible(false);
			this.simpleHeroLevelBar.setVisible(false);
			this.attack1Icon.setVisible(false);
			this.attack2Icon.setVisible(false);
			this.armorIcon.setVisible(false);
			this.heroInfoPanel.setVisible(false);
			this.selectWorkerInsideFrame.setVisible(false);
			this.smashBuffStatusBar.setVisible(false);
		}
		else {
			for (final QueueIcon queueIconFrame : this.queueIconFrames) {
				queueIconFrame.setVisible(false);
			}
			this.simpleInfoPanelBuildingDetail.setVisible(false);
			this.simpleInfoPanelItemDetail.setVisible(false);
			this.simpleInfoPanelDestructableDetail.setVisible(false);
			this.simpleInfoPanelUnitDetail.setVisible(!multiSelect);
			final boolean constructing = simulationUnit.isConstructingOrUpgrading();
			this.smashBuffStatusBar.setVisible(!multiSelect && !simulationUnit.isBuilding() && !constructing);
			final CAbilityCargoHold cargoData = simulationUnit.getCargoData();
			if ((cargoData != null) && !cargoData.isEmpty() && !multiSelect && !constructing) {
				final String unitTypeName = simulationUnit.getUnitType().getName();
				this.attack1Icon.setVisible(false);
				this.attack2Icon.setVisible(false);
				this.armorIcon.setVisible(false);
				this.heroInfoPanel.setVisible(false);
				this.simpleBuildTimeIndicator.setVisible(false);
				this.simpleBuildingBuildTimeIndicator.setVisible(false);
				this.selectWorkerInsideFrame.setVisible(false);

				this.simpleClassValue.setVisible(!simulationUnit.isBuilding());
				this.rootFrame.setText(this.simpleNameValue, unitTypeName);
				this.rootFrame.setText(this.simpleClassValue, "");
				this.simpleHeroLevelBar.setVisible(false);

				for (int i = 0; i < this.cargoUnitFrames.length; i++) {
					final boolean cargoCapacityPresent = i < cargoData.getCargoCapacity();
					final boolean cargoUnitPresent = i < cargoData.getCargoCount();
					this.cargoUnitFrames[i].setVisible(cargoUnitPresent);
					this.cargoBackdrop[i].setVisible(cargoCapacityPresent);
					if (cargoUnitPresent) {
						final CUnit cargoContainedUnit = cargoData.getUnit(i);
						 UnitIconUI unitUI = this.war3MapViewer.getAbilityDataUI()
								.getUnitUI(cargoContainedUnit.getTypeId());
						this.cargoUnitFrames[i].setTexture(unitUI.getIcon());
						if (cargoContainedUnit.isHero()) {
							this.cargoUnitFrames[i].setToolTip(cargoContainedUnit.getHeroData().getProperName());
							this.cargoUnitFrames[i]
									.setUberTip("Level " + cargoContainedUnit.getHeroData().getHeroLevel());
						}
						else {
							this.cargoUnitFrames[i].setToolTip(cargoContainedUnit.getUnitType().getName());
							this.cargoUnitFrames[i].setUberTip(unitUI.getUberTip());
						}
						this.cargoUnitFrames[i].setLifeRatioRemaining(
								cargoContainedUnit.getLife() / cargoContainedUnit.getMaximumLife());
						this.cargoUnitFrames[i].showFocused(this.rootFrame, this.uiViewport);
						final boolean manaBar = cargoContainedUnit.getMaximumMana() > 0;
						this.cargoUnitFrames[i].setManaBarVisible(manaBar);
						if (manaBar) {
							this.cargoUnitFrames[i].setManaRatioRemaining(
									cargoContainedUnit.getMana() / cargoContainedUnit.getMaximumMana());
						}
					}
					else {
						this.cargoUnitFrames[i].setTexture(null);
					}
				}
			}
			else {
				for (int i = 0; i < this.cargoUnitFrames.length; i++) {
					this.cargoUnitFrames[i].setVisible(false);
				}
				final CUnitType unitType = simulationUnit.getUnitType();
				final String unitTypeName = unitType.getName();

				final boolean anyAttacks = simulationUnit.getCurrentAttacks().size() > 0;
				final UIFrame localArmorIcon = this.armorIcon;
				final TextureFrame localArmorIconBackdrop = this.armorIconBackdrop;
				final StringFrame localArmorInfoPanelIconValue = this.armorInfoPanelIconValue;
				final StringFrame localArmorInfoPanelIconLevel = this.armorInfoPanelIconLevel;
				if (anyAttacks && !constructing) {
					War3ID weaponUpgradeId = unitType.getUpgradeClassToType().get(CUpgradeClass.MELEE);
					if (weaponUpgradeId == null) {
						weaponUpgradeId = unitType.getUpgradeClassToType().get(CUpgradeClass.RANGED);
						if (weaponUpgradeId == null) {
							weaponUpgradeId = unitType.getUpgradeClassToType().get(CUpgradeClass.ARTILLERY);
						}
					}
					final boolean weaponUpgradeLevelVisible = weaponUpgradeId != null;
					final InfoPanelIconBackdrops damageBackdrops = weaponUpgradeLevelVisible ? this.damageBackdrops
							: this.damageBackdropsNeutral;
					final CUnitAttack attackOne = simulationUnit.getCurrentAttacks().get(0);
					this.attack1Icon.setVisible(true);// attackOne.isShowUI());
					this.attack1IconBackdrop.setTexture(damageBackdrops.getTexture(attackOne.getAttackType()));
					String attackOneDmgText = attackOne.getMinDamageDisplay() + " - " + attackOne.getMaxDamageDisplay();
					final int attackOneTemporaryDamageBonus = attackOne.getTotalTemporaryDamageBonus();
					if (attackOneTemporaryDamageBonus != 0) {
						attackOneDmgText += (attackOneTemporaryDamageBonus > 0 ? "|cFF00FF00 +" : "|cFFFF0000 ")
								+ attackOneTemporaryDamageBonus + "";
					}
					this.rootFrame.setText(this.attack1InfoPanelIconValue, attackOneDmgText);
					this.attack1InfoPanelIconLevel.setVisible(weaponUpgradeLevelVisible);
					if (weaponUpgradeLevelVisible) {
						this.rootFrame.setText(this.attack1InfoPanelIconLevel,
								Integer.toString(
										this.war3MapViewer.simulation.getPlayer(simulationUnit.getPlayerIndex())
												.getTechtreeUnlocked(weaponUpgradeId)));
					}
					if (simulationUnit.getCurrentAttacks().size() > 1) {
						final CUnitAttack attackTwo = simulationUnit.getCurrentAttacks().get(1);
						this.attack2Icon.setVisible(attackTwo.isShowUI());
						this.attack2IconBackdrop.setTexture(damageBackdrops.getTexture(attackTwo.getAttackType()));
						String attackTwoDmgText = attackTwo.getMinDamageDisplay() + " - "
								+ attackTwo.getMaxDamageDisplay();
						final int attackTwoTemporaryDamageBonus = attackTwo.getTotalTemporaryDamageBonus();
						if (attackTwoTemporaryDamageBonus != 0) {
							attackTwoDmgText += (attackTwoTemporaryDamageBonus > 0 ? "|cFF00FF00 +" : "|cFFFF0000 ")
									+ attackTwoTemporaryDamageBonus + "";
						}
						this.rootFrame.setText(this.attack2InfoPanelIconValue, attackTwoDmgText);
						this.attack2InfoPanelIconLevel.setVisible(weaponUpgradeLevelVisible);
						if (weaponUpgradeLevelVisible) {
							this.rootFrame.setText(this.attack2InfoPanelIconLevel,
									Integer.toString(
											this.war3MapViewer.simulation.getPlayer(simulationUnit.getPlayerIndex())
													.getTechtreeUnlocked(weaponUpgradeId)));
						}
					}
					else {
						this.attack2Icon.setVisible(false);
					}

					this.smashArmorIconWrapper.addSetPoint(
							new SetPoint(FramePoint.TOPLEFT, this.simpleInfoPanelUnitDetail, FramePoint.TOPLEFT,
									GameUI.convertX(this.uiViewport, 0f), GameUI.convertY(this.uiViewport, -0.0705f)));
					this.smashArmorIconWrapper.positionBounds(this.rootFrame, this.uiViewport);
					this.armorIcon.positionBounds(this.rootFrame, this.uiViewport);
				}
				else {
					this.attack1Icon.setVisible(false);
					this.attack2Icon.setVisible(false);

					this.smashArmorIconWrapper.addSetPoint(
							new SetPoint(FramePoint.TOPLEFT, this.simpleInfoPanelUnitDetail, FramePoint.TOPLEFT,
									GameUI.convertX(this.uiViewport, 0f), GameUI.convertY(this.uiViewport, -0.040f)));
					this.smashArmorIconWrapper.positionBounds(this.rootFrame, this.uiViewport);
					this.armorIcon.positionBounds(this.rootFrame, this.uiViewport);
				}

				final CAbilityHero heroData = simulationUnit.getHeroData();
				final boolean hero = heroData != null;
				this.heroInfoPanel.setVisible(hero);
				if (hero) {
					final CPrimaryAttribute primaryAttribute = simulationUnit.getUnitType().getPrimaryAttribute();
					String iconKey;
										{
						final Object _sw115 = primaryAttribute;
							if ((((Enum<?>) _sw115).name().equals("AGILITY"))) {

														iconKey = "InfoPanelIconHeroIconAGI";


							}
							else if ((((Enum<?>) _sw115).name().equals("INTELLIGENCE"))) {

														iconKey = "InfoPanelIconHeroIconINT";


							}
							else if ((((Enum<?>) _sw115).name().equals("STRENGTH"))) {

														iconKey = "InfoPanelIconHeroIconSTR";


							}
							else {

														iconKey = "InfoPanelIconHeroIconSTR";


							}
					}
					this.primaryAttributeIcon.setTexture(iconKey, this.rootFrame);

					this.rootFrame.setText(this.strengthValue, heroData.getStrength().getDisplayText());
					this.rootFrame.setText(this.agilityValue, heroData.getAgility().getDisplayText());
					this.rootFrame.setText(this.intelligenceValue, heroData.getIntelligence().getDisplayText());
					final String infopanelLevelClass = this.rootFrame.getTemplates()
							.getDecoratedString("INFOPANEL_LEVEL_CLASS").replace("%u", "%d"); // :(
					final int heroLevel = heroData.getHeroLevel();
					this.simpleClassValue.setVisible(true);
					this.rootFrame.setText(this.simpleClassValue,
							String.format(infopanelLevelClass, heroLevel, unitTypeName));
					this.rootFrame.setText(this.simpleNameValue, heroData.getProperName());
					this.simpleHeroLevelBar.setVisible(true);
					 CGameplayConstants gameplayConstants = this.war3MapViewer.simulation.getGameplayConstants();
					this.simpleHeroLevelBar
							.setValue((heroData.getXp() - gameplayConstants.getNeedHeroXPSum(heroLevel - 1))
									/ (float) gameplayConstants.getNeedHeroXP(heroLevel));
				}
				else {
					this.simpleClassValue.setVisible(!simulationUnit.isBuilding());
					this.rootFrame.setText(this.simpleNameValue, unitTypeName);
					String classText = null;
					for (final CUnitClassification classification : simulationUnit.getClassifications()) {
						if (classification.getDisplayName() != null) {
							classText = classification.getDisplayName();
						}
					}
					if (classText != null) {
						this.rootFrame.setText(this.simpleClassValue, classText);
					}
					else {
						this.rootFrame.setText(this.simpleClassValue, "");
					}
					this.simpleHeroLevelBar.setVisible(false);
				}

				localArmorIcon.setVisible(!constructing);
				this.simpleBuildTimeIndicator.setVisible(constructing);
				this.simpleBuildingBuildTimeIndicator.setVisible(false);
				if (constructing) {
					War3ID constructingTypeId = simulationUnit.getTypeId();
					if (simulationUnit.isUpgrading()) {
						constructingTypeId = simulationUnit.getUpgradeIdType();
					}

					this.rootFrame.setText(this.simpleBuildingActionLabel,
							this.rootFrame.getTemplates().getDecoratedString("CONSTRUCTING"));
					this.queueIconFrames[0].setVisible(true);
					 UnitIconUI constructingUnitUI = this.war3MapViewer.getAbilityDataUI()
							.getUnitUI(constructingTypeId);
					this.queueIconFrames[0].setTexture(constructingUnitUI.getIcon());
					this.queueIconFrames[0].setToolTip(constructingUnitUI.getToolTip());
					this.queueIconFrames[0].setUberTip(constructingUnitUI.getUberTip());
					if ((simulationUnit.getWorker() != null) && !simulationUnit.isConstructionConsumesWorker()
							&& !simulationUnit.isConstructingPaused()) {
						this.selectWorkerInsideFrame.setVisible(true);
						this.selectWorkerInsideFrame.setTexture(this.war3MapViewer.getAbilityDataUI()
								.getUnitUI(simulationUnit.getWorker().getTypeId()).getIcon());
					}
					else {
						this.selectWorkerInsideFrame.setVisible(false);
					}
				}
				else {
					this.rootFrame.setText(this.simpleBuildingActionLabel, "");
					this.selectWorkerInsideFrame.setVisible(false);
				}
				final War3ID armorUpgradeId = unitType.getUpgradeClassToType().get(CUpgradeClass.ARMOR);
				final boolean armorUpgradeLevelVisible = armorUpgradeId != null;
				final Texture defenseTexture = (armorUpgradeLevelVisible ? this.defenseBackdrops
						: this.defenseBackdropsNeutral).getTexture(simulationUnit.getDefenseType());
				if (defenseTexture == null) {
					throw new RuntimeException(simulationUnit.getDefenseType() + " can't find texture!");
				}
				localArmorIconBackdrop.setTexture(defenseTexture);

				String defenseDisplayString;
				if (simulationUnit.isInvulnerable()) {
					defenseDisplayString = this.rootFrame.getTemplates().getDecoratedString("INVULNERABLE");
				}
				else {
					defenseDisplayString = Integer.toString(simulationUnit.getCurrentDefenseDisplay());
					final float temporaryDefenseBonus = simulationUnit.getTotalTemporaryDefenseBonus();
					if (temporaryDefenseBonus != 0) {
						if (temporaryDefenseBonus > 0) {
							defenseDisplayString += "|cFF00FF00 +" + String.format("%.1f", temporaryDefenseBonus) + "";
						}
						else {
							defenseDisplayString += "|cFFFF0000 " + String.format("%.1f", temporaryDefenseBonus) + "";
						}
					}
				}
				this.rootFrame.setText(localArmorInfoPanelIconValue, defenseDisplayString);
				localArmorInfoPanelIconLevel.setVisible(armorUpgradeLevelVisible);
				if (armorUpgradeLevelVisible) {
					this.rootFrame.setText(localArmorInfoPanelIconLevel, Integer.toString(this.war3MapViewer.simulation
							.getPlayer(simulationUnit.getPlayerIndex()).getTechtreeUnlocked(armorUpgradeId)));
				}
			}
		}
		CAbilityInventory inventory = simulationUnit.getInventoryData();
		boolean inventoryEnabled = simulationUnit.getPlayerIndex() == this.war3MapViewer.getLocalPlayerIndex();
		if (inventory == null) {
			final CAbilityNeutralBuilding neutralBuildingData = simulationUnit.getNeutralBuildingData();
			if (neutralBuildingData != null) {
				final CUnit selectedPlayerUnit = neutralBuildingData
						.getSelectedPlayerUnit(this.war3MapViewer.getLocalPlayerIndex());
				if (selectedPlayerUnit != null) {
					inventory = selectedPlayerUnit.getInventoryData();
					inventoryEnabled = false;
				}
			}
		}
		this.inventoryCover.setVisible(inventory == null);
		this.activationReceiverPreviewCallback.setup(this.war3MapViewer.simulation.getUnitData(),
				this.war3MapViewer.simulation.getUpgradeData(), this.rootFrame.getTemplates());
		if (inventory != null) {
			this.inventoryBarFrame.setVisible(true);
			int index = 0;
			for (int i = 0; i < INVENTORY_HEIGHT; i++) {
				for (int j = 0; j < INVENTORY_WIDTH; j++) {
					final CommandCardIcon inventoryIcon = this.inventoryIcons[i][j];
					final CItem item = inventory.getItemInSlot(index);
					if (item != null) {
						 ItemUI itemUI = this.war3MapViewer.getAbilityDataUI().getItemUI(item.getTypeId());
						final IconUI iconUI = itemUI.getIconUI();
						final CItemType itemType = item.getItemType();
						// TODO: below we set menu=false, this is bad, item should be based on item abil
						final boolean activelyUsed = itemType.isActivelyUsed() && inventoryEnabled;
						final boolean pawnable = item.isPawnable();
						final String uberTip = iconUI.getUberTip();
						this.recycleStringBuilder.setLength(0);
						if (pawnable) {
							this.recycleStringBuilder
									.append(this.rootFrame.getTemplates().getDecoratedString("ITEM_PAWN_TOOLTIP"));
							this.recycleStringBuilder.append("|n");
						}
						if (activelyUsed) {
							this.recycleStringBuilder
									.append(this.rootFrame.getTemplates().getDecoratedString("ITEM_USE_TOOLTIP"));
							this.recycleStringBuilder.append("|n");
						}
						inventory.checkCanUse(this.war3MapViewer.simulation, this.selectedUnit.getSimulationUnit(),
								OrderIds.itemuse00 + index, this.activationReceiverPreviewCallback.reset());
						this.recycleStringBuilder.append(uberTip);
						inventoryIcon.setCommandButtonData(
								inventoryEnabled ? iconUI.getIcon() : iconUI.getIconDisabled(), 0,
								activelyUsed ? OrderIds.itemuse00 + index : 0, index + 1, activelyUsed, false, false,
								itemUI.getName(), this.recycleStringBuilder.toString(), '\0',
								(int) StrictMath.ceil(itemType.getGoldCost()
										* this.war3MapViewer.simulation.getGameplayConstants().getPawnItemRate()),
								itemType.getLumberCost(), 0, 0, false,
								this.activationReceiverPreviewCallback.getCooldownRemaining(),
								this.activationReceiverPreviewCallback.getCooldownMax(),
								item.getCharges() > 0 ? item.getCharges() : -1);
					}
					else {
						if (index >= inventory.getItemCapacity()) {
							inventoryIcon.setCommandButtonData(this.consoleInventoryNoCapacityTexture, 0, 0, 0, false,
									false, false, null, null, '\0', 0, 0, 0, 0, false, 0, 0, -1);
						}
						else {
							if (this.draggingItem != null) {
								inventoryIcon.setCommandButtonData(null, 0, 0, index + 1, true, false, false, null,
										null, '\0', 0, 0, 0, 0, false, 0, 0, -1);
							}
							else {
								inventoryIcon.clear();
							}
						}
					}
					index++;
				}
			}
		}
		clearAndRepopulateCommandCard();
		updateBuildTimeIndicators();
	}

	private void clearCommandCard() {
		for (int j = 0; j < COMMAND_CARD_HEIGHT; j++) {
			for (int i = 0; i < COMMAND_CARD_WIDTH; i++) {
				this.commandCard[j][i].clear();
			}
		}
		for (int i = 0; i < BUFF_DISPLAY_MAX; i++) {
			this.buffBarIcons[i].clear();
		}
		this.currentBuffBarIconIndex = 0;
	}

	@Override
	public void commandButton(final int buttonPositionX, final int buttonPositionY, final Texture icon,
			final int abilityHandleId, final int orderId, final int autoCastId, final boolean active,
			final boolean autoCastActive, final boolean menuButton, final String tip, final String uberTip,
			final char hotkey, final int goldCost, final int lumberCost, final int foodCost, final int manaCost,
			final float cooldownRemaining, final float cooldownMax, final int numberOverlay) {
new MeleeUIMethodsPart7(this, COMMAND_CARD_HEIGHT, COMMAND_CARD_WIDTH).run(buttonPositionX, buttonPositionY, icon, abilityHandleId, orderId, autoCastId, active, autoCastActive, menuButton, tip, uberTip, hotkey, goldCost, lumberCost, foodCost, manaCost, cooldownRemaining, cooldownMax, numberOverlay);
}

	@Override
	public void buff(final Texture icon, final int level, final String tip, final String uberTip) {
		if ((this.selectedUnit == null) || !this.selectedUnit.getSimulationUnit().isBuilding()) {
			if (this.currentBuffBarIconIndex < this.buffBarIcons.length) {
				this.buffBarIcons[this.currentBuffBarIconIndex++].set(icon, tip, uberTip);
			}
		}
	}

	@Override
	public void timedLifeBar(final int level, final String toolTip, final float durationRemaining,
			final float durationMax) {
		this.simpleProgressIndicatorDurationRemaining = durationRemaining;new MeleeUITimedLifeBarPart1(this, toolTip, durationMax, durationRemaining).run();
	}

	@Override
	public void resize(final int width, final int height) {
		this.cameraManager.resize(setupWorldFrameViewport(width, height));new MeleeUIResizePart1(this).run();
		if (this.rootFrame.isAutoPosition()) {
			this.rootFrame.positionBounds(this.rootFrame, this.uiViewport);
		}
	}

	private Rectangle setupWorldFrameViewport(final int width, final int height) {
		this.tempRect.x = 0;new MeleeUISetupWorldFrameViewportPart1(this, width, height).run();
		return this.tempRect;
	}

	public void positionPortrait() {
		if (this.cinematicPanel.isVisible()) {
			this.portrait.portraitScene.show = false;
		}
		else {
			this.portrait.portraitScene.show = true;new MeleeUIPositionPortraitPart1(this).run();
		}

		this.tempRect.x = this.projectionTemp1.x + this.uiViewport.getScreenX();new MeleeUIPositionPortraitPart2(this).run();
	}



	@Override
	public void lifeChanged() {
new MeleeUIMethodsPart4(this).run();
}

	@Override
	public void hideStateChanged() {
		if (this.selectedUnit == null) {
			return;
		}
		if (this.selectedUnit.getSimulationUnit().isHidden() || !this.selectedUnit.getSimulationUnit()
				.isVisible(this.war3MapViewer.simulation, this.war3MapViewer.getLocalPlayerIndex())) {
			removeSubGroupHighlightSelectedUnitFromSelection();
		}
	}

	 void removeSubGroupHighlightSelectedUnitFromSelection() {
		final RenderUnit preferredSelectionReplacement = this.selectedUnit.getPreferredSelectionReplacement();new MeleeUIRemoveSubGroupHighlightSelectedUnitFromSelectionPart1(this, preferredSelectionReplacement).run();
		if (this.draggingItem != null) {
			setDraggingItem(null);
		}
	}

	@Override
	public void manaChanged() {
		final int maximumMana = this.selectedUnit.getSimulationUnit().getMaximumMana();
		if (maximumMana > 0) {
			this.rootFrame.setText(this.unitManaText,
					FastNumberFormat.formatWholeNumber(this.selectedUnit.getSimulationUnit().getMana()) + " / "
							+ maximumMana);
		}
		else {
			this.rootFrame.setText(this.unitManaText, "");
		}
	}

	@Override
	public void goldChanged() {
		this.rootFrame.setText(this.resourceBarGoldText, Integer.toString(this.localPlayer.getGold()));
	}

	@Override
	public void lumberChanged() {
		this.rootFrame.setText(this.resourceBarLumberText, Integer.toString(this.localPlayer.getLumber()));
	}

	@Override
	public void foodChanged() {
		 int foodCap = this.localPlayer.getFoodCap();
		if (foodCap == 0) {
			this.rootFrame.setText(this.resourceBarSupplyText, Integer.toString(this.localPlayer.getFoodUsed()));new MeleeUIFoodChangedPart1(this).run();
		}
		else {
			this.rootFrame.setText(this.resourceBarSupplyText, this.localPlayer.getFoodUsed() + "/" + foodCap);new MeleeUIFoodChangedPart2(this, foodCap).run();
		}
	}

	@Override
	public void upkeepChanged() {
		this.rootFrame.setText(this.resourceBarUpkeepText, "Upkeep NYI");new MeleeUIUpkeepChangedPart1(this).run();
	}

	@Override
	public void heroDeath() {
		if (this.selectedUnit != null) {
			if (this.selectedUnit.getSimulationUnit().getUnitType().isRevivesHeroes()) {
				reloadSelectedUnitUI(this.selectedUnit);
			}
		}
	}

	@Override
	public void heroTokensChanged() {
		// TODO Auto-generated method stub
	}

	@Override
	public void ordersChanged() {
		reloadSelectedUnitUI(this.selectedUnit);
		if (this.mouseOverUIFrame instanceof ClickableActionFrame) {
			loadTooltip((ClickableActionFrame) this.mouseOverUIFrame);
		}
	}

	@Override
	public void heroStatsChanged() {
		reloadSelectedUnitUI(this.selectedUnit);
	}

	@Override
	public void attacksChanged() {
		reloadSelectedUnitUI(this.selectedUnit);
	}

	@Override
	public void abilitiesChanged() {
		reloadSelectedUnitUI(this.selectedUnit);
	}

	@Override
	public void inventoryChanged() {
		reloadSelectedUnitUI(this.selectedUnit);
	}

	@Override
	public void queueChanged() {
		reloadSelectedUnitUI(this.selectedUnit);
	}

	 void clearAndRepopulateCommandCard() {
		clearCommandCard();
		 AbilityDataUI abilityDataUI = this.war3MapViewer.getAbilityDataUI();
		final int menuOrderId = getSubMenuOrderId();
		if ((this.activeCommand != null) && (this.draggingItem == null)) {
			final IconUI cancelUI = abilityDataUI.getCancelUI();
			commandButton(cancelUI.getButtonPositionX(), cancelUI.getButtonPositionY(), cancelUI.getIcon(), 0,
					menuOrderId, 0, false, false, true, cancelUI.getToolTip(), cancelUI.getUberTip(),
					cancelUI.getHotkey(), 0, 0, 0, 0, 0, 0, -1);
		}
		else {
			if (menuOrderId != 0) {
				final int exitOrderId = this.subMenuOrderIdStack.size() > 1
						? this.subMenuOrderIdStack.get(this.subMenuOrderIdStack.size() - 2)
						: 0;
				final IconUI cancelUI = abilityDataUI.getCancelUI();
				commandButton(cancelUI.getButtonPositionX(), cancelUI.getButtonPositionY(), cancelUI.getIcon(), 0,
						exitOrderId, 0, false, false, true, cancelUI.getToolTip(), cancelUI.getUberTip(),
						cancelUI.getHotkey(), 0, 0, 0, 0, 0, 0, -1);
			}
			this.selectedUnit.populateCommandCard(this.war3MapViewer.simulation, this.rootFrame, this, abilityDataUI,
					menuOrderId, this.selectedUnits.size() > 1, this.war3MapViewer.getLocalPlayerIndex());
		}
	}

	private int getSubMenuOrderId() {
		return this.subMenuOrderIdStack.isEmpty() ? 0
				: this.subMenuOrderIdStack.get(this.subMenuOrderIdStack.size() - 1);
	}

	public RenderUnit getSelectedUnit() {
		return this.selectedUnit;
	}

	@Override
	public boolean keyDown(final int keycode) {
return new MeleeUIMethodsPart5(this, COMMAND_CARD_WIDTH, COMMAND_CARD_HEIGHT).run(keycode);
}

	@Override
	public boolean keyUp(final int keycode) {
		if (!this.userControlEnabled) {
			return false;
		}
		return this.cameraManager.keyUp(keycode);
	}

	@Override
	public boolean scrolled(final float amountX, final float amountY) {
return new MeleeUIMethodsPart3(this).run(amountX, amountY);
}

	@Override
public boolean touchDown(final int screenX, final int screenY, final float worldScreenY, final int button) {
return new MeleeUIMethodsPart1(this, screenCoordsVector, clickLocationTemp2, clickLocationTemp).run(screenX, screenY, worldScreenY, button);
}

	 void advanceSelectedSubGroup() {
		boolean foundSubSelection = false;
		for (final RenderUnit unit : this.selectedUnits) {
			if (foundSubSelection) {
				if (!unit.groupsWith(this.selectedUnit)) {
					selectUnit(unit);
					return;
				}
			}
			else if (unit == this.selectedUnit) {
				foundSubSelection = true;
			}
		}
		if (!this.selectedUnits.isEmpty()) {
			selectUnit(this.selectedUnits.get(0));
		}
	}

	 void advanceSelectedSubGroupReverse() {
		boolean foundSubSelection = false;
		for (int i = this.selectedUnits.size() - 1; i >= 0; i--) {
			final RenderUnit unit = this.selectedUnits.get(i);
			if (foundSubSelection) {
				if (!unit.groupsWith(this.selectedUnit)) {
					selectUnit(unit);
					return;
				}
			}
			else if (unit == this.selectedUnit) {
				foundSubSelection = true;
			}
		}
		if (!this.selectedUnits.isEmpty()) {
			selectUnit(this.selectedUnits.get(this.selectedUnits.size() - 1));
		}
	}

	void useActiveCommandOnUnit(final boolean shiftDown, final RenderWidget rayPickUnit) {
new MeleeUIMethodsPart6(this).run(shiftDown, rayPickUnit);
}

	 void rightClickMove(final int screenX, final float worldScreenY) {
		this.war3MapViewer.getClickLocation(clickLocationTemp, screenX, (int) worldScreenY,
				(getSelectedUnit() != null) && getSelectedUnit().getSimulationUnit().isMovementOnWaterAllowed(), true);final MeleeUIRightClickMovePart1 _s45h = new MeleeUIRightClickMovePart1(this, clickLocationTemp2, clickLocationTemp);
_s45h.run();
boolean rallied = _s45h.rallied;boolean ordered = _s45h.ordered;
		for (final RenderUnit unit : this.selectedUnits) {
			if (unit.getSimulationUnit().getPlayerIndex() == this.war3MapViewer.getLocalPlayerIndex()) {
				for (final CAbility ability : unit.getSimulationUnit().getAbilities()) {
					ability.checkCanUse(this.war3MapViewer.simulation, unit.getSimulationUnit(), OrderIds.smart,
							BooleanAbilityActivationReceiver.INSTANCE);
					if (BooleanAbilityActivationReceiver.INSTANCE.isOk()) {
						ability.checkCanTarget(this.war3MapViewer.simulation, unit.getSimulationUnit(), OrderIds.smart,
								clickLocationTemp2, PointAbilityTargetCheckReceiver.INSTANCE);final MeleeUIRightClickMovePart3 _s45hA = new MeleeUIRightClickMovePart3(this);
_s45hA.run();
Vector2 target = _s45hA.target;
						if (target != null) {
							this.unitOrderListener.issuePointOrder(unit.getSimulationUnit().getHandleId(),
									ability.getHandleId(), OrderIds.smart, clickLocationTemp2.x, clickLocationTemp2.y,
									isShiftDown());final MeleeUIRightClickMovePart2 _s45r2 = new MeleeUIRightClickMovePart2(this, ability, ordered, rallied);
_s45r2.run();
rallied = _s45r2.rallied;
						}
					}
				}
			}

		}

		if (ordered) {
			if (getSelectedUnit().soundset.yes.playUnitResponse(this.war3MapViewer.worldScene.audioContext,
					getSelectedUnit())) {
				portraitTalk(getSelectedUnit().soundset.yes);
			}
			if (rallied) {
				this.war3MapViewer.getUiSounds().getSound("RallyPointPlace").play(this.uiScene.audioContext, 0, 0, 0);
			}
			this.selectedSoundCount = 0;
		}
	}

	void selectWidgets(final List<RenderWidget> selectedUnits) {
		if ((selectedUnits.size() == 1) && (selectedUnits.get(0) instanceof RenderItem)) {
			final RenderItem selectedItem = (RenderItem) selectedUnits.get(0);new MeleeUISelectWidgetsPart2(this, selectedItem).run();
			return;
		}
		if ((selectedUnits.size() == 1) && (selectedUnits.get(0) instanceof RenderDestructable)) {
			final RenderDestructable selectedItem = (RenderDestructable) selectedUnits.get(0);new MeleeUISelectWidgetsPart3(this, selectedItem).run();
			return;
		}
		final List<RenderUnit> units = new ArrayList<>();new MeleeUISelectWidgetsPart1(this, units, selectedUnits).run();
	}

	 void selectItem(RenderItem selectedItem) {
		selectUnit(null);new MeleeUISelectItemPart1(this, selectedItem).run();
	}

	 void selectDestructable(RenderDestructable selectedItem) {
		selectUnit(null);new MeleeUISelectDestructablePart1(this, selectedItem).run();
	}

	 void selectUnits(final List<RenderUnit> selectedUnits) {
		final List<RenderUnit> prevSelectedUnits = this.selectedUnits;
		this.selectedUnits = selectedUnits;
		if (!selectedUnits.isEmpty()) {
			final RenderUnit unit = selectedUnits.get(0);
			boolean selectionChanged = (unit != this.selectedUnit)
					|| (prevSelectedUnits.size() != selectedUnits.size());
			for (int i = 0; (i < prevSelectedUnits.size()) && (i < selectedUnits.size()); i++) {
				if (prevSelectedUnits.get(i) != selectedUnits.get(i)) {
					selectionChanged = true;
				}
			}
			boolean playedNewSound = false;
			if (selectionChanged) {
				this.selectedSoundCount = 0;
			}
			UnitSound USAudio = null;
			if ((unit.getSimulationUnit().getPlayerIndex() == this.war3MapViewer.getLocalPlayerIndex())
					|| (unit.getSimulationUnit().getUnitType().getRace() == CUnitRace.CRITTERS)
					|| ((unit.getSimulationUnit().getUnitType().getRace() == CUnitRace.OTHER)
							&& (unit.getSimulationUnit().getPlayerIndex() == (WarsmashConstants.MAX_PLAYERS - 1)))) {
				if (unit.soundset != null) {
					UnitSound ackSoundToPlay = unit.soundset.what;
					int soundIndex;
					final int pissedSoundCount = unit.soundset.pissed.getSoundCount();
					if (unit.getSimulationUnit().isConstructing()) {
						ackSoundToPlay = this.war3MapViewer.getUiSounds()
								.getSound(this.rootFrame.getSkinField("ConstructingBuilding"));
						soundIndex = (int) (Math.random() * ackSoundToPlay.getSoundCount());
					}
					else {
						if ((this.selectedSoundCount >= 3) && (pissedSoundCount > 0)) {
							soundIndex = this.selectedSoundCount - 3;
							ackSoundToPlay = unit.soundset.pissed;
						}
						else {
							soundIndex = (int) (Math.random() * ackSoundToPlay.getSoundCount());
						}
					}
					if ((ackSoundToPlay != null) && ackSoundToPlay
							.playUnitResponse(this.war3MapViewer.worldScene.audioContext, unit, soundIndex)) {
						this.selectedSoundCount++;
						if ((this.selectedSoundCount - 3) >= pissedSoundCount) {
							this.selectedSoundCount = 0;
						}
						USAudio = ackSoundToPlay;
						playedNewSound = true;
					}
				}
			}
			else {
				this.war3MapViewer.getUiSounds().getSound("InterfaceClick").play(this.uiScene.audioContext, 0, 0, 0);
			}
			if (selectionChanged) {
				for (final MeleeUIMultiSelectUnitStateListener listener : this.multiSelectUnitStateListeners) {
					listener.dispose();
				}
				this.multiSelectUnitStateListeners.clear();
				selectUnit(unit);
				if (selectedUnits.size() > 1) {
					int index = 0;
					for (final RenderUnit renderUnit : selectedUnits) {
						if (index >= 12) {
							break; // TODO handle >12 unit selections
						}
						final MeleeUIMultiSelectUnitStateListener multiSelectUnitStateListener = new MeleeUIMultiSelectUnitStateListener(this, renderUnit, index++);
						renderUnit.getSimulationUnit().addStateListener(multiSelectUnitStateListener);
						this.multiSelectUnitStateListeners.add(multiSelectUnitStateListener);
					}
				}
			}
			if (playedNewSound) {
				portraitTalk(USAudio);
			}
		}
		else {
			selectUnit(null);
		}
	}

	@Override
	public boolean touchUp(final int screenX, final int screenY, final float worldScreenY, final int button) {
		if (button == Input.Buttons.FORWARD) {
			return false;
		}
		else if (button == Input.Buttons.BACK) {
			return false;
		}
		if (!this.userControlEnabled) {
			return false;
		}
		this.currentlyDraggingPointer = -1;final MeleeUITouchUpPart1 _s45h = new MeleeUITouchUpPart1(this, screenCoordsVector, worldScreenY, screenX, screenY, button);
_s45h.run();
String soundKey = _s45h.soundKey;
		return false;
	}

	 void processSelectNearbyUnits(final List<RenderWidget> unitList, final boolean shiftDown,
			final RenderUnit mouseOverUnit) {
		this.war3MapViewer.simulation.getWorldCollision().enumUnitsInRect(
				new Rectangle(this.mouseOverUnit.getX() - 1024, this.mouseOverUnit.getY() - 1024, 2048, 2048),
				new MeleeUIAnon201(this, mouseOverUnit, shiftDown, unitList));
	}

	void processClickSelect(final List<RenderWidget> unitList, final boolean shiftDown,
			final RenderWidget mouseOverUnit) {
		if (shiftDown) {
			if (this.selectedUnits.contains(mouseOverUnit)) {
				unitList.remove(mouseOverUnit);
			}
			else {
				unitList.add(mouseOverUnit);
			}
		}
		else {
			unitList.add(mouseOverUnit);
		}
	}

	static boolean isShiftDown() {
		return Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT);
	}

	 static boolean isControlDown() {
		return Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) || Gdx.input.isKeyPressed(Input.Keys.CONTROL_RIGHT);
	}

	@Override
	public boolean touchDragged(final int screenX, final int screenY, final float worldScreenY, final int pointer) {
		if (!this.userControlEnabled) {
			return false;
		}
		screenCoordsVector.set(screenX, screenY);new MeleeUITouchDraggedPart4(this, screenCoordsVector).run();

		if (this.meleeUIMinimap.containsMouse(screenCoordsVector.x, screenCoordsVector.y)) {
			final Vector2 worldPoint = this.meleeUIMinimap.getWorldPointFromScreen(screenCoordsVector.x,
					screenCoordsVector.y);new MeleeUITouchDraggedPart2(this, worldPoint).run();
		}
		else {
			if (this.allowDrag) {
				if (null != this.mouseOverUnit) {
					this.war3MapViewer.clearUnitMouseOverHighlight();new MeleeUITouchDraggedPart3(this).run();
				}

				this.war3MapViewer.getClickLocationOnZPlane(clickLocationTemp, screenX, (int) worldScreenY,
						this.lastMouseDragStart.z);new MeleeUITouchDraggedPart1(this, clickLocationTemp, pointer).run();
			}
			else {
				if (this.mouseDownUIFrame != null) {
					this.mouseDownUIFrame.mouseDragged(this.rootFrame, this.uiViewport, screenCoordsVector.x,
							screenCoordsVector.y);
				}
			}
		}
		return false;
	}

	@Override
	public boolean mouseMoved(final int screenX, final int screenY, final float worldScreenY) {
		screenCoordsVector.set(screenX, screenY);final MeleeUIMouseMovedPart2 _s45h = new MeleeUIMouseMovedPart2(this, screenCoordsVector);
_s45h.run();
UIFrame hover = _s45h.hover;
		if (hover == null) {
			updateMouseOverUnit(screenX, worldScreenY);
		}
		else {
			this.war3MapViewer.clearUnitMouseOverHighlight();new MeleeUIMouseMovedPart3(this).run();
		}
		return false;
	}

	 void updateMouseOverUnit(final int screenX, final float worldScreenY) {
		final RenderWidget newMouseOverUnit;
		if (this.userControlEnabled) {
			newMouseOverUnit = this.war3MapViewer.rayPickUnit(screenX, worldScreenY, this.anyClickableUnitFilter);
		}
		else {
			newMouseOverUnit = null;
		}
		if (newMouseOverUnit != this.mouseOverUnit) {
			this.war3MapViewer.clearUnitMouseOverHighlight();new MeleeUIUpdateMouseOverUnitPart1(this, newMouseOverUnit).run();
		}
	}

	 void loadTooltip(final ClickableActionFrame mousedUIFrame) {
		final int goldCost = mousedUIFrame.getToolTipGoldCost();
		final int lumberCost = mousedUIFrame.getToolTipLumberCost();
		final int foodCost = mousedUIFrame.getToolTipFoodCost();
		final int manaCost = mousedUIFrame.getToolTipManaCost();
		final String toolTip = mousedUIFrame.getToolTip();
		final String uberTip = mousedUIFrame.getUberTip();
		if ((toolTip == null) || (uberTip == null)) {
			this.tooltipFrame.setVisible(false);
		}
		else {
			this.rootFrame.setText(this.tooltipUberTipText, uberTip);new MeleeUILoadTooltipPart1(this, toolTip, lumberCost, manaCost, foodCost, goldCost).run();
		}
	}

	public float getHeightRatioCorrection() {
		return this.heightRatioCorrection;
	}

	@Override
	public void queueIconClicked(final int index) {
new MeleeUIMethodsPart8(this).run(index);
}

	@Override
	public void dispose() {
		if (this.rootFrame != null) {
			this.rootFrame.dispose();
		}
	}





	@Override
	public GameCameraManager getCameraManager() {
		return this.cameraManager;
	}

	@Override
	public Music playMusic(final String musicField, final boolean random, int index) {
		return playMusicEx(musicField, random, index, 0, -1);
	}

	@Override
	public Music setMapMusic(String musicField, boolean random, int index) {
		return this.musicPlayer.setDefaultMusic(musicField, random, index);
	}

	@Override
	public void playMapMusic() {
		this.musicPlayer.playDefaultMusic();
	}

	@Override
	public Music playMusicEx(String musicField, boolean random, int index, int fromMSecs, int fadeInMSecs) {
		return this.musicPlayer.playMusicEx(musicField, random, index, fromMSecs, fadeInMSecs);
	}

	@Override
	public void stopMusic(boolean fadeOut) {
		this.musicPlayer.stopMusic();
	}

	@Override
	public void resumeMusic() {
		this.musicPlayer.resumeMusic();
	}

	@Override
	public void setMusicVolume(int volume) {
		this.musicPlayer.setVolume(volume);
	}

	@Override
	public void setMusicPlayPosition(int millisecs) {
		this.musicPlayer.setMusicPosition(millisecs);
	}

	@Override
	public void gameClosed() {
		this.musicPlayer.stopMusic();
	}

	@Override
	public Scene getUiScene() {
		return this.uiScene;
	}

	@Override
	public CTimerDialog createTimerDialog(final CTimer timer) {
		final UIFrame timerDialog = this.rootFrame.createFrame("TimerDialog", this.rootFrame, 0, 0);final MeleeUICreateTimerDialogPart1 _s45h = new MeleeUICreateTimerDialogPart1(this);
_s45h.run();
StringFrame valueFrame = _s45h.valueFrame;StringFrame titleFrame = _s45h.titleFrame;
		return new CTimerDialog(timer, timerDialog, valueFrame, titleFrame);
	}

	@Override
	public void displayTimedText(final float x, final float y, final float duration, final String message) {
		showGameMessage(message, duration); // TODO x y
	}

	@Override
	public void clearTextMessages() {
		for (final GameMessage gameMessage : this.gameMessages) {
			this.rootFrame.remove(gameMessage.stringFrame);
		}
		this.gameMessages.clear();
	}

	@Override
	public CScriptDialog createScriptDialog(final GlobalScope globalScope) {
		final SimpleFrame scriptDialog = (SimpleFrame) this.rootFrame.createFrame("ScriptDialog", this.rootFrame, 0, 0);final MeleeUICreateScriptDialogPart2 _s45p2 = new MeleeUICreateScriptDialogPart2(this, scriptDialog);
_s45p2.run();
StringFrame scriptDialogTextFrame = _s45p2.scriptDialogTextFrame;
		return new CScriptDialog(globalScope, scriptDialog, scriptDialogTextFrame);
	}

	@Override
	public CScriptDialogButton createScriptDialogButton(final CScriptDialog scriptDialog, final String text,
			final char hotkey) {
		// TODO use hotkey
		final GlueTextButtonFrame scriptDialogButton = (GlueTextButtonFrame) this.rootFrame
				.createFrame("ScriptDialogButton", scriptDialog.getScriptDialogFrame(), 0, 0);final MeleeUICreateScriptDialogButtonPart2 _s45h = new MeleeUICreateScriptDialogButtonPart2(this, scriptDialogButton, text, scriptDialog);
_s45h.run();
CScriptDialogButton newButton = _s45h.newButton;
		return newButton;
	}

	@Override
	public void destroyDialog(final CScriptDialog dialog) {
		this.rootFrame.remove(dialog.getScriptDialogFrame());
	}

	@Override
	public void clearDialog(final CScriptDialog dialog) {
		destroyDialog(dialog);final MeleeUIClearDialogPart2 _s45h = new MeleeUIClearDialogPart2(this, dialog);
_s45h.run();
StringFrame scriptDialogTextFrame = _s45h.scriptDialogTextFrame;
	}

	@Override
	public void removedUnit(final CUnit whichUnit) {
		 RenderUnit renderUnit = this.war3MapViewer.getRenderPeer(whichUnit);
		if ((this.selectedUnits != null) && this.selectedUnits.contains(renderUnit)) {
			final List<RenderUnit> newSelectedUnits = new ArrayList<>(this.selectedUnits);new MeleeUIRemovedUnitPart1(this, newSelectedUnits, renderUnit).run();
		}
		else if (this.selectedUnit == renderUnit) {
			selectUnit(null);
		}
	}

	@Override
	public void removedItem(final CItem whichItem) {
		// TODO unselect an item if it exists
	}



	@Override
	public void onHide() {
		this.timeIndicator.setVisible(false);new MeleeUIOnHidePart1(this).run();
	}

	@Override
	public void onShow() {
		this.timeIndicator.setVisible(true);new MeleeUIOnShowPart1(this).run();
	}

	@Override
	public void showInterface(boolean show, float fadeDuration) {
		updateInterfaceVisibility(show);
	}

	private void updateInterfaceVisibility(boolean show) {
		this.consoleUI.setVisible(show);new MeleeUIUpdateInterfaceVisibilityPart1(this, show).run();
	}

	@Override
	public void setCinematicScene(int portraitUnitId, CPlayerColor color, String speakerTitle, String text,
			float sceneDuration, float voiceoverDuration) {
		 RenderUnitType unitTypeData = this.war3MapViewer.getUnitTypeData(new War3ID(portraitUnitId));
		if (this.cinematicPanel.isVisible()) {
			this.rootFrame.setText(this.cinematicSpeakerText, speakerTitle);new MeleeUISetCinematicScenePart1(this, unitTypeData, text, voiceoverDuration, sceneDuration, color).run();
		}
		else {
			if (unitTypeData != null) {
				this.portrait.setCinematicTalkingHead(unitTypeData.getPortraitModel(), color.getHandleId(),
						unitTypeData.getRequiredAnimationNames(), sceneDuration, null, voiceoverDuration);
			}
			if (this.subtitleDisplayOverride || true) {
				showGameMessage("|Cffffcc00" + speakerTitle + "|r: " + text, sceneDuration);
			}
		}
	}

	@Override
	public void endCinematicScene() {
		this.portrait.faceLockTime = 0;new MeleeUIEndCinematicScenePart1(this).run();
	}

	@Override
	public void forceCinematicSubtitles(boolean value) {
		this.subtitleDisplayOverride = value;
	}

	@Override
	public void enableUserControl(boolean value) {
		this.userControlEnabled = value;new MeleeUIEnableUserControlPart2(this, value).run();
		if (!value) {
			this.allowDrag = false;new MeleeUIEnableUserControlPart1(this).run();
		}
	}
}
