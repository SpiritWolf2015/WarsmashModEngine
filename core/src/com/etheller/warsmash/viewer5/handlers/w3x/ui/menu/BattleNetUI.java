package com.etheller.warsmash.viewer5.handlers.w3x.ui.menu;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.utils.IntIntMap;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.frames.BackdropFrame;
import com.etheller.warsmash.parsers.fdf.frames.CheckBoxFrame;
import com.etheller.warsmash.parsers.fdf.frames.EditBoxFrame;
import com.etheller.warsmash.parsers.fdf.frames.GlueButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.GlueTextButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.ListBoxFrame;
import com.etheller.warsmash.parsers.fdf.frames.ScrollBarFrame;
import com.etheller.warsmash.parsers.fdf.frames.SimpleFrame;
import com.etheller.warsmash.parsers.fdf.frames.SpriteFrame;
import com.etheller.warsmash.parsers.fdf.frames.StringFrame;
import com.etheller.warsmash.parsers.fdf.frames.TextAreaFrame;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;
import com.etheller.warsmash.parsers.jass.Jass2;
import com.etheller.warsmash.parsers.w3x.War3Map;
import com.etheller.warsmash.parsers.w3x.objectdata.Warcraft3MapObjectData;
import com.etheller.warsmash.parsers.w3x.w3i.War3MapW3i;
import com.etheller.warsmash.parsers.w3x.w3i.War3MapW3iFlags;
import com.etheller.warsmash.units.custom.WTS;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.Scene;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai.AIDifficulty;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.CBasePlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.War3MapConfig;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CMapControl;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRace;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRacePreference;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CPlayerSlotState;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.MapInfoPane;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.MapListContainer;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.TeamSetupPane;
import net.warsmash.uberserver.ChannelServerMessageType;
import net.warsmash.uberserver.LobbyGameSpeed;
import net.warsmash.uberserver.LobbyPlayerType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BattleNetUI {
	static final Logger LOGGER = LogManager.getLogger(BattleNetUI.class);

	private final GameUI rootFrame;
	private final Viewport uiViewport;
	private final Scene uiScene;
	private final DataSource dataSource;

	private final UIFrame battleNetMainFrame;
	private final UIFrame battleNetChangePasswordPanel;
	private final UIFrame battleNetChangeEmailPanel;
	private final UIFrame battleNetPasswordRecoveryPanel;
	private final UIFrame battleNetEmailBindPanel;
	final UIFrame battleNetTOSPanel;
	final UIFrame battleNetNewAccountPanel;
	final UIFrame battleNetCancelBackdrop;
	final GlueButtonFrame cancelButton;
	final UIFrame battleNetOKBackdrop;
	final UIFrame battleNetLoginPanel;
	private final SpriteFrame battleNetDoors;

	final EditBoxFrame accountNameEditBox;
	final EditBoxFrame passwordEditBox;
	private final GlueButtonFrame passwordRecoveryButton;

	final BattleNetUIActionListener actionListener;
	private final StringFrame selectedRealmValue;
	private final GlueButtonFrame changeEmailButton;
	private final GlueButtonFrame changePasswordButton;
	private final GlueButtonFrame newAccountButton;
	private final GlueButtonFrame tosButton;
	private final Runnable exitLoginRunnable;
	private final GlueButtonFrame logonButton;
	private final UIFrame battleNetChatPanel;
	private final UIFrame chatPanel;
	private final UIFrame channelPanel;
	private final GlueButtonFrame quitBattleNetButton;
	private final BackdropFrame adFrame;
	private final BackdropFrame logoFrame;
	private final List<GlueButtonFrame> battleNetChatTopButtons = new ArrayList<>();
	private final GlueButtonFrame standardGameButton;
	private final GlueButtonFrame quickStandardGameButton;
	private final GlueButtonFrame standardTeamGameButton;
	private final GlueButtonFrame customGameButton;
	private final GlueButtonFrame tournamentButton;
	private final GlueButtonFrame ladderButton;
	private final GlueButtonFrame profileButton;
	// 欢迎面板：
	private final UIFrame welcomePanel;
	private final StringFrame welcomeNewItemCount;
	private final SimpleFrame welcomeNewsBoxContainer;
	private final StringFrame welcomeMOTDText;
	private final UIFrame welcomeUpcomingTournamentPanel;
	private final GlueButtonFrame welcomeEnterChatButton;
	private final SimpleFrame welcomeQuitBattleNetButtonContainer;
	private final SimpleFrame chatQuitBattleNetButtonContainer;
	private long gamingNetworkSessionToken;
	private String gamingNetworkMessageOfTheDay;
	final EditBoxFrame naAccountName;
	final EditBoxFrame naPassword;
	final EditBoxFrame naRepeatPassword;
	final GlueButtonFrame okButton;
	private final StringFrame chatChannelNameLabel;
	private final TextAreaFrame chatTextArea;
	private final GlueTextButtonFrame chatChannelButton;
	private final GlueButtonFrame channelPanelBackButton;
	final EditBoxFrame channelNameField;
	private final GlueButtonFrame channelPanelJoinChannelButton;
	private final UIFrame battleNetCustomJoinPanel;
	private final GlueButtonFrame customJoinPanelBackButton;
	private String currentChannel;
	final EditBoxFrame joinGameEditBox;
	private final GlueButtonFrame joinGameButton;
	private final GlueButtonFrame customJoinPanelCreateGameButton;
	private final GlueButtonFrame customJoinPanelLoadGameButton;
	private final UIFrame battleNetCustomCreatePanel;
	private final GlueButtonFrame customCreatePanelBackButton;
	final ScrollBarFrame createGameSpeedSlider;
	final StringFrame createGameSpeedValue;
	final CheckBoxFrame publicGameRadio;
	final CheckBoxFrame privateGameRadio;
	private final GlueButtonFrame customCreatePanelCreateButton;
	String customCreatePanelCurrentSelectedMapPath;
	final MapInfoPane customCreateMapInfoPane;
	War3MapConfig customCreateCurrentMapConfig;
	War3MapW3i customCreateCurrentMapInfo;
	War3Map customCreateCurrentMap;
	private UIFrame battleNetGameChatroom;
	private IntIntMap gameChatroomServerSlotToMapSlot;
	IntIntMap gameChatroomMapSlotToServerSlot;
	private final MapInfoPane gameChatroomMapInfoPane;
	private StringFrame gameChatroomGameNameValue;
	private GlueButtonFrame gameChatroomStartGameButton;
	private GlueButtonFrame gameChatroomCancelButton;
	private TextAreaFrame gameChatroomChatTextArea;
	EditBoxFrame gameChatroomChatEditBox;
	private ListBoxFrame joinGameListBox;
	private TeamSetupPane gameChatroomTeamSetupPane;
	private War3MapConfig gameChatroomMapConfig;
	private War3Map gameChatroomMap;
	private War3MapW3i gameChatroomMapInfo;

	public BattleNetUI(final GameUI rootFrame, final Viewport uiViewport, final Scene uiScene,
			final DataSource dataSource, final BattleNetUIActionListener actionListener) {
		this.rootFrame = rootFrame; this.uiViewport = uiViewport; this.uiScene = uiScene;
		this.dataSource = dataSource; this.actionListener = actionListener;
		// 创建战网帧
		this.battleNetMainFrame = rootFrame.createFrame("BattleNetMainFrame", rootFrame, 0, 0);
		if (this.battleNetMainFrame != null) { this.battleNetMainFrame.setVisible(false); }
		this.battleNetDoors = (SpriteFrame) rootFrame.getFrameByName("BattleNetMainBackground", 0);
		if (this.battleNetDoors != null) { this.battleNetDoors.setVisible(false); }
		this.battleNetChangePasswordPanel = rootFrame.getFrameByName("ChangePasswordPanel", 0);
		if (this.battleNetChangePasswordPanel != null) { this.battleNetChangePasswordPanel.setVisible(false); }
		this.battleNetChangeEmailPanel = rootFrame.getFrameByName("ChangeEmailPanel", 0);
		if (this.battleNetChangeEmailPanel != null) { this.battleNetChangeEmailPanel.setVisible(false); }
		this.battleNetPasswordRecoveryPanel = rootFrame.getFrameByName("PasswordRecoveryPanel", 0);
		if (this.battleNetPasswordRecoveryPanel != null) { this.battleNetPasswordRecoveryPanel.setVisible(false); }
		this.battleNetEmailBindPanel = rootFrame.getFrameByName("EmailBindPanel", 0);
		if (this.battleNetEmailBindPanel != null) { this.battleNetEmailBindPanel.setVisible(false); }

		// *******************************************
		// *
		// 服务条款面板
		// *
		// ******
		this.battleNetTOSPanel = rootFrame.getFrameByName("TOSPanel", 0);
		if (this.battleNetTOSPanel != null) { this.battleNetTOSPanel.setVisible(false); }

		final UIFrame tosTextArea = rootFrame.getFrameByName("TOSTextArea", 0);

		this.battleNetNewAccountPanel = rootFrame.getFrameByName("NewAccountPanel", 0);
		if (this.battleNetNewAccountPanel != null) { this.battleNetNewAccountPanel.setVisible(false); }

		this.naAccountName = (EditBoxFrame) rootFrame.getFrameByName("NAAccountName", 0);
		this.naPassword = (EditBoxFrame) rootFrame.getFrameByName("NAPassword", 0);
		this.naRepeatPassword = (EditBoxFrame) rootFrame.getFrameByName("NARepeatPassword", 0);

		this.battleNetCancelBackdrop = rootFrame.getFrameByName("CancelBackdrop", 0);
		if (this.battleNetCancelBackdrop != null) { this.battleNetCancelBackdrop.setVisible(false); }
		this.cancelButton = (GlueButtonFrame) rootFrame.getFrameByName("CancelButton", 0);
		this.battleNetOKBackdrop = rootFrame.getFrameByName("OKBackdrop", 0);
		if (this.battleNetOKBackdrop != null) { this.battleNetOKBackdrop.setVisible(false); }
		this.okButton = (GlueButtonFrame) rootFrame.getFrameByName("OKButton", 0);

		// *******************************************
		// *
		// 主登录面板
		// *
		// ******
		this.battleNetLoginPanel = rootFrame.getFrameByName("LoginPanel", 0);
		if (this.battleNetLoginPanel != null) { this.battleNetLoginPanel.setVisible(false); }

		this.accountNameEditBox = (EditBoxFrame) rootFrame.getFrameByName("AccountName", 0);
		final Runnable logonRunnable = new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon919(this, actionListener);
		if (this.accountNameEditBox != null) { this.accountNameEditBox.setOnEnter(logonRunnable); }
		this.passwordEditBox = (EditBoxFrame) rootFrame.getFrameByName("Password", 0);
		if (this.passwordEditBox != null) { this.passwordEditBox.setOnEnter(logonRunnable); }
		this.passwordRecoveryButton = (GlueButtonFrame) rootFrame.getFrameByName("PasswordRecoveryButton", 0);
		if (this.passwordRecoveryButton != null) { this.passwordRecoveryButton.setOnClick(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon918(this, actionListener)); }
		this.selectedRealmValue = (StringFrame) rootFrame.getFrameByName("SelectedRealmValue", 0);
		this.changeEmailButton = (GlueButtonFrame) rootFrame.getFrameByName("ChangeEmailButton", 0);
		if (this.changeEmailButton != null) { this.changeEmailButton.setEnabled(false); }
		this.changePasswordButton = (GlueButtonFrame) rootFrame.getFrameByName("ChangePasswordButton", 0);
		this.newAccountButton = (GlueButtonFrame) rootFrame.getFrameByName("NewAccountButton", 0);
		if (this.newAccountButton != null) { this.newAccountButton.setOnClick(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon1101(this, actionListener)); }
		this.tosButton = (GlueButtonFrame) rootFrame.getFrameByName("TOSButton", 0);
		if (this.tosButton != null) { this.tosButton.setOnClick(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIRunnable4(this)); }

		this.exitLoginRunnable = new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIRunnable3(this);

		this.logonButton = (GlueButtonFrame) rootFrame.getFrameByName("LogonButton", 0);
		if (this.logonButton != null) { this.logonButton.setOnClick(logonRunnable); }

		this.battleNetChatPanel = rootFrame.createFrame("BattleNetChatPanel", rootFrame, 0, 0);
		if (this.battleNetChatPanel != null) { this.battleNetChatPanel.setVisible(false); }

		// ********************************
		// 聊天面板
		// ********************************
		this.adFrame = (BackdropFrame) rootFrame.getFrameByName("AdFrame", 0);
		if (this.adFrame != null) { this.adFrame.setVisible(false); }
		this.logoFrame = (BackdropFrame) rootFrame.getFrameByName("LogoFrame", 0);
		if (this.logoFrame != null) { this.logoFrame.setVisible(false); }
		this.standardGameButton = (GlueButtonFrame) rootFrame.getFrameByName("StandardGameButton", 0);
		if (this.standardGameButton != null) { this.standardGameButton.setEnabled(false); }
		if (this.battleNetChatTopButtons != null) { this.battleNetChatTopButtons.add(this.standardGameButton); }
		this.quickStandardGameButton = (GlueButtonFrame) rootFrame.getFrameByName("QuickStandardGameButton", 0);
		if (this.quickStandardGameButton != null) { this.quickStandardGameButton.setEnabled(false); }
		if (this.battleNetChatTopButtons != null) { this.battleNetChatTopButtons.add(this.quickStandardGameButton); }
		this.standardTeamGameButton = (GlueButtonFrame) rootFrame.getFrameByName("StandardTeamGameButton", 0);
		if (this.standardTeamGameButton != null) { this.standardTeamGameButton.setEnabled(false); }
		if (this.battleNetChatTopButtons != null) { this.battleNetChatTopButtons.add(this.standardTeamGameButton); }
		this.customGameButton = (GlueButtonFrame) rootFrame.getFrameByName("CustomGameButton", 0);
		if (this.customGameButton != null) { this.customGameButton.setOnClick(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon915(this, actionListener)); }
		if (this.battleNetChatTopButtons != null) { this.battleNetChatTopButtons.add(this.customGameButton); }
		this.tournamentButton = (GlueButtonFrame) rootFrame.getFrameByName("TournamentButton", 0);
		if (this.tournamentButton != null) { this.tournamentButton.setEnabled(false); }
		if (this.battleNetChatTopButtons != null) { this.battleNetChatTopButtons.add(this.tournamentButton); }
		this.ladderButton = (GlueButtonFrame) rootFrame.getFrameByName("LadderButton", 0);
		if (this.ladderButton != null) { this.ladderButton.setEnabled(false); }
		if (this.battleNetChatTopButtons != null) { this.battleNetChatTopButtons.add(this.ladderButton); }
		this.profileButton = (GlueButtonFrame) rootFrame.getFrameByName("ProfileButton", 0);
		if (this.profileButton != null) { this.profileButton.setEnabled(false); }
		if (this.battleNetChatTopButtons != null) { this.battleNetChatTopButtons.add(this.profileButton); }
		this.chatPanel = rootFrame.getFrameByName("ChatPanel", 0);
		if (this.chatPanel != null) { this.chatPanel.setVisible(false); }
		this.chatChannelNameLabel = (StringFrame) rootFrame.getFrameByName("ChatChannelNameLabel", 0);
		this.chatChannelButton = (GlueTextButtonFrame) rootFrame.getFrameByName("ChatChannelButton", 0);
		if (this.chatChannelButton != null) { this.chatChannelButton.setOnClick(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon914(this, actionListener)); }
		this.chatTextArea = (TextAreaFrame) rootFrame.getFrameByName("ChatTextArea", 0);
		final EditBoxFrame chatEditBox = (EditBoxFrame) rootFrame.getFrameByName("BattleNetChatEditBox", 0);
		chatEditBox.setFilterAllowAny();
		chatEditBox.setOnEnter(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon913(this, actionListener, chatEditBox, rootFrame, uiViewport));
		this.chatQuitBattleNetButtonContainer = (SimpleFrame) rootFrame
				.getFrameByName("ChatQuitBattleNetButtonContainer", 0);

		// ********************************
		// 频道面板
		// ********************************
		this.channelPanel = rootFrame.getFrameByName("ChannelPanel", 0);
		if (this.channelPanel != null) { this.channelPanel.setVisible(false); }

		this.channelPanelBackButton = (GlueButtonFrame) rootFrame.getFrameByName("BackButton", 0);
		if (this.channelPanelBackButton != null) { this.channelPanelBackButton.setOnClick(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon912(this, actionListener)); }
		this.channelNameField = (EditBoxFrame) rootFrame.getFrameByName("ChannelNameField", 0);
		this.channelPanelJoinChannelButton = (GlueButtonFrame) rootFrame.getFrameByName("JoinChannelButton", 0);
		final Runnable onJoinChannelClick = new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon911(this, actionListener);
		if (this.channelNameField != null) { this.channelNameField.setOnEnter(onJoinChannelClick); }
		if (this.channelPanelJoinChannelButton != null) { this.channelPanelJoinChannelButton.setOnClick(onJoinChannelClick); }

		// ********************************
		// 欢迎面板
		// ********************************
		this.welcomePanel = rootFrame.getFrameByName("WelcomePanel", 0);
		if (this.welcomePanel != null) { this.welcomePanel.setVisible(false); }
		this.welcomeNewItemCount = (StringFrame) rootFrame.getFrameByName("WelcomeNewItemCount", 0);
		rootFrame.setText(this.welcomeNewItemCount, "(0)");
		this.welcomeNewsBoxContainer = (SimpleFrame) rootFrame.getFrameByName("NewsBoxContainer", 0);
		this.welcomeMOTDText = (StringFrame) rootFrame.getFrameByName("WelcomeMOTDText", 0);
		this.welcomeUpcomingTournamentPanel = rootFrame.getFrameByName("UpcomingTournamentPanel", 0);
		if (this.welcomeUpcomingTournamentPanel != null) { this.welcomeUpcomingTournamentPanel.setVisible(false); }
		this.welcomeEnterChatButton = (GlueButtonFrame) rootFrame.getFrameByName("EnterChatButton", 0);
		if (this.welcomeEnterChatButton != null) { this.welcomeEnterChatButton.setOnClick(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon910(this, actionListener)); }
		this.welcomeQuitBattleNetButtonContainer = (SimpleFrame) rootFrame
				.getFrameByName("WelcomeQuitBattleNetButtonContainer", 0);

		// ********************************
		// 退出按钮
		// ********************************
		this.quitBattleNetButton = (GlueButtonFrame) rootFrame.getFrameByName("QuitBattleNetButton", 0);
		if (this.quitBattleNetButton != null) { this.quitBattleNetButton.setOnClick(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon909(this, actionListener)); }

		// *******************************************
		// *
		// * New Account Panel NCS (Patch 1.31ish)
		// *
		// ******
		final UIFrame newAccountPanelNCS = rootFrame.getFrameByName("NewAccountPanelNCS", 0);
		if (newAccountPanelNCS != null) {
			newAccountPanelNCS.setVisible(false);
		}

		// *******************************************
		// *
		// 战网自定义加入面板
		// *
		// ******
		this.battleNetCustomJoinPanel = rootFrame.createFrame("BattleNetCustomJoinPanel", rootFrame, 0, 0);
		if (this.battleNetCustomJoinPanel != null) { this.battleNetCustomJoinPanel.setVisible(false); }

		this.customJoinPanelBackButton = (GlueButtonFrame) rootFrame.getFrameByName("CancelButton", 0);
		if (this.customJoinPanelBackButton != null) { this.customJoinPanelBackButton.setOnClick(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon908(this, actionListener)); }

		this.customJoinPanelCreateGameButton = (GlueButtonFrame) rootFrame.getFrameByName("CreateGameButton", 0);
		if (this.customJoinPanelCreateGameButton != null) { this.customJoinPanelCreateGameButton.setOnClick(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon907(this, actionListener)); }

		this.customJoinPanelLoadGameButton = (GlueButtonFrame) rootFrame.getFrameByName("LoadGameButton", 0);
		if (this.customJoinPanelLoadGameButton != null) { this.customJoinPanelLoadGameButton.setEnabled(false); }

		final SimpleFrame joinGameListContainer = (SimpleFrame) this.rootFrame.getFrameByName("JoinGameListContainer",
				0);
		this.joinGameListBox = (ListBoxFrame) this.rootFrame.createFrameByType("LISTBOX", "MapListBox",
				joinGameListContainer, "WITHCHILDREN", 0);
		if (this.joinGameListBox != null) { this.joinGameListBox.setSetAllPoints(true); }
		final StringFrame joinGameListLabel = (StringFrame) this.rootFrame.getFrameByName("JoinGameListLabel", 0);
		if (this.joinGameListBox != null) { this.joinGameListBox.setFrameFont(joinGameListLabel.getFrameFont()); }

		this.joinGameEditBox = (EditBoxFrame) this.rootFrame.getFrameByName("JoinGameNameEditBox", 0);

		if (this.joinGameListBox != null) { this.joinGameListBox.setSelectionListener(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon202(this, rootFrame, uiViewport)); }
		joinGameListContainer.add(this.joinGameListBox);
		this.joinGameButton = (GlueButtonFrame) this.rootFrame.getFrameByName("JoinGameButton", 0);
		if (this.joinGameButton != null) { this.joinGameButton.setOnClick(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon906(this, actionListener)); }

		// *******************************************
		// *
		// 战网自定义创建面板
		// *
		// ******
		this.battleNetCustomCreatePanel = rootFrame.createFrame("BattleNetCustomCreatePanel", rootFrame, 0, 0);
		if (this.battleNetCustomCreatePanel != null) { this.battleNetCustomCreatePanel.setVisible(false); }

		final EditBoxFrame customCreatePanelNameEditBox = (EditBoxFrame) rootFrame
				.getFrameByName("CreateGameNameEditBox", 0);

		this.customCreatePanelBackButton = (GlueButtonFrame) rootFrame.getFrameByName("CancelButton", 0);
		if (this.customCreatePanelBackButton != null) { this.customCreatePanelBackButton.setOnClick(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon905(this, actionListener)); }

		this.customCreatePanelCreateButton = (GlueButtonFrame) rootFrame.getFrameByName("CreateGameButton", 0);

		final StringFrame mapListLabel = (StringFrame) this.rootFrame.getFrameByName("MapListLabel", 0);
		final MapListContainer mapListContainer = new com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.MapListContainer(this.rootFrame, this.uiViewport
				, "MapListContainer", dataSource, mapListLabel.getFrameFont());
		mapListContainer.addSelectionListener(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon702(this, actionListener, dataSource, rootFrame, uiViewport));

		this.createGameSpeedValue = (StringFrame) this.rootFrame.getFrameByName("CreateGameSpeedValue", 0);

		this.createGameSpeedSlider = (ScrollBarFrame) this.rootFrame.getFrameByName("CreateGameSpeedSlider", 0);
		if (this.createGameSpeedSlider != null) { this.createGameSpeedSlider.setChangeListener(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon201(this)); }
		if (this.createGameSpeedSlider != null) {
			this.createGameSpeedSlider.setValue(rootFrame, uiViewport, LobbyGameSpeed.NORMAL.ordinal()); }

		this.publicGameRadio = (CheckBoxFrame) this.rootFrame.getFrameByName("PublicGameRadio", 0);
		this.privateGameRadio = (CheckBoxFrame) this.rootFrame.getFrameByName("PrivateGameRadio", 0);

		if (this.publicGameRadio != null) { this.publicGameRadio.setOnClick(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIRunnable2(this)); }
		if (this.privateGameRadio != null) { this.privateGameRadio.setOnClick(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIRunnable1(this)); }
		this.publicGameRadio.setChecked(true); {
//		this.privateGameRadio.setEnabled(false);
			final SimpleFrame mapInfoPaneContainer = (SimpleFrame) this.rootFrame.getFrameByName("MapInfoPaneContainer",
					0);
			this.customCreateMapInfoPane = new com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.MapInfoPane(this.rootFrame, this.uiViewport, mapInfoPaneContainer);
		}

		if (this.customCreatePanelCreateButton != null) { this.customCreatePanelCreateButton.setOnClick(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon904(this, actionListener, customCreatePanelNameEditBox, rootFrame, uiScene, uiViewport)); }

		// *******************************************
		// *
		// 战网自定义创建面板
		// *
		// ******
		this.battleNetGameChatroom = rootFrame.createFrame("GameChatroom", rootFrame, 0, 0);
		this.battleNetGameChatroom.setVisible(false); {

			final SimpleFrame teamSetupContainer = (SimpleFrame) this.rootFrame.getFrameByName("TeamSetupContainer", 0);
			this.gameChatroomTeamSetupPane = new com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.TeamSetupPane(this.rootFrame, this.uiViewport, teamSetupContainer);
		} {

			final SimpleFrame mapInfoPaneContainer = (SimpleFrame) this.rootFrame.getFrameByName("MapInfoPaneContainer",
					0);
			this.gameChatroomMapInfoPane = new com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.MapInfoPane(this.rootFrame, this.uiViewport, mapInfoPaneContainer);
		}

		this.gameChatroomGameNameValue = (StringFrame) this.rootFrame.getFrameByName("GameNameValue", 0);

		this.gameChatroomStartGameButton = (GlueButtonFrame) rootFrame.getFrameByName("StartGameButton", 0);

		if (this.gameChatroomStartGameButton != null) { this.gameChatroomStartGameButton.setOnClick(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon903(this, actionListener)); }

		this.gameChatroomCancelButton = (GlueButtonFrame) rootFrame.getFrameByName("CancelButton", 0);
		if (this.gameChatroomCancelButton != null) { this.gameChatroomCancelButton.setOnClick(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon902(this, actionListener)); }

		this.gameChatroomChatTextArea = (TextAreaFrame) rootFrame.getFrameByName("ChatTextArea", 0);
		this.gameChatroomChatEditBox = (EditBoxFrame) rootFrame.getFrameByName("ChatEditBox", 0);
		if (this.gameChatroomChatEditBox != null) { this.gameChatroomChatEditBox.setFilterAllowAny(); }
		if (this.gameChatroomChatEditBox != null) { this.gameChatroomChatEditBox.setOnEnter(new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon901(this, actionListener, rootFrame, uiViewport)); }
	}

	public void setTopButtonsVisible(final boolean flag) {
		for (final GlueButtonFrame frame : this.battleNetChatTopButtons) {
			frame.setVisible(flag);
		}
	}

	public SpriteFrame getDoors() {
		return this.battleNetDoors;
	}

	public void setVisible(final boolean b) {
		this.battleNetMainFrame.setVisible(b);
	}

	public void showLoginPrompt(final String selectedRealm) {
		this.rootFrame.setText(this.selectedRealmValue, selectedRealm);
		this.battleNetLoginPanel.setVisible(true);
		this.battleNetCancelBackdrop.setVisible(true);
		this.cancelButton.setOnClick(this.exitLoginRunnable);
	}

	public void hide() {
		this.battleNetLoginPanel.setVisible(false);
		this.battleNetCancelBackdrop.setVisible(false);
		this.battleNetChatPanel.setVisible(false);
		hideCurrentScreen();
	}

	public void loginAccepted(final long sessionToken, final String welcomeMessage) {
		this.battleNetLoginPanel.setVisible(false);
		this.battleNetCancelBackdrop.setVisible(false);
		this.gamingNetworkSessionToken = sessionToken;
		this.rootFrame.setText(this.welcomeMOTDText, welcomeMessage);
	}

	public void showWelcomeScreen() {
		setTopButtonsVisible(true);
		this.battleNetChatPanel.setVisible(true);
		this.welcomePanel.setVisible(true);
		this.quitBattleNetButton.setVisible(true);
		this.quitBattleNetButton.setParent(this.welcomeQuitBattleNetButtonContainer);
		this.quitBattleNetButton.setWidth(0); // 待办：把宽高设为 0 大概并无必要
		this.quitBattleNetButton.setHeight(0);
		this.quitBattleNetButton.clearFramePointAssignments();
		this.quitBattleNetButton.setSetAllPoints(true);
		this.quitBattleNetButton.positionBounds(this.rootFrame, this.uiViewport);
	}

	public void showCustomGameMenu() {
		this.battleNetCustomJoinPanel.setVisible(true);
	}

	public void showCustomGameCreateMenu() {
		this.battleNetCustomCreatePanel.setVisible(true);
	}

	public void hideWelcomeScreen() {
		this.welcomePanel.setVisible(false);
		this.quitBattleNetButton.setVisible(false);
	}

	public void hideCurrentScreen() {
		this.welcomePanel.setVisible(false);
		this.chatPanel.setVisible(false);
		this.channelPanel.setVisible(false);
		this.welcomePanel.setVisible(false);
		this.quitBattleNetButton.setVisible(false);
		this.battleNetCustomJoinPanel.setVisible(false);
		this.battleNetCustomCreatePanel.setVisible(false);
		this.battleNetGameChatroom.setVisible(false);
		setTopButtonsVisible(false);
	}

	public void showChatChannel() {
		setTopButtonsVisible(true);
		this.chatPanel.setVisible(true);
		this.quitBattleNetButton.setVisible(true);
		this.quitBattleNetButton.setParent(this.chatQuitBattleNetButtonContainer);
		this.quitBattleNetButton.setWidth(0); // 待办：把宽高设为 0 大概并无必要
		this.quitBattleNetButton.setHeight(0);
		this.quitBattleNetButton.clearFramePointAssignments();
		this.quitBattleNetButton.setSetAllPoints(true);
		this.quitBattleNetButton.positionBounds(this.rootFrame, this.uiViewport);
	}

	public void accountCreatedOk() {
		leaveNewAccountPanel();
	}

	void leaveNewAccountPanel() {
		BattleNetUI.this.battleNetLoginPanel.setVisible(true);
		BattleNetUI.this.battleNetNewAccountPanel.setVisible(false);
		BattleNetUI.this.battleNetOKBackdrop.setVisible(false);
		BattleNetUI.this.cancelButton.setOnClick(BattleNetUI.this.exitLoginRunnable);
	}

	public long getGamingNetworkSessionToken() {
		return this.gamingNetworkSessionToken;
	}

	public void joinedChannel(final String channelName) {
		this.currentChannel = channelName;
		this.rootFrame.setText(this.chatChannelNameLabel, channelName);
		final String messageText = String.format(this.rootFrame.getTemplates().getDecoratedString("BNET_JOIN_CHANNEL"),
				channelName);
		this.chatTextArea.addItem(messageText, this.rootFrame, this.uiViewport);
	}

	public void joinedGame(final String gameName, final boolean host) {
		this.currentChannel = null;
		this.gameChatroomChatTextArea.removeAllItems();
		this.rootFrame.setText(this.gameChatroomGameNameValue, gameName);
		this.gameChatroomStartGameButton.setEnabled(host);
	}

	public void channelMessage(final String userName, final String message) {
		final String messageText = String.format(this.rootFrame.getTemplates().getDecoratedString("CHATEVENT_ID_TALK"),
				this.rootFrame.getTemplates().getDecoratedString("CHATCOLOR_TALK_USER"), userName,
				this.rootFrame.getTemplates().getDecoratedString("CHATCOLOR_TALK_MESSAGE"), message);
		if (this.currentChannel == null) {
			this.gameChatroomChatTextArea.addItem(messageText, this.rootFrame, this.uiViewport);
		} else {
			this.chatTextArea.addItem(messageText, this.rootFrame, this.uiViewport);
		}
	}

	public void channelEmote(final String userName, final String message) {
		final String messageText = String.format(this.rootFrame.getTemplates().getDecoratedString("CHATEVENT_ID_EMOTE"),
				this.rootFrame.getTemplates().getDecoratedString("CHATCOLOR_EMOTE_MESSAGE"), userName, message);
		if (this.currentChannel == null) {
			this.gameChatroomChatTextArea.addItem(messageText, this.rootFrame, this.uiViewport);
		} else {
			this.chatTextArea.addItem(messageText, this.rootFrame, this.uiViewport);
		}
	}

	public void channelServerMessage(final String userName, final ChannelServerMessageType messageType) {
		String msgKey; {
			final Object _sw131 = messageType;
				if ((((Enum<?>) _sw131).name().equals("JOIN_GAME"))) {
					{
								msgKey = "NETMESSAGE_PLAYERJOINED";

							}

				} else if ((((Enum<?>) _sw131).name().equals("LEAVE_GAME"))) {
					{
								msgKey = "NETMESSAGE_PLAYERLEFT";

							}

				} else {
					{
								msgKey = "NETERROR_DEFAULTERROR";

							}

				}
		}

		final String messageText = String.format(this.rootFrame.getTemplates().getDecoratedString(msgKey), userName);
		if (this.currentChannel == null) {
			this.gameChatroomChatTextArea.addItem(messageText, this.rootFrame, this.uiViewport);
		} else {
			this.chatTextArea.addItem(messageText, this.rootFrame, this.uiViewport);
		}
	}

	public void showChannelMenu() {
		this.channelPanel.setVisible(true);
	}

	public String getCurrentChannel() {
		return this.currentChannel;
	}

	public void showCustomGameLobby() {
		this.battleNetGameChatroom.setVisible(true);
	}

	public void beginGamesList() {
		this.joinGameListBox.removeAllItems();
	}

	public void gamesListItem(final String gameName, final int openSlots, final int totalSlots) {
		this.joinGameListBox.addItem(gameName, this.rootFrame, this.uiViewport);
	}

	public void endGamesList() {

	}

	public void setJoinGamePreviewMap(final File mapLookupFile) {
		War3Map map;
		try {
			map = War3MapViewer.beginLoadingMap(this.dataSource, mapLookupFile.getPath());

			final War3MapW3i mapInfo = map.readMapInformation();
			final WTS wtsFile = Warcraft3MapObjectData.loadWTS(map);
			this.rootFrame.setMapStrings(wtsFile);
			final War3MapConfig war3MapConfig = new com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.War3MapConfig(WarsmashConstants.MAX_PLAYERS);
			setGameChatroomMap(map, mapInfo, war3MapConfig);
		}
		catch (final IOException e) {
			LOGGER.catching(e);
			this.actionListener.showError("NETERROR_MAPFILEREAD");
		}

	}

	private void setGameChatroomMap(final War3Map map, final War3MapW3i mapInfo, final War3MapConfig war3MapConfig)
			throws IOException {
		this.gameChatroomMap = map;
		this.gameChatroomMapInfo = mapInfo;
		this.gameChatroomMapConfig = war3MapConfig;
		for (int i = 0; (i < WarsmashConstants.MAX_PLAYERS) && (i < mapInfo.getPlayers().size()); i++) {
			final CBasePlayer player = war3MapConfig.getPlayer(i);
			player.setName(this.rootFrame.getTrigStr(mapInfo.getPlayers().get(i).getName()));
		}
		Jass2.loadConfig(map, this.uiViewport, this.uiScene, this.rootFrame, war3MapConfig,
				WarsmashConstants.JASS_FILE_LIST).config();
		final IntIntMap serverSlotToMapSlot = new com.badlogic.gdx.utils.IntIntMap(WarsmashConstants.MAX_PLAYERS);
		final IntIntMap mapSlotToServerSlot = new com.badlogic.gdx.utils.IntIntMap(WarsmashConstants.MAX_PLAYERS);
		int serverSlot = 0;
		for (int i = 0; i < WarsmashConstants.MAX_PLAYERS; i++) {
			final CBasePlayer player = war3MapConfig.getPlayer(i);
			if (player.getController() == CMapControl.COMPUTER) {
				if (mapInfo.hasFlag(War3MapW3iFlags.FIXED_PLAYER_SETTINGS_FOR_CUSTOM_FORCES)) {
					player.setSlotState(CPlayerSlotState.PLAYING);
				}
			} else if (player.getController() == CMapControl.USER) {
				serverSlotToMapSlot.put(serverSlot, i);
				mapSlotToServerSlot.put(i, serverSlot);
				serverSlot++;
			}
		}
		this.gameChatroomServerSlotToMapSlot = serverSlotToMapSlot;
		this.gameChatroomMapSlotToServerSlot = mapSlotToServerSlot;
		this.gameChatroomMapInfoPane.setMap(this.rootFrame, this.uiViewport, map, mapInfo, war3MapConfig);
		this.gameChatroomTeamSetupPane.setMap(this.rootFrame, this.uiViewport, war3MapConfig,
				mapInfo.getPlayers().size(), mapInfo, new com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIAnon701(this));

	}

	public void gameLobbySlotSetPlayerType(final int slot, final LobbyPlayerType playerType) {
		if (this.gameChatroomServerSlotToMapSlot != null) {
			final int mapSlot = this.gameChatroomServerSlotToMapSlot.get(slot, -1);
			if (mapSlot != -1) {
				LOGGER.error("mapSlot got mapping " + mapSlot + " for " + slot);
				final CBasePlayer player = this.gameChatroomMapConfig.getPlayer(mapSlot);
				player.setObserver(false); {
					final Object _sw130 = playerType;
						if ((((Enum<?>) _sw130).name().equals("OPEN"))) {

												player.setController(CMapControl.NONE);
												player.setSlotState(CPlayerSlotState.EMPTY);
												player.setAIDifficulty(null);


						} else if ((((Enum<?>) _sw130).name().equals("CLOSED"))) {

												player.setController(CMapControl.NONE);
												player.setSlotState(CPlayerSlotState.PLAYING);
												player.setAIDifficulty(null);


						} else if ((((Enum<?>) _sw130).name().equals("COMPUTER_NEWBIE"))) {

												player.setController(CMapControl.COMPUTER);
												player.setSlotState(CPlayerSlotState.PLAYING);
												player.setAIDifficulty(AIDifficulty.NEWBIE);


						} else if ((((Enum<?>) _sw130).name().equals("COMPUTER_NORMAL"))) {

												player.setController(CMapControl.COMPUTER);
												player.setSlotState(CPlayerSlotState.PLAYING);
												player.setAIDifficulty(AIDifficulty.NORMAL);


						} else if ((((Enum<?>) _sw130).name().equals("COMPUTER_INSANE"))) {

												player.setController(CMapControl.COMPUTER);
												player.setSlotState(CPlayerSlotState.PLAYING);
												player.setAIDifficulty(AIDifficulty.INSANE);


						} else if ((((Enum<?>) _sw130).name().equals("USER"))) {

												player.setController(CMapControl.USER);
												player.setSlotState(CPlayerSlotState.PLAYING);
												player.setAIDifficulty(null);


						} else if ((((Enum<?>) _sw130).name().equals("OBSERVER"))) {

												player.setController(CMapControl.NONE);
												player.setSlotState(CPlayerSlotState.EMPTY);
												player.setAIDifficulty(null);
												player.setObserver(true);


						}
				}
				this.gameChatroomTeamSetupPane.notifyPlayerDataUpdated(mapSlot, this.rootFrame, this.uiViewport,
						this.gameChatroomMapConfig, this.gameChatroomMapInfo);
			} else {
				LOGGER.error("gameLobbySlotSetPlayerType(" + slot + "," + playerType
					+ ") failed, no such map slot");
			}
		} else {
			LOGGER.error("gameLobbySlotSetPlayerType(" + slot + "," + playerType
				+ ") failed, no ServerSlotToMapSlot");
		}
	}

	public void gameLobbySlotSetPlayer(final int slot, final String userName) {
		if (this.gameChatroomServerSlotToMapSlot != null) {
			final int mapSlot = this.gameChatroomServerSlotToMapSlot.get(slot, -1);
			if (mapSlot != -1) {
				LOGGER.error("mapSlot got mapping " + mapSlot + " for " + slot);
				final CBasePlayer player = this.gameChatroomMapConfig.getPlayer(mapSlot);
				player.setName(userName);
				this.gameChatroomTeamSetupPane.notifyPlayerDataUpdated(mapSlot, this.rootFrame, this.uiViewport,
						this.gameChatroomMapConfig, this.gameChatroomMapInfo);
			} else {
				LOGGER.error("gameLobbySlotSetPlayer(" + slot + "," + userName + ") failed, no such map slot");
			}
		} else {
			LOGGER.error("gameLobbySlotSetPlayer(" + slot + "," + userName + ") failed, no ServerSlotToMapSlot");
		}
	}

	public void gameLobbySlotSetObserver(final int slot, final String userName) {
		this.gameChatroomTeamSetupPane.setObserverSeat(this.rootFrame, this.uiViewport, slot, userName);
	}

	public void gameLobbySlotSetPlayerRace(final int slot, final int raceItemIndex) {
		if (this.gameChatroomServerSlotToMapSlot != null) {
			final int mapSlot = this.gameChatroomServerSlotToMapSlot.get(slot, -1);
			if (mapSlot != -1) {
				LOGGER.error("mapSlot got mapping " + mapSlot + " for " + slot);
				final CBasePlayer player = this.gameChatroomMapConfig.getPlayer(mapSlot);
				if (raceItemIndex == 0) {
					player.setRacePref(WarsmashConstants.RACE_MANAGER.getRandomRacePreference());
				} else {
					final CRace race = WarsmashConstants.RACE_MANAGER.getRace(raceItemIndex);
					final CRacePreference racePreference = WarsmashConstants.RACE_MANAGER
							.getRacePreferenceForRace(race);
					player.setRacePref(racePreference);
				}
				this.gameChatroomTeamSetupPane.notifyPlayerDataUpdated(mapSlot, this.rootFrame, this.uiViewport,
						this.gameChatroomMapConfig, this.gameChatroomMapInfo);
			} else {
				LOGGER.error("gameLobbySlotSetPlayerRace(" + slot + "," + raceItemIndex
					+ ") failed, no such map slot");
			}
		} else {
			LOGGER.error("gameLobbySlotSetPlayerRace(" + slot + "," + raceItemIndex
				+ ") failed, no ServerSlotToMapSlot");
		}
	}

	public void setJoinGamePreviewMapToHostedMap() {
		try {
			setGameChatroomMap(this.customCreateCurrentMap, this.customCreateCurrentMapInfo,
					this.customCreateCurrentMapConfig);
		}
		catch (final IOException e) {
			throw new java.lang.IllegalStateException(e);
		}
	}

	public String getLastHostedGamePath() {
		return this.customCreatePanelCurrentSelectedMapPath;
	}

	public void clearJoinGamePreviewMap(final String mapPreviewName) {
		this.gameChatroomMapInfoPane.clearMap(this.rootFrame, this.uiViewport, mapPreviewName);
		this.gameChatroomTeamSetupPane.clearMap(this.rootFrame, this.uiViewport);
		this.gameChatroomServerSlotToMapSlot = null;
		this.gameChatroomMapSlotToServerSlot = null;
	}

	public IntIntMap getGameChatroomMapSlotToServerSlot() {
		return this.gameChatroomMapSlotToServerSlot;
	}

	public IntIntMap getGameChatroomServerSlotToMapSlot() {
		return this.gameChatroomServerSlotToMapSlot;
	}

	public War3Map getGameChatroomMap() {
		return this.gameChatroomMap;
	}

	public War3MapConfig getGameChatroomMapConfig() {
		return this.gameChatroomMapConfig;
	}

	public War3MapW3i getGameChatroomMapInfo() {
		return this.gameChatroomMapInfo;
	}
}
