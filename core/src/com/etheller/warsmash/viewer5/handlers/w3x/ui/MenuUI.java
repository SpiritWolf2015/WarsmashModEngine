package com.etheller.warsmash.viewer5.handlers.w3x.ui;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.CRC32C;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.IntIntMap;
import com.badlogic.gdx.utils.Timer;
import com.badlogic.gdx.utils.Timer.Task;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.SingleModelScreen;
import com.etheller.warsmash.WarsmashGdxMapScreen;
import com.etheller.warsmash.WarsmashGdxMenuScreen;
import com.etheller.warsmash.WarsmashGdxMultiScreenGame;
import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.networking.GameTurnManager;
import com.etheller.warsmash.networking.WarsmashClient;
import com.etheller.warsmash.networking.WarsmashClientSendingOrderListener;
import com.etheller.warsmash.networking.WarsmashClientWriter;
import com.etheller.warsmash.parsers.fdf.GameSkin;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.datamodel.AnchorDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.parsers.fdf.datamodel.TextJustify;
import com.etheller.warsmash.parsers.fdf.frames.EditBoxFrame;
import com.etheller.warsmash.parsers.fdf.frames.GlueButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.GlueTextButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.ListBoxFrame;
import com.etheller.warsmash.parsers.fdf.frames.ListBoxFrameListBoxSelelectionListener;
import com.etheller.warsmash.parsers.fdf.frames.SetPoint;
import com.etheller.warsmash.parsers.fdf.frames.SimpleFrame;
import com.etheller.warsmash.parsers.fdf.frames.SpriteFrame;
import com.etheller.warsmash.parsers.fdf.frames.StringFrame;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;
import com.etheller.warsmash.parsers.jass.Jass2;
import com.etheller.warsmash.parsers.jass.RootFrameListener;
import com.etheller.warsmash.parsers.w3x.War3Map;
import com.etheller.warsmash.parsers.w3x.objectdata.Warcraft3MapObjectData;
import com.etheller.warsmash.parsers.w3x.w3i.War3MapW3i;
import com.etheller.warsmash.parsers.w3x.w3i.War3MapW3iFlags;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.custom.WTS;
import com.etheller.warsmash.util.DataSourceFileHandle;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.util.WorldEditStrings;
import com.etheller.warsmash.viewer5.FogSettings;
import com.etheller.warsmash.viewer5.Scene;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.PrimaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SequenceUtils;
import com.etheller.warsmash.viewer5.handlers.w3x.UnitSound;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewerMapLoader;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai.AIDifficulty;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.CBasePlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.War3MapConfig;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CMapControl;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerUnitOrderExecutor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerUnitOrderListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerUnitOrderListenerDelaying;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRace;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRaceManagerEntry;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRacePreference;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CPlayerSlotState;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.ClickableFrame;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.FocusableFrame;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog.DialogWar3;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.CurrentNetGameMapLookup;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.CurrentNetGameMapLookupFile;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.CurrentNetGameMapLookupPath;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.MapInfoPane;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.MapListContainer;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.PlayerSlotPaneListener;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.TeamSetupPane;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUI;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIActionListener;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.CampaignMenuData;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.CampaignMenuUI;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.CampaignMission;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.sound.KeyedSounds;

import net.warsmash.map.NetMapDownloader;
import net.warsmash.uberserver.AccountCreationFailureReason;
import net.warsmash.uberserver.ChannelServerMessageType;
import net.warsmash.uberserver.GameCreationFailureReason;
import net.warsmash.uberserver.GamingNetwork;
import net.warsmash.uberserver.GamingNetworkConnection;
import net.warsmash.uberserver.GamingNetworkServerToClientListener;
import net.warsmash.uberserver.HandshakeDeniedReason;
import net.warsmash.uberserver.HostedGameVisibility;
import net.warsmash.uberserver.JoinGameFailureReason;
import net.warsmash.uberserver.LobbyGameSpeed;
import net.warsmash.uberserver.LobbyPlayerType;
import net.warsmash.uberserver.LoginFailureReason;
import net.warsmash.uberserver.ServerErrorMessageType;

public class MenuUI {
	static final Logger LOGGER = LogManager.getLogger(MenuUI.class);

	private static final Vector2 screenCoordsVector = new Vector2();
	private static boolean ENABLE_NOT_YET_IMPLEMENTED_BUTTONS = false;

	final DataSource dataSource;
	final Scene uiScene;
	final Viewport uiViewport;
	private final MdxViewer viewer;
	private final RootFrameListener rootFrameListener;
	private final float widthRatioCorrection;
	private final float heightRatioCorrection;
	GameUI rootFrame;
	 SpriteFrame cursorFrame;

	private ClickableFrame mouseDownUIFrame;
	private ClickableFrame mouseOverUIFrame;
	private FocusableFrame focusUIFrame;

	private UIFrame mainMenuFrame;

	SpriteFrame glueSpriteLayerTopRight;

	SpriteFrame glueSpriteLayerTopLeft;
	SpriteFrame glueSpriteLayerCenter;

	private WorldEditStrings worldEditStrings;

	private DataTable uiSoundsTable;

	 KeyedSounds uiSounds;

	 GlueTextButtonFrame singlePlayerButton;
	 GlueTextButtonFrame battleNetButton;
	 GlueTextButtonFrame localAreaNetworkButton;
	 GlueTextButtonFrame optionsButton;
	 GlueTextButtonFrame creditsButton;
	 GlueButtonFrame realmButton;
	 GlueTextButtonFrame exitButton;

	private final boolean quitting = false;

	MenuState menuState;

	UIFrame singlePlayerMenu;
	 UIFrame singlePlayerMainPanel;

	// single player skirmish menu ("Custom Game")
	UIFrame skirmish;
	 UIFrame mapInfoPanel;
	 UIFrame advancedOptionsPanel;
	 GlueTextButtonFrame mapInfoButton;
	 GlueTextButtonFrame advancedOptionsButton;
	 UIFrame skirmishAdvancedOptionsPane;

	UIFrame profilePanel;
	EditBoxFrame newProfileEditBox;

	 GlueButtonFrame profileButton;
	 GlueTextButtonFrame campaignButton;
	 GlueTextButtonFrame loadSavedButton;
	 GlueTextButtonFrame viewReplayButton;
	 GlueTextButtonFrame customCampaignButton;
	 GlueTextButtonFrame skirmishButton;
	 GlueTextButtonFrame singlePlayerCancelButton;
	 GlueButtonFrame editionButton;

	 GlueTextButtonFrame skirmishCancelButton;

	 final WarsmashGdxMultiScreenGame screenManager;

	 final DataTable warsmashIni;

	 UnitSound glueScreenLoop;

	private SpriteFrame warcraftIIILogo;
	// Campaign
	UIFrame campaignMenu;
	SpriteFrame campaignFade;
	GlueTextButtonFrame campaignBackButton;
	UIFrame missionSelectFrame;
	UIFrame campaignSelectFrame;
	 DataTable campaignStrings;
	SpriteFrame campaignWarcraftIIILogo;
	final SingleModelScreen menuScreen;

	CampaignMenuData currentCampaign;
	 String[] campaignList;
	 CampaignMenuData[] campaignDatas;

	// BattleNet
	BattleNetUI battleNetUI;

	 UnitSound mainMenuGlueScreenLoop;
	GlueTextButtonFrame addProfileButton;
	GlueTextButtonFrame deleteProfileButton;
	GlueTextButtonFrame selectProfileButton;
	final PlayerProfileManager profileManager;
	 StringFrame profileNameText;
	 UIFrame confirmDialog;
	CampaignMenuUI campaignRootMenuUI;
	CampaignMenuUI currentMissionSelectMenuUI;
	 UIFrame loadingFrame;
	 UIFrame loadingCustomPanel;
	 UIFrame loadingMeleePanel;
	 StringFrame loadingTitleText;
	 StringFrame loadingSubtitleText;
	 StringFrame loadingText;
	 SpriteFrame loadingBar;
	BeginGameInformation beginGameInformation;
	 LoadingMap loadingMap;
	 SpriteFrame loadingBackground;
	private boolean unifiedCampaignInfo = false;
	MapInfoPane skirmishMapInfoPane;
	War3MapConfig currentMapConfig;
	private final DataTable musicSLK;
	private Music[] currentMusics;
	private int currentMusicIndex;
	private boolean currentMusicRandomizeIndex;
	final GamingNetworkConnection gamingNetworkConnection;
	UIFrame battleNetConnectDialog;
	StringFrame battleNetConnectInfoText;
	 GlueTextButtonFrame battleNetConnectCancelButton;
	DialogWar3 dialog;
	Task gameListQueryTask;
	private boolean hideUI;
	private final DataTable miscData;
	 FogSettings menuFogSettings;

	public MenuUI(final DataSource dataSource, final Viewport uiViewport, final Scene uiScene, final MdxViewer viewer,
			final WarsmashGdxMultiScreenGame screenManager, final SingleModelScreen menuScreen,
			final DataTable warsmashIni, final RootFrameListener rootFrameListener,
			final GamingNetworkConnection gamingNetworkConnection, final String mapDownloadDir) {
		this.dataSource = dataSource;
		this.uiViewport = uiViewport;
		this.uiScene = uiScene;
		this.viewer = viewer;
		this.screenManager = screenManager;
		this.menuScreen = menuScreen;
		this.warsmashIni = warsmashIni;
		this.rootFrameListener = rootFrameListener;
		this.gamingNetworkConnection = gamingNetworkConnection;

		this.widthRatioCorrection = getMinWorldWidth() / 1600f;
		this.heightRatioCorrection = getMinWorldHeight() / 1200f;

		this.profileManager = PlayerProfileManager.loadFromGdx();

		this.musicSLK = new DataTable(StringBundle.EMPTY);
		final String musicSLKPath = "UI\\SoundInfo\\Music.SLK";
		if (viewer.dataSource.has(musicSLKPath)) {
			try (InputStream miscDataTxtStream = viewer.dataSource.getResourceAsStream(musicSLKPath)) {
				this.musicSLK.readSLK(miscDataTxtStream);
			}
			catch (final IOException e) {
				LOGGER.catching(e);
			}
		}
		this.miscData = new DataTable(this.worldEditStrings);
		try (InputStream miscDataTxtStream = this.dataSource.getResourceAsStream("UI\\MiscData.txt")) {
			this.miscData.readTXT(miscDataTxtStream, true);
		}
		catch (final IOException e) {
			LOGGER.catching(e);
		}
		final Element zFogElement = this.miscData.get("MenuZFog");
		if (zFogElement != null) {
			this.menuFogSettings = FogSettings.parse(zFogElement, WarsmashConstants.GAME_VERSION);
		}

		gamingNetworkConnection.addListener(new MenuUIAnon1103(this, dataSource, gamingNetworkConnection, mapDownloadDir));
	}

	public float getHeightRatioCorrection() {
		return this.heightRatioCorrection;
	}

	/**
	 * Called "main" because this was originally written in JASS so that maps could
	 * override it, and I may convert it back to the JASS at some point.
	 */
	public void main() {
		// =================================
		// Load skins and templates
		// =================================
		this.rootFrame = new GameUI(this.dataSource, GameUI.loadSkin(this.dataSource, WarsmashConstants.GAME_VERSION),
				this.uiViewport, this.uiScene, this.viewer, 0, WTS.DO_NOTHING);

		this.menuScreen.setModel(this.rootFrame.getSkinField("GlueSpriteLayerBackground"), this.menuFogSettings);
		this.rootFrameListener.onCreate(this.rootFrame);
		try {
			this.rootFrame.loadTOCFile("UI\\FrameDef\\FrameDef.toc");
		}
		catch (final IOException exc) {
			throw new IllegalStateException("Unable to load FrameDef.toc", exc);
		}
		try {
			this.rootFrame.loadTOCFile("UI\\FrameDef\\SmashFrameDef.toc");
		}
		catch (final IOException exc) {
			throw new IllegalStateException("Unable to load SmashFrameDef.toc", exc);
		}

		this.campaignStrings = new DataTable(StringBundle.EMPTY);
		final String campaignStringPath = this.rootFrame.trySkinField("CampaignFile");
		if (this.dataSource.has(campaignStringPath)) {
			try (InputStream campaignStringStream = this.dataSource.getResourceAsStream(campaignStringPath)) {
				this.campaignStrings.readTXT(campaignStringStream, true);
			}
			catch (final IOException e) {
				throw new RuntimeException(e);
			}
		}
		else {
			try (InputStream campaignStringStream = this.dataSource
					.getResourceAsStream("UI\\CampaignInfoClassic.txt")) {
				this.campaignStrings.readTXT(campaignStringStream, true);
				this.unifiedCampaignInfo = true;
			}
			catch (final IOException e) {
				throw new RuntimeException(e);
			}
		}

		// Create main menu
		this.mainMenuFrame = this.rootFrame.createFrame("MainMenuFrame", this.rootFrame, 0, 0);

		this.warcraftIIILogo = (SpriteFrame) this.rootFrame.getFrameByName("WarCraftIIILogo", 0);
		this.rootFrame.setSpriteFrameModel(this.warcraftIIILogo, this.rootFrame.getSkinField("MainMenuLogo"));
		this.warcraftIIILogo.addSetPoint(new SetPoint(FramePoint.TOPLEFT, this.mainMenuFrame, FramePoint.TOPLEFT,
				GameUI.convertX(this.uiViewport, 0.13f), GameUI.convertY(this.uiViewport, -0.08f)));
		setMainMenuVisible(false);
		this.rootFrame.getFrameByName("RealmSelect", 0).setVisible(false);

		this.glueSpriteLayerTopRight = (SpriteFrame) this.rootFrame.createFrameByType("SPRITE",
				"SmashGlueSpriteLayerTopRight", this.rootFrame, "", 0);
		this.glueSpriteLayerTopRight.setSetAllPoints(true);
		final String topRightModel = this.rootFrame.getSkinField("GlueSpriteLayerTopRight");
		this.rootFrame.setSpriteFrameModel(this.glueSpriteLayerTopRight, topRightModel);
		this.glueSpriteLayerTopRight.setSequence("MainMenu Birth");

		this.glueSpriteLayerTopLeft = (SpriteFrame) this.rootFrame.createFrameByType("SPRITE",
				"SmashGlueSpriteLayerTopLeft", this.rootFrame, "", 0);
		this.glueSpriteLayerTopLeft.setSetAllPoints(true);
		final String topLeftModel = this.rootFrame.getSkinField("GlueSpriteLayerTopLeft");
		this.rootFrame.setSpriteFrameModel(this.glueSpriteLayerTopLeft, topLeftModel);
		this.glueSpriteLayerTopLeft.setSequence("MainMenu Birth");

		this.glueSpriteLayerCenter = (SpriteFrame) this.rootFrame.createFrameByType("SPRITE",
				"SmashGlueSpriteLayerCenter", this.rootFrame, "", 0);
		this.glueSpriteLayerCenter.setSetAllPoints(true);
		final String centerModel = this.rootFrame.getSkinField("GlueSpriteLayerCenter");
		this.rootFrame.setSpriteFrameModel(this.glueSpriteLayerCenter, centerModel);
		this.glueSpriteLayerCenter.setVisible(false);

		this.cursorFrame = (SpriteFrame) this.rootFrame.createFrameByType("SPRITE", "SmashCursorFrame", this.rootFrame,
				"", 0);
		this.rootFrame.setSpriteFrameModel(this.cursorFrame, this.rootFrame.getSkinField("Cursor"));
		this.cursorFrame.setSequence("Normal");
		this.cursorFrame.setZDepth(1024.0f);
		if (WarsmashConstants.CATCH_CURSOR) {
			Gdx.input.setCursorCatched(true);
		}

		this.battleNetConnectDialog = this.rootFrame.createFrame("BattleNetConnectDialog", this.rootFrame, 0, 0);
		this.battleNetConnectDialog.setVisible(false);
		this.battleNetConnectDialog.addAnchor(new AnchorDefinition(FramePoint.CENTER, 0, 0));new MenuUIMainPart1(this, LOGGER).run();
	}

	public void show() {
		playMusic(this.rootFrame.trySkinField("GlueMusic"), true, 0);
		this.glueScreenLoop.play(this.uiScene.audioContext, 0f, 0f, 0f);
	}

	private void internalStartMap(final String mapFilename, final int localPlayerIndex) {
		this.loadingFrame.setVisible(true);
		this.loadingBar.setVisible(true);
		this.loadingCustomPanel.setVisible(true);
		final DataSource codebase = WarsmashGdxMapScreen.parseDataSources(this.warsmashIni);
		final GameTurnManager turnManager;
		turnManager = GameTurnManager.PAUSED;
		final War3MapViewer viewer = new War3MapViewer(codebase, this.screenManager, this.currentMapConfig,
				turnManager);

		if (WarsmashGdxMapScreen.ENABLE_AUDIO) {
			viewer.worldScene.enableAudio();
			viewer.enableAudio();
		}
		try {
			final War3Map map = War3MapViewer.beginLoadingMap(codebase, mapFilename);
			final War3MapW3i mapInfo = map.readMapInformation();
			final DataTable worldEditData = viewer.loadWorldEditData(map);
			final WTS wts = viewer.preloadWTS(map);

			final int campaignBackground = mapInfo.getCampaignBackground();
			int animationSequenceIndex;
			final String campaignScreenModel;
			if (campaignBackground == -1) {
				animationSequenceIndex = 0;
				String skinKey = "Default";
				for (int j = 0; j < WarsmashConstants.RACE_MANAGER.getEntryCount(); j++) {
					final CRaceManagerEntry entry = WarsmashConstants.RACE_MANAGER.get(j);
					final CRacePreference racePreference = WarsmashConstants.RACE_MANAGER
							.getRacePreferenceById(entry.getRacePrefId());
					if (this.currentMapConfig.getPlayer(localPlayerIndex).isRacePrefSet(racePreference)) {
						skinKey = entry.getKey();
						break;
					}
				}
				// NOTE: this is a heavy reload to get the user skin, because MeleeUI loads it
				// again so much later in the map load pipeline. It's probably possible to
				// optimize that, so that the stuff we load here is passed downstream to MeleeUI
				// and only loaded once.
				final GameSkin userSkin = GameUI.loadSkin(map, skinKey);
				campaignScreenModel = userSkin.getSkin().getField("LoadingMeleeBackground");
			}
			else {
				final Element loadingScreens = worldEditData.get("LoadingScreens");
				final String key = String.format("%2s", Integer.toString(campaignBackground)).replace(' ', '0');
				animationSequenceIndex = loadingScreens.getFieldValue(key, 2);
				campaignScreenModel = loadingScreens.getField(key, 3);
			}

			this.menuScreen.setModel(null, null);
			this.rootFrame.setSpriteFrameModel(this.loadingBackground, campaignScreenModel);
			this.loadingBackground.setSequence(animationSequenceIndex);
			this.rootFrame.setSpriteFrameModel(this.loadingBar, this.rootFrame.getSkinField("LoadingProgressBar"));
			this.loadingBar.setSequence(0);
			this.loadingBar.setFrameByRatio(0.0f);
			this.loadingBar.setZDepth(0.25f);
			this.rootFrame.setText(this.loadingTitleText, getStringWithWTS(wts, mapInfo.getLoadingScreenTitle()));
			this.rootFrame.setText(this.loadingSubtitleText, getStringWithWTS(wts, mapInfo.getLoadingScreenSubtitle()));
			this.loadingText.setJustifyV(TextJustify.TOP);
			this.rootFrame.setText(this.loadingText, getStringWithWTS(wts, mapInfo.getLoadingScreenText()));
			this.loadingMap = new LoadingMap(viewer, map, mapInfo);

		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}
	}

	private static String getStringWithWTS(final WTS wts, String string) {
		if (string.startsWith("TRIGSTR_")) {
			string = wts.get(Integer.parseInt(string.substring(8)));
		}
		return string;
	}

	public void startMap(final String mapFilename) {
		this.mainMenuFrame.setVisible(false);

		try {
			loadAndCacheMapConfigs(mapFilename);
		}
		catch (final IOException e) {
			LOGGER.catching(e);
		}

		MenuUI.this.campaignMenu.setVisible(false);
		MenuUI.this.campaignBackButton.setVisible(false);
		MenuUI.this.missionSelectFrame.setVisible(false);
		MenuUI.this.campaignSelectFrame.setVisible(false);
		MenuUI.this.campaignWarcraftIIILogo.setVisible(false);
		MenuUI.this.campaignRootMenuUI.setVisible(false);
		if (this.currentMissionSelectMenuUI != null) {
			MenuUI.this.currentMissionSelectMenuUI.setVisible(false);
		}
		MenuUI.this.skirmish.setVisible(false);
		MenuUI.this.glueSpriteLayerTopLeft.setSequence("Death");
		MenuUI.this.glueSpriteLayerTopRight.setSequence("Death");
		MenuUI.this.beginGameInformation = new BeginGameInformation();
		MenuUI.this.beginGameInformation.gameMapLookup = new CurrentNetGameMapLookupPath(mapFilename);
		int localPlayerIndex = -1;
		for (int i = 0; i < WarsmashConstants.MAX_PLAYERS; i++) {
			final CBasePlayer player = this.currentMapConfig.getPlayer(i);
			if (player.getController() == CMapControl.USER) {
				player.setSlotState(CPlayerSlotState.PLAYING);
//					player.setName(MenuUI.this.profileManager.getCurrentProfile());
//					break;
				if (localPlayerIndex == -1) {
					localPlayerIndex = i;
				}
			}
		}
		MenuUI.this.beginGameInformation.localPlayerIndex = localPlayerIndex;
//		this.beginGameInformation.loadingStarted = true;
		MenuUI.this.menuState = MenuState.GOING_TO_MAP;
	}

	void loadAndCacheMapConfigs(final String mapFilename) throws IOException {
		final War3Map map = War3MapViewer.beginLoadingMap(MenuUI.this.dataSource, mapFilename);
		final War3MapW3i mapInfo = map.readMapInformation();
		final WTS wtsFile = Warcraft3MapObjectData.loadWTS(map);
		MenuUI.this.rootFrame.setMapStrings(wtsFile);
		final War3MapConfig war3MapConfig = new War3MapConfig(WarsmashConstants.MAX_PLAYERS);
		for (int i = 0; (i < WarsmashConstants.MAX_PLAYERS) && (i < mapInfo.getPlayers().size()); i++) {
			final CBasePlayer player = war3MapConfig.getPlayer(i);
			player.setName(MenuUI.this.rootFrame.getTrigStr(mapInfo.getPlayers().get(i).getName()));
		}
		Jass2.loadConfig(map, MenuUI.this.uiViewport, MenuUI.this.uiScene, MenuUI.this.rootFrame, war3MapConfig,
				WarsmashConstants.JASS_FILE_LIST).config();
		MenuUI.this.currentMapConfig = war3MapConfig;
	}

	void setCurrentProfile(final String selectedProfileName) {
		this.profileManager.setCurrentProfile(selectedProfileName);
		this.rootFrame.setText(MenuUI.this.profileNameText, selectedProfileName);
	}

	protected void setSinglePlayerButtonsEnabled(final boolean b) {
		this.profileButton.setEnabled(b);
		this.campaignButton.setEnabled(b);
		this.loadSavedButton.setEnabled(b && ENABLE_NOT_YET_IMPLEMENTED_BUTTONS);
		this.viewReplayButton.setEnabled(b && ENABLE_NOT_YET_IMPLEMENTED_BUTTONS);
		if (this.customCampaignButton != null) {
			this.customCampaignButton.setEnabled(b && ENABLE_NOT_YET_IMPLEMENTED_BUTTONS);
		}
		this.skirmishButton.setEnabled(b);
		this.singlePlayerCancelButton.setEnabled(b);
	}

	void setMainMenuButtonsEnabled(final boolean b) {
		this.singlePlayerButton.setEnabled(b);
		this.battleNetButton.setEnabled(b);
		this.realmButton.setEnabled(b);
		this.localAreaNetworkButton.setEnabled(b && ENABLE_NOT_YET_IMPLEMENTED_BUTTONS);
		this.optionsButton.setEnabled(b && ENABLE_NOT_YET_IMPLEMENTED_BUTTONS);
		this.creditsButton.setEnabled(b && ENABLE_NOT_YET_IMPLEMENTED_BUTTONS);
		this.exitButton.setEnabled(b);
		if (this.editionButton != null) {
			this.editionButton.setEnabled(b);
		}
	}

	void setMainMenuVisible(final boolean visible) {
		this.mainMenuFrame.setVisible(visible);
		this.warcraftIIILogo.setVisible(visible);
	}

	public void resize() {
		this.rootFrame.positionBounds(this.rootFrame, this.uiViewport);
	}

	public void render(final SpriteBatch batch, final GlyphLayout glyphLayout) {
		if (!this.hideUI) {
			final BitmapFont font = this.rootFrame.getFont();
			final BitmapFont font20 = this.rootFrame.getFont20();
			font.setColor(Color.YELLOW);
			if (WarsmashConstants.SHOW_FPS) {
				final String fpsString = "FPS: " + Gdx.graphics.getFramesPerSecond();
				glyphLayout.setText(font, fpsString);
				font.draw(batch, fpsString, (getMinWorldWidth() - glyphLayout.width) / 2,
						1100 * this.heightRatioCorrection);
			}
			this.rootFrame.render(batch, font20, glyphLayout);
		}
	}

	private float getMinWorldWidth() {
		if (this.uiViewport instanceof ExtendViewport) {
			return ((ExtendViewport) this.uiViewport).getMinWorldWidth();
		}
		return this.uiViewport.getWorldWidth();
	}

	private float getMinWorldHeight() {
		if (this.uiViewport instanceof ExtendViewport) {
			return ((ExtendViewport) this.uiViewport).getMinWorldHeight();
		}
		return this.uiViewport.getWorldHeight();
	}

	public void update(final float deltaTime) {
		if ((this.beginGameInformation != null) && (this.menuState != MenuState.GOING_TO_MAP)) {
			this.campaignFade.setVisible(false);
			if (!this.beginGameInformation.loadingStarted) {
				if (this.beginGameInformation.gameMapLookup instanceof CurrentNetGameMapLookupFile) {
					internalStartMap(((CurrentNetGameMapLookupFile) this.beginGameInformation.gameMapLookup).getFile()
							.getAbsolutePath(), this.beginGameInformation.localPlayerIndex);
				}
				else if (this.beginGameInformation.gameMapLookup instanceof CurrentNetGameMapLookupPath) {
					internalStartMap(((CurrentNetGameMapLookupPath) this.beginGameInformation.gameMapLookup).getPath(),
							this.beginGameInformation.localPlayerIndex);
				}
				else {
					throw new RuntimeException("Begin game information failed");
				}
				this.beginGameInformation.loadingStarted = true;
				return;
			}
			else {
				if (this.loadingMap != null) {
					final int localPlayerIndex = this.beginGameInformation.localPlayerIndex;
					try {
						if (this.loadingMap.activeMapLoader != null) {
							if (this.loadingMap.activeMapLoader.process()) {
								CPlayerUnitOrderListener uiOrderListener;final MenuUIUpdatePart15 _s45h = new MenuUIUpdatePart15(this, LOGGER);
_s45h.run();
WarsmashClient warsmashClient = _s45h.warsmashClient;
								if (warsmashClient != null) {
									warsmashClient.startThread();
								}
							}
							else {
								this.loadingBar.setFrameByRatio(this.loadingMap.activeMapLoader.getCompletionRatio());
							}
						}
						else {
							this.loadingMap.activeMapLoader = this.loadingMap.viewer
									.createMapLoader(this.loadingMap.map, this.loadingMap.mapInfo, localPlayerIndex);
						}
					}
					catch (final IOException e) {
						throw new RuntimeException(e);
					}
					return;
				}
			}
		}
		if (this.currentMusics != null) {
			if ((this.currentMusics[this.currentMusicIndex] != null)
					&& !this.currentMusics[this.currentMusicIndex].isPlaying()) {
				if (this.currentMusicRandomizeIndex) {
					this.currentMusicIndex = (int) (Math.random() * this.currentMusics.length);
				}
				else {
					this.currentMusicIndex = (this.currentMusicIndex + 1) % this.currentMusics.length;
				}
				this.currentMusics[this.currentMusicIndex].play();
			}
		}
		if ((this.focusUIFrame != null) && !this.focusUIFrame.isVisibleOnScreen()) {
			setFocusFrame(getNextFocusFrame());
		}

		final int baseMouseX = Gdx.input.getX();new MenuUIUpdatePart2(this, baseMouseX, screenCoordsVector).run();

		if (this.glueSpriteLayerTopRight.isSequenceEnded() && this.glueSpriteLayerTopLeft.isSequenceEnded()
				&& (!this.campaignFade.isVisible() || this.campaignFade.isSequenceEnded())
				&& (!this.battleNetUI.getDoors().isVisible() || this.battleNetUI.getDoors().isSequenceEnded())) {
						{
				final Object _sw121 = this.menuState;
				final boolean _swMatched121 = ((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MAP"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN_PART2"))) || ((((Enum<?>) _sw121).name().equals("CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MISSION_SELECT"))) || ((((Enum<?>) _sw121).name().equals("MISSION_SELECT"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_PROFILE"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER_PROFILE"))) || ((((Enum<?>) _sw121).name().equals("QUITTING"))) || ((((Enum<?>) _sw121).name().equals("RESTARTING")));final MenuUIUpdatePart21 _s45e = new MenuUIUpdatePart21(this, _sw121, _swMatched121);
_s45e.run();


			}
		}

	}

	private FocusableFrame getNextFocusFrame() {
		return this.rootFrame.getNextFocusFrame();
	}

	public boolean touchDown(final int screenX, final int screenY, final float worldScreenY, final int button) {
		screenCoordsVector.set(screenX, screenY);
		this.uiViewport.unproject(screenCoordsVector);
		final UIFrame clickedUIFrame = this.rootFrame.touchDown(screenCoordsVector.x, screenCoordsVector.y, button);
		if (clickedUIFrame != null) {
			if (clickedUIFrame instanceof ClickableFrame) {
				this.mouseDownUIFrame = (ClickableFrame) clickedUIFrame;
				this.mouseDownUIFrame.mouseDown(this.rootFrame, this.uiViewport);
			}
			if (clickedUIFrame instanceof FocusableFrame) {
				final FocusableFrame clickedFocusableFrame = (FocusableFrame) clickedUIFrame;
				if (clickedFocusableFrame.isFocusable()) {
					setFocusFrame(clickedFocusableFrame);
				}
			}
		}
		return false;
	}

	 void setFocusFrame(final FocusableFrame clickedFocusableFrame) {
		if (this.focusUIFrame != null) {
			this.focusUIFrame.onFocusLost();
		}
		this.focusUIFrame = clickedFocusableFrame;
		if (this.focusUIFrame != null) {
			this.focusUIFrame.onFocusGained();
		}
	}

	public boolean touchUp(final int screenX, final int screenY, final float worldScreenY, final int button) {
		screenCoordsVector.set(screenX, screenY);
		this.uiViewport.unproject(screenCoordsVector);
		final UIFrame clickedUIFrame = this.rootFrame.touchUp(screenCoordsVector.x, screenCoordsVector.y, button);
		if (this.mouseDownUIFrame != null) {
			if (clickedUIFrame == this.mouseDownUIFrame) {
				this.mouseDownUIFrame.onClick(button);
				final String soundKey = this.mouseDownUIFrame.getSoundKey();
				if (soundKey != null) {
					this.uiSounds.getSound(soundKey).play(this.uiScene.audioContext, 0, 0, 0);
				}
			}
			this.mouseDownUIFrame.mouseUp(this.rootFrame, this.uiViewport);
		}
		this.mouseDownUIFrame = null;
		return false;
	}

	public boolean touchDragged(final int screenX, final int screenY, final float worldScreenY, final int pointer) {
		screenCoordsVector.set(screenX, screenY);
		this.uiViewport.unproject(screenCoordsVector);
		if (this.mouseDownUIFrame != null) {
			this.mouseDownUIFrame.mouseDragged(this.rootFrame, this.uiViewport, screenCoordsVector.x,
					screenCoordsVector.y);
		}
		return false;
	}

	public boolean mouseMoved(final int screenX, final int screenY, final float worldScreenY) {
		screenCoordsVector.set(screenX, screenY);
		this.uiViewport.unproject(screenCoordsVector);
		final UIFrame mousedUIFrame = this.rootFrame.getFrameChildUnderMouse(screenCoordsVector.x,
				screenCoordsVector.y);
		if (mousedUIFrame != this.mouseOverUIFrame) {
			if (this.mouseOverUIFrame != null) {
				this.mouseOverUIFrame.mouseExit(this.rootFrame, this.uiViewport);
			}
			if (mousedUIFrame instanceof ClickableFrame) {
				this.mouseOverUIFrame = (ClickableFrame) mousedUIFrame;
				this.mouseOverUIFrame.mouseEnter(this.rootFrame, this.uiViewport);
			}
			else {
				this.mouseOverUIFrame = null;
			}
		}
		return false;
	}

	 void loadSounds() {
		this.worldEditStrings = new WorldEditStrings(this.dataSource);
		this.uiSoundsTable = new DataTable(this.worldEditStrings);
		try {
			try (InputStream miscDataTxtStream = this.dataSource.getResourceAsStream("UI\\SoundInfo\\UISounds.slk")) {
				this.uiSoundsTable.readSLK(miscDataTxtStream);
			}
			try (InputStream miscDataTxtStream = this.dataSource
					.getResourceAsStream("UI\\SoundInfo\\AmbienceSounds.slk")) {
				this.uiSoundsTable.readSLK(miscDataTxtStream);
			}
		}
		catch (final IOException e) {
			LOGGER.catching(e);
		}
		this.uiSounds = new KeyedSounds(this.uiSoundsTable, this.dataSource);
	}

	public KeyedSounds getUiSounds() {
		return this.uiSounds;
	}





	public void hide() {
		this.glueScreenLoop.stop();
		stopMusic();
	}

	public void dispose() {
		if (this.rootFrame != null) {
			this.rootFrame.dispose();
		}
	}

	public boolean keyDown(final int keycode) {
		if (this.focusUIFrame != null) {
			this.focusUIFrame.keyDown(keycode);
		}
		return false;
	}

	public boolean keyUp(final int keycode) {
		if (keycode == Input.Keys.TAB) {
			// accessibility tab focus ui
			final List<FocusableFrame> focusableFrames = this.rootFrame.getFocusableFrames();
			final int indexOf = focusableFrames.indexOf(this.focusUIFrame) + 1;
			for (int i = indexOf; i < focusableFrames.size(); i++) {
				final FocusableFrame focusableFrame = focusableFrames.get(i);
				if (focusableFrame.isVisibleOnScreen() && focusableFrame.isFocusable()) {
					setFocusFrame(focusableFrame);
					break;
				}
			}
		}
		else {
			if (this.focusUIFrame != null) {
				this.focusUIFrame.keyUp(keycode);
			}
		}
		return false;
	}

	public boolean keyTyped(final char character) {
		if (this.focusUIFrame != null) {
			this.focusUIFrame.keyTyped(character);
		}
		if ((character == 'z') && Gdx.input.isKeyPressed(Input.Keys.ALT_LEFT)) {
			this.hideUI = !this.hideUI;
			this.uiScene.show = !this.uiScene.show;
		}
		return false;
	}

	public void onReturnFromGame() {
//		MenuUI.this.campaignMenu.setVisible(true);
//		MenuUI.this.campaignBackButton.setVisible(true);
//		MenuUI.this.missionSelectFrame.setVisible(true);
//		MenuUI.this.campaignSelectFrame.setVisible(false);
//		MenuUI.this.campaignWarcraftIIILogo.setVisible(true);
//		MenuUI.this.campaignRootMenuUI.setVisible(false);
//		MenuUI.this.currentMissionSelectMenuUI.setVisible(true);
				{
			final Object _sw119 = this.menuState;
				if ((((Enum<?>) _sw119).name().equals("CAMPAIGN")) || (((Enum<?>) _sw119).name().equals("MISSION_SELECT"))) {

								final String currentCampaignBackgroundModel = getCurrentBackgroundModel();
								final String currentCampaignAmbientSound = this.rootFrame
										.trySkinField(this.currentCampaign.getAmbientSound());
								this.menuScreen.setModel(currentCampaignBackgroundModel, this.currentCampaign.getBackgroundFogSettings());
								this.glueScreenLoop.stop();
								this.glueScreenLoop = this.uiSounds.getSound(currentCampaignAmbientSound);
								this.glueScreenLoop.play(this.uiScene.audioContext, 0f, 0f, 0f);
								final DataTable skinData = this.rootFrame.getSkinData();
								final String cursorSkin = getRaceNameByCursorID(this.currentCampaign.getCursor());
								this.rootFrame.setSpriteFrameModel(this.cursorFrame, skinData.get(cursorSkin).getField("Cursor"));


				}
				else if ((((Enum<?>) _sw119).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY"))) {
					 {
								this.menuScreen.setModel(this.rootFrame.getSkinField("GlueSpriteLayerBackground"), this.menuFogSettings);
								MenuUI.this.menuScreen.alternateModelToBattlenet();
								this.rootFrame.setSpriteFrameModel(this.cursorFrame, this.rootFrame.getSkinField("Cursor"));
								requestEnterDefaultChat();

							}

				}
				else if ((((Enum<?>) _sw119).name().equals("GOING_TO_MAIN_MENU")) || (((Enum<?>) _sw119).name().equals("MAIN_MENU"))) {

								this.glueScreenLoop.stop();
								this.glueScreenLoop = this.mainMenuGlueScreenLoop;
								this.glueScreenLoop.play(this.uiScene.audioContext, 0f, 0f, 0f);
								this.menuScreen.setModel(this.rootFrame.getSkinField("GlueSpriteLayerBackground"), this.menuFogSettings);
								this.rootFrame.setSpriteFrameModel(this.cursorFrame, this.rootFrame.getSkinField("Cursor"));


				}
				else {

								this.glueScreenLoop.stop();
								this.glueScreenLoop = this.mainMenuGlueScreenLoop;
								this.glueScreenLoop.play(this.uiScene.audioContext, 0f, 0f, 0f);
								this.menuScreen.setModel(this.rootFrame.getSkinField("GlueSpriteLayerBackground"), this.menuFogSettings);
								this.rootFrame.setSpriteFrameModel(this.cursorFrame, this.rootFrame.getSkinField("Cursor"));


				}
		}
//		MenuUI.this.campaignFade.setSequence("Death");
//		this.campaignFade.setVisible(true);
//		this.menuState = MenuState.MISSION_SELECT;
	}

	 String getRaceNameByCursorID(final int cursorId) {
		final CRaceManagerEntry raceEntry = WarsmashConstants.RACE_MANAGER.get(getRaceByCursorID(cursorId));
		return raceEntry.getKey();
	}

	private CRace getRaceByCursorID(final int cursorId) {
		final int raceId = cursorId + 1;
		final CRace race = WarsmashConstants.RACE_MANAGER.getRace(raceId);
		if (race == null) {
			return WarsmashConstants.RACE_MANAGER.getRace(1); // when in doubt, default to human
		}
		return race;
	}

	 String getCurrentBackgroundModel() {
		final String background = this.currentCampaign.getBackground();
		final String versionedBackground = background;
		if (this.rootFrame.hasSkinField(versionedBackground)) {
			return this.rootFrame.getSkinField(versionedBackground);
		}
		return this.rootFrame.getSkinField(background);
	}



	private void stopMusic() {
		if (this.currentMusics != null) {
			for (final Music music : this.currentMusics) {
				if (music != null) {
					music.stop();
				}
			}
			this.currentMusics = null;
		}
	}

	public Music playMusic(final String musicField, final boolean random, int index) {
		if (WarsmashConstants.ENABLE_MUSIC) {
			stopMusic();

			final String[] semicolonMusics = musicField.split(";");
			final List<String> musicPaths = new ArrayList<>();
			for (String musicPath : semicolonMusics) {
				// dumb support for comma as well as semicolon, I wonder if we can
				// clean this up, simplify?
				if (this.musicSLK.get(musicPath) != null) {
					musicPath = this.musicSLK.get(musicPath).getField("FileNames");
				}
				final String[] moreSplitMusics = musicPath.split(",");
				for (final String finalSplitPath : moreSplitMusics) {
					musicPaths.add(finalSplitPath);
				}
			}
			final String[] musics = musicPaths.toArray(new String[musicPaths.size()]);

			this.currentMusics = new Music[musics.length];
			int validMusicCount = 0;
			for (int i = 0; i < musics.length; i++) {
				if (this.viewer.dataSource.has(musics[i])) {
					final Music newMusic = Gdx.audio
							.newMusic(new DataSourceFileHandle(this.viewer.dataSource, musics[i]));
					newMusic.setVolume(1.0f);
					this.currentMusics[i] = newMusic;
					validMusicCount++;
				}
			}
			if (this.currentMusics.length != validMusicCount) {
				final Music[] fixedList = new Music[validMusicCount];
				int fixedListIndex = 0;
				for (int i = 0; i < this.currentMusics.length; i++) {
					if (this.currentMusics[i] != null) {
						fixedList[fixedListIndex++] = this.currentMusics[i];
					}
				}
				this.currentMusics = fixedList;
			}
			if (random) {
				index = (int) (Math.random() * this.currentMusics.length);
			}
			this.currentMusicIndex = index;
			this.currentMusicRandomizeIndex = random;
			if (this.currentMusics[index] != null) {
				this.currentMusics[index].play();
			}
		}
		return null;
	}

	public void playCurrentBattleNetGlueSpriteDeath() {
				{
			final Object _sw118 = MenuUI.this.menuState;
				if ((((Enum<?>) _sw118).name().equals("BATTLE_NET_LOGIN")) || (((Enum<?>) _sw118).name().equals("GOING_TO_BATTLE_NET_LOGIN")) || (((Enum<?>) _sw118).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) {

								this.battleNetUI.getDoors().setSequence(PrimaryTag.DEATH);


				}
				else if ((((Enum<?>) _sw118).name().equals("BATTLE_NET_CHAT_CHANNEL")) || (((Enum<?>) _sw118).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) {

								MenuUI.this.glueSpriteLayerTopLeft.setSequence("BattleNetChatRoom Death");
								MenuUI.this.glueSpriteLayerTopRight.setSequence("BattleNetChatRoom Death");


				}
				else if ((((Enum<?>) _sw118).name().equals("BATTLE_NET_CUSTOM_GAME_MENU")) || (((Enum<?>) _sw118).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) {

								MenuUI.this.glueSpriteLayerTopLeft.setSequence("BattleNetCustom Death");
								MenuUI.this.glueSpriteLayerTopRight.setSequence("BattleNetCustom Death");


				}
				else if ((((Enum<?>) _sw118).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU")) || (((Enum<?>) _sw118).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) {

								MenuUI.this.glueSpriteLayerTopLeft.setSequence("BattleNetCustomCreate Death");
								MenuUI.this.glueSpriteLayerTopRight.setSequence("BattleNetCustomCreate Death");


				}
				else if ((((Enum<?>) _sw118).name().equals("BATTLE_NET_CHANNEL_MENU")) || (((Enum<?>) _sw118).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) {

								MenuUI.this.glueSpriteLayerTopLeft.setSequence("BattleNetChannel Death");
								MenuUI.this.glueSpriteLayerTopRight.setSequence("BattleNetChannel Death");


				}
				else if ((((Enum<?>) _sw118).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY")) || (((Enum<?>) _sw118).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) {

								MenuUI.this.glueSpriteLayerTopLeft.setSequence("MultiplayerPreGameChat Death");
								MenuUI.this.glueSpriteLayerTopRight.setSequence("MultiplayerPreGameChat Death");


				}
				else if ((((Enum<?>) _sw118).name().equals("BATTLE_NET_WELCOME")) || (((Enum<?>) _sw118).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) {

								MenuUI.this.glueSpriteLayerTopLeft.setSequence("BattleNetWelcome Death");
								MenuUI.this.glueSpriteLayerTopRight.setSequence("BattleNetWelcome Death");


				}
				else {

								MenuUI.this.glueSpriteLayerTopLeft.setSequence("BattleNetWelcome Death");
								MenuUI.this.glueSpriteLayerTopRight.setSequence("BattleNetWelcome Death");


				}
		}
		if (this.gameListQueryTask != null) {
			this.gameListQueryTask.cancel();
			this.gameListQueryTask = null;
		}
	}

	boolean isInsideTopBarMode() {
		boolean insideTopBarMode = false;
				{
			final Object _sw117 = MenuUI.this.menuState;
				if ((((Enum<?>) _sw117).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU")) || (((Enum<?>) _sw117).name().equals("BATTLE_NET_CHANNEL_MENU")) || (((Enum<?>) _sw117).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL")) || (((Enum<?>) _sw117).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE")) || (((Enum<?>) _sw117).name().equals("BATTLE_NET_CHAT_CHANNEL")) || (((Enum<?>) _sw117).name().equals("GOING_TO_BATTLE_NET_WELCOME")) || (((Enum<?>) _sw117).name().equals("BATTLE_NET_WELCOME"))) {

								insideTopBarMode = true;


				}
		}
		return insideTopBarMode;
	}

	void requestEnterDefaultChat() {
		MenuUI.this.gamingNetworkConnection.joinChannel(MenuUI.this.battleNetUI.getGamingNetworkSessionToken(),
				"Frozen Throne USA-1"); // TODO
										// maybe
										// not
										// hardcode
										// this
	}
}
