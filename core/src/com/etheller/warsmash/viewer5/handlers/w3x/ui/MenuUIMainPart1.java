package com.etheller.warsmash.viewer5.handlers.w3x.ui;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog.CScriptDialog;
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

public class MenuUIMainPart1 {
	public Logger LOGGER;
	public final MenuUI outer;
	public MenuUIMainPart1(final MenuUI outer, final Logger LOGGER) {
		this.outer = outer;
		this.LOGGER = LOGGER;

	}

	public void run() {

		this.outer.battleNetConnectInfoText = (StringFrame) this.outer.rootFrame.getFrameByName("ConnectInfoText", 0);
		this.outer.battleNetConnectCancelButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("ConnectButton", 0);
		this.outer.battleNetConnectCancelButton.setOnClick(new MenuUIRunnable11(this.outer));

		// Main Menu interactivity
		this.outer.singlePlayerButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("SinglePlayerButton", 0);
		this.outer.battleNetButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("BattleNetButton", 0);
		this.outer.realmButton = (GlueButtonFrame) this.outer.rootFrame.getFrameByName("RealmButton", 0);
		this.outer.localAreaNetworkButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("LocalAreaNetworkButton", 0);
		this.outer.optionsButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("OptionsButton", 0);
		this.outer.creditsButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("CreditsButton", 0);
		this.outer.exitButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("ExitButton", 0);
		this.outer.editionButton = (GlueButtonFrame) this.outer.rootFrame.getFrameByName("EditionButton", 0);

		if (this.outer.editionButton != null) {
			this.outer.editionButton.setOnClick(new MenuUIAnon905(this.outer));
		}

		this.outer.localAreaNetworkButton.setEnabled(true);
		this.outer.optionsButton.setEnabled(false);
		this.outer.creditsButton.setEnabled(false);

		this.outer.exitButton.setOnClick(new MenuUIRunnable10(this.outer));

		this.outer.singlePlayerButton.setOnClick(new MenuUIRunnable9(this.outer));

		this.outer.battleNetButton.setOnClick(new MenuUIAnon1102(this.outer));
		this.outer.realmButton.setOnClick(new MenuUIRunnable8(this.outer));

		// Create single player
		this.outer.singlePlayerMenu = this.outer.rootFrame.createFrame("SinglePlayerMenu", this.outer.rootFrame, 0, 0);
		this.outer.singlePlayerMenu.setVisible(false);

		this.outer.profilePanel = this.outer.rootFrame.getFrameByName("ProfilePanel", 0);
		this.outer.profilePanel.setVisible(false);

		this.outer.newProfileEditBox = (EditBoxFrame) this.outer.rootFrame.getFrameByName("NewProfileEditBox", 0);
		this.outer.newProfileEditBox.setOnChange(new MenuUIRunnable7(this.outer));
		final StringFrame profileListText = (StringFrame) this.outer.rootFrame.getFrameByName("ProfileListText", 0);
		final SimpleFrame profileListContainer = (SimpleFrame) this.outer.rootFrame.getFrameByName("ProfileListContainer", 0);
		final ListBoxFrame profileListBox = (ListBoxFrame) this.outer.rootFrame.createFrameByType("LISTBOX", "ListBoxWar3",
				profileListContainer, "WITHCHILDREN", 0);
		profileListBox.setSetAllPoints(true);
		profileListBox.setFrameFont(profileListText.getFrameFont());
		for (final PlayerProfile profile : this.outer.profileManager.getProfiles()) {
			profileListBox.addItem(profile.getName(), this.outer.rootFrame, this.outer.uiViewport);
		}
		profileListContainer.add(profileListBox);

		this.outer.addProfileButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("AddProfileButton", 0);
		this.outer.deleteProfileButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("DeleteProfileButton", 0);
		this.outer.selectProfileButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("SelectProfileButton", 0);
		this.outer.selectProfileButton.setEnabled(false);
		this.outer.deleteProfileButton.setEnabled(false);
		this.outer.addProfileButton.setOnClick(new MenuUIRunnable104(this.outer, profileListBox));
		this.outer.deleteProfileButton.setOnClick(new MenuUIRunnable103(this.outer, profileListBox));
		this.outer.selectProfileButton.setOnClick(new MenuUIRunnable102(this.outer, profileListBox));
		profileListBox.setSelectionListener(new MenuUIAnon201(this.outer));

		this.outer.singlePlayerMainPanel = this.outer.rootFrame.getFrameByName("MainPanel", 0);

		// Single Player Interactivity
		this.outer.profileButton = (GlueButtonFrame) this.outer.rootFrame.getFrameByName("ProfileButton", 0);
		this.outer.campaignButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("CampaignButton", 0);
		this.outer.loadSavedButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("LoadSavedButton", 0);
		this.outer.viewReplayButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("ViewReplayButton", 0);
		this.outer.customCampaignButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("CustomCampaignButton", 0);
		this.outer.skirmishButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("SkirmishButton", 0);

		this.outer.singlePlayerCancelButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("CancelButton", 0);

		this.outer.profileNameText = (StringFrame) this.outer.rootFrame.getFrameByName("ProfileNameText", 0);
		this.outer.rootFrame.setText(this.outer.profileNameText, this.outer.profileManager.getCurrentProfile());

		this.outer.setSinglePlayerButtonsEnabled(true);

		this.outer.profileButton.setOnClick(new MenuUIRunnable6(this.outer));

		this.outer.campaignButton.setOnClick(new MenuUIRunnable5(this.outer));

		this.outer.skirmishButton.setOnClick(new MenuUIRunnable4(this.outer));

		this.outer.singlePlayerCancelButton.setOnClick(new MenuUIRunnable3(this.outer));

		// Create skirmish UI
		this.outer.skirmish = this.outer.rootFrame.createFrame("Skirmish", this.outer.rootFrame, 0, 0);
		this.outer.skirmish.setVisible(false);

		this.outer.mapInfoButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("MapInfoButton", 0);
		this.outer.advancedOptionsButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("AdvancedOptionsButton", 0);
		this.outer.mapInfoPanel = this.outer.rootFrame.getFrameByName("MapInfoPanel", 0);
		this.outer.advancedOptionsPanel = this.outer.rootFrame.getFrameByName("AdvancedOptionsPanel", 0);
		final SimpleFrame mapInfoPaneContainer = (SimpleFrame) this.outer.rootFrame.getFrameByName("MapInfoPaneContainer", 0);
		final SimpleFrame advancedOptionsPaneContainer = (SimpleFrame) this.outer.rootFrame
				.getFrameByName("AdvancedOptionsPaneContainer", 0);
		this.outer.skirmishAdvancedOptionsPane = this.outer.rootFrame.createFrame("AdvancedOptionsPane",
				advancedOptionsPaneContainer, 0, 0);
		this.outer.skirmishAdvancedOptionsPane.setSetAllPoints(true);
		advancedOptionsPaneContainer.add(this.outer.skirmishAdvancedOptionsPane);
		this.outer.skirmishMapInfoPane = new MapInfoPane(this.outer.rootFrame, this.outer.uiViewport, mapInfoPaneContainer);

		final SimpleFrame teamSetupContainer = (SimpleFrame) this.outer.rootFrame.getFrameByName("TeamSetupContainer", 0);
		final TeamSetupPane teamSetupPane = new TeamSetupPane(this.outer.rootFrame, this.outer.uiViewport, teamSetupContainer);

		final GlueTextButtonFrame playGameButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("PlayGameButton",
				0);
		final MapListContainer mapListContainer = new MapListContainer(this.outer.rootFrame, this.outer.uiViewport,
				"MapListContainer", this.outer.dataSource, profileListText.getFrameFont());
		mapListContainer.addSelectionListener(new MenuUIAnon701(this.outer, teamSetupPane));
		playGameButton.setOnClick(new MenuUIRunnable101(this.outer, mapListContainer));

		this.outer.skirmishCancelButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("CancelButton", 0);
		this.outer.skirmishCancelButton.setOnClick(new MenuUIRunnable2(this.outer));

		// Create Campaign UI

		this.outer.campaignMenu = this.outer.rootFrame.createFrame("CampaignMenu", this.outer.rootFrame, 0, 0);
		this.outer.campaignMenu.setVisible(false);
		this.outer.campaignFade = (SpriteFrame) this.outer.rootFrame.getFrameByName("SlidingDoors", 0);
		this.outer.campaignFade.setVisible(false);
		this.outer.campaignBackButton = (GlueTextButtonFrame) this.outer.rootFrame.getFrameByName("BackButton", 0);
		this.outer.campaignBackButton.setVisible(false);
		this.outer.missionSelectFrame = this.outer.rootFrame.getFrameByName("MissionSelectFrame", 0);
		this.outer.missionSelectFrame.setVisible(false);
		final StringFrame missionName = (StringFrame) this.outer.rootFrame.getFrameByName("MissionName", 0);
		final StringFrame missionNameHeader = (StringFrame) this.outer.rootFrame.getFrameByName("MissionNameHeader", 0);

		this.outer.campaignSelectFrame = this.outer.rootFrame.getFrameByName("CampaignSelectFrame", 0);
		this.outer.campaignSelectFrame.setVisible(false);

		this.outer.campaignWarcraftIIILogo = (SpriteFrame) this.outer.rootFrame.getFrameByName("WarCraftIIILogo", 0);
		this.outer.rootFrame.setSpriteFrameModel(this.outer.campaignWarcraftIIILogo, this.outer.rootFrame.getSkinField("MainMenuLogo"));
		this.outer.campaignWarcraftIIILogo.setVisible(false);
		this.outer.campaignWarcraftIIILogo
				.addSetPoint(new SetPoint(FramePoint.TOPRIGHT, this.outer.campaignMenu, FramePoint.TOPRIGHT,
						GameUI.convertX(this.outer.uiViewport, -0.13f), GameUI.convertY(this.outer.uiViewport, -0.08f)));
		this.outer.campaignRootMenuUI = new CampaignMenuUI(null, this.outer.campaignMenu, this.outer.rootFrame, this.outer.uiViewport);
		this.outer.campaignRootMenuUI.setVisible(false);
		this.outer.campaignRootMenuUI.addSetPoint(new SetPoint(FramePoint.TOPRIGHT, this.outer.campaignMenu, FramePoint.TOPRIGHT,
				GameUI.convertX(this.outer.uiViewport, -0.0f), GameUI.convertY(this.outer.uiViewport, -0.12f)));
		this.outer.campaignRootMenuUI.setWidth(GameUI.convertX(this.outer.uiViewport, 0.30f));
		this.outer.campaignRootMenuUI.setHeight(GameUI.convertY(this.outer.uiViewport, 0.42f));
		this.outer.rootFrame.add(this.outer.campaignRootMenuUI);

		this.outer.campaignBackButton.setOnClick(new MenuUIRunnable1(this.outer));
		final Element campaignIndex = this.outer.campaignStrings.get("Index");
		if (campaignIndex != null) {
			this.outer.campaignList = campaignIndex.getField("CampaignList").split(",");
			this.outer.campaignDatas = new CampaignMenuData[this.outer.campaignList.length];
			for (int i = 0; i < this.outer.campaignList.length; i++) {
				final String campaign = this.outer.campaignList[i];
				final Element campaignElement = this.outer.campaignStrings.get(campaign);
				if (campaignElement != null) {
					final CampaignMenuData newCampaign = new CampaignMenuData(campaignElement);
					this.outer.campaignDatas[i] = newCampaign;
					if (this.outer.currentCampaign == null) {
						this.outer.currentCampaign = newCampaign;
					}

				}
			}
			for (final CampaignMenuData campaign : this.outer.campaignDatas) {
				if (campaign != null) {
					final CampaignMenuUI missionSelectMenuUI = new CampaignMenuUI(null, this.outer.campaignMenu,
							this.outer.rootFrame, this.outer.uiViewport);
					missionSelectMenuUI.setVisible(false);
					missionSelectMenuUI
							.addSetPoint(new SetPoint(FramePoint.TOPRIGHT, this.outer.campaignMenu, FramePoint.TOPRIGHT,
									GameUI.convertX(this.outer.uiViewport, -0.0f), GameUI.convertY(this.outer.uiViewport, -0.12f)));
					missionSelectMenuUI.setWidth(GameUI.convertX(this.outer.uiViewport, 0.30f));
					missionSelectMenuUI.setHeight(GameUI.convertY(this.outer.uiViewport, 0.42f));
					this.outer.rootFrame.add(missionSelectMenuUI);

					for (final CampaignMission mission : campaign.getMissions()) {
						missionSelectMenuUI.addButton(mission.getHeader(), mission.getMissionName(), new MenuUIAnon903(this.outer, mission));
					}

					this.outer.campaignRootMenuUI.addButton(campaign.getHeader(), campaign.getName(), new MenuUIAnon902(this.outer, campaign, missionName, missionNameHeader, missionSelectMenuUI));
					if (campaign == this.outer.currentCampaign) {
						this.outer.currentMissionSelectMenuUI = missionSelectMenuUI;
					}
				}
			}
		}
		else {
			this.outer.campaignButton.setEnabled(false);
		}

		this.outer.confirmDialog = this.outer.rootFrame.createFrame("DialogWar3", this.outer.rootFrame, 0, 0);
		this.outer.confirmDialog.setVisible(false);

		this.outer.loadingFrame = this.outer.rootFrame.createFrame("Loading", this.outer.rootFrame, 0, 0);
		this.outer.loadingFrame.setVisible(false);
		this.outer.loadingCustomPanel = this.outer.rootFrame.getFrameByName("LoadingCustomPanel", 0);
		this.outer.loadingCustomPanel.setVisible(false);
		this.outer.loadingTitleText = (StringFrame) this.outer.rootFrame.getFrameByName("LoadingTitleText", 0);
		this.outer.loadingSubtitleText = (StringFrame) this.outer.rootFrame.getFrameByName("LoadingSubtitleText", 0);
		this.outer.loadingText = (StringFrame) this.outer.rootFrame.getFrameByName("LoadingText", 0);
		this.outer.loadingBar = (SpriteFrame) this.outer.rootFrame.getFrameByName("LoadingBar", 0);
		this.outer.loadingBackground = (SpriteFrame) this.outer.rootFrame.getFrameByName("LoadingBackground", 0);

		this.outer.loadingMeleePanel = this.outer.rootFrame.getFrameByName("LoadingMeleePanel", 0);
		this.outer.loadingMeleePanel.setVisible(false);

		this.outer.battleNetUI = new BattleNetUI(this.outer.rootFrame, this.outer.uiViewport, this.outer.uiScene, this.outer.dataSource,
				new MenuUIAnon1101(this.outer));

		this.outer.dialog = new DialogWar3(this.outer.rootFrame, this.outer.uiViewport);

		// position all
		this.outer.rootFrame.positionBounds(this.outer.rootFrame, this.outer.uiViewport);

		this.outer.menuState = MenuState.GOING_TO_MAIN_MENU;

		this.outer.loadSounds();

		try {
			final String glueLoopField = this.outer.rootFrame.getSkinField("GlueScreenLoop");
			this.outer.mainMenuGlueScreenLoop = this.outer.uiSounds.getSound(glueLoopField);
		}
		catch (final Exception exc) {
			LOGGER.catching(exc);
			this.outer.mainMenuGlueScreenLoop = new UnitSound(0, 0, 0, 0, 0, 0, false);
		}
		this.outer.glueScreenLoop = this.outer.mainMenuGlueScreenLoop;
		this.outer.glueScreenLoop.play(this.outer.uiScene.audioContext, 0f, 0f, 0f);
	}
}
