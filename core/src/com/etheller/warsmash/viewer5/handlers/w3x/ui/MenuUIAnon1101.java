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
import com.etheller.warsmash.parsers.fdf.frames.ListBoxFrame.ListBoxSelelectionListener;
import com.etheller.warsmash.parsers.fdf.frames.SetPoint;
import com.etheller.warsmash.parsers.fdf.frames.SimpleFrame;
import com.etheller.warsmash.parsers.fdf.frames.SpriteFrame;
import com.etheller.warsmash.parsers.fdf.frames.StringFrame;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;
import com.etheller.warsmash.parsers.jass.Jass2;
import com.etheller.warsmash.parsers.jass.Jass2.RootFrameListener;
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
import com.etheller.warsmash.viewer5.handlers.w3x.AnimationTokens.PrimaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SequenceUtils;
import com.etheller.warsmash.viewer5.handlers.w3x.UnitSound;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer.MapLoader;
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

public class MenuUIAnon1101 implements BattleNetUIActionListener {
	private final MenuUI outer;

	public MenuUIAnon1101(final MenuUI outer) {
		this.outer = outer;
	}


					@Override
					public void cancelLoginPrompt() {
						this.outer.battleNetUI.hide();
						this.outer.battleNetUI.getDoors().setSequence(PrimaryTag.DEATH);
						this.outer.menuScreen.unAlternateModelBackToNormal();
						this.outer.menuState = MenuUI.MenuState.LEAVING_BATTLE_NET;
						this.outer.gamingNetworkConnection.userRequestDisconnect();
					}

					@Override
					public void recoverPassword(final String text) {

					}

					@Override
					public void logon(final String accountName, final String password) {
						if (accountName.isEmpty()) {
							this.outer.dialog.showError("ERROR_ID_NAMEBLANK", null);
						}
						else if (password.isEmpty()) {
							this.outer.dialog.showError("NETERROR_NOPASSWORD", null);
						}
						else {
							final char[] passwordData = getPasswordData(password);
							this.outer.gamingNetworkConnection.login(accountName, passwordData);
						}
					}

					private char[] getPasswordData(final String password) {
						final int nPasswordChars = password.length();
						final char[] passwordData = new char[nPasswordChars];
						password.getChars(0, nPasswordChars, passwordData, 0);
						return passwordData;
					}

					@Override
					public void quitBattleNet() {
						this.outer.battleNetUI.hide();
						this.outer.playCurrentBattleNetGlueSpriteDeath();
						this.outer.glueSpriteLayerCenter.setSequence("Death");
						this.outer.menuState = MenuUI.MenuState.LEAVING_BATTLE_NET_FROM_LOGGED_IN;
						this.outer.gamingNetworkConnection.userRequestDisconnect();
					}

					@Override
					public void openCustomGameMenu() {
						this.outer.battleNetUI.hideCurrentScreen();
						this.outer.playCurrentBattleNetGlueSpriteDeath();
						final boolean insideTopBarMode = this.outer.isInsideTopBarMode();
						if (insideTopBarMode) {
							this.outer.glueSpriteLayerCenter.setSequence("Death");
						}
						this.outer.menuState = MenuUI.MenuState.GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU;
						if (this.outer.gameListQueryTask != null) {
							this.outer.gameListQueryTask.cancel();
						}
						this.outer.gameListQueryTask = Timer.instance().scheduleTask(new MenuUIAnon901(this.outer), 0.0f, 5.0f);
					}

					@Override
					public void enterDefaultChat() {
						this.outer.requestEnterDefaultChat();
					}

					@Override
					public void returnToChat() {
						this.outer.battleNetUI.hideCurrentScreen();
						this.outer.playCurrentBattleNetGlueSpriteDeath();
						if (this.outer.battleNetUI.getCurrentChannel() == null) {
							this.outer.menuState = MenuUI.MenuState.GOING_TO_BATTLE_NET_WELCOME;
						}
						else {
							final boolean insideTopBarMode = this.outer.isInsideTopBarMode();
							if (insideTopBarMode) {
								this.outer.menuState = MenuUI.MenuState.GOING_TO_BATTLE_NET_CHAT_CHANNEL;
							}
							else {
								this.outer.menuState = MenuUI.MenuState.GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE;
							}
						}
					}

					@Override
					public void requestJoinChannel(final String text) {
						this.outer.gamingNetworkConnection
								.joinChannel(this.outer.battleNetUI.getGamingNetworkSessionToken(), text);
					}

					@Override
					public void createAccount(final String username, final String password,
							final String repeatPassword) {
						if (!password.equals(repeatPassword)) {
							this.outer.dialog.showError("NETERROR_PASSWORDMISMATCH", null);
						}
						else if (username.isEmpty()) {
							this.outer.dialog.showError("ERROR_ID_NAMEBLANK", null);
						}
						else if (password.isEmpty()) {
							this.outer.dialog.showError("NETERROR_NOPASSWORD", null);
						}
						else if (username.length() < 3) {
							// TODO checks like this should be server side!!!
							this.outer.dialog.showError("NETERROR_USERNAMETOOSHORT", null);
						}
						else if (password.length() < 3) {
							this.outer.dialog.showError("NETERROR_PASSWORDTOOSHORT", null);
						}
						else {
							final char[] passwordData = getPasswordData(password);
							this.outer.gamingNetworkConnection.createAccount(username, passwordData);
						}
					}

					@Override
					public void submitChatText(final String text) {
						if (text.startsWith("/me ")) {
							this.outer.gamingNetworkConnection.emoteMessage(
									this.outer.battleNetUI.getGamingNetworkSessionToken(), text.substring(4));
						}
						else {
							this.outer.gamingNetworkConnection
									.chatMessage(this.outer.battleNetUI.getGamingNetworkSessionToken(), text);
						}
					}

					@Override
					public void showChannelChooserPanel() {
						this.outer.battleNetUI.hideCurrentScreen();
						this.outer.playCurrentBattleNetGlueSpriteDeath();
						this.outer.menuState = MenuUI.MenuState.GOING_TO_BATTLE_NET_CHANNEL_MENU;

					}

					@Override
					public void showCreateGameMenu() {
						this.outer.battleNetUI.hideCurrentScreen();
						this.outer.playCurrentBattleNetGlueSpriteDeath();
						this.outer.menuState = MenuUI.MenuState.GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU;
					}

					@Override
					public void requestJoinGame(final String text) {
						this.outer.gamingNetworkConnection
								.joinGame(this.outer.battleNetUI.getGamingNetworkSessionToken(), text);
					}

					@Override
					public void showError(final String errorKey) {
						this.outer.dialog.showError(errorKey, null);
					}

					@Override
					public void createGame(final String gameName, final String mapPath, final int mapPlayerSlots,
							final LobbyGameSpeed gameSpeed, final HostedGameVisibility hostedGameVisibility,
							final long mapChecksum, final War3Map map) {
						this.outer.gamingNetworkConnection.createGame(
								this.outer.battleNetUI.getGamingNetworkSessionToken(), gameName, mapPath,
								mapPlayerSlots, gameSpeed, hostedGameVisibility, mapChecksum);
						final SeekableByteChannel inputChannel = map.getInternalMpqContentsDataSource()
								.getInputChannel();
						try {
							inputChannel.position(0);
							final ByteBuffer mapDataBuffer = ByteBuffer.allocate(1300).clear();
							int mapSeqNo = 0;
							while (inputChannel.read(mapDataBuffer) != -1) {
								mapDataBuffer.flip();
								this.outer.gamingNetworkConnection.uploadMapData(
										this.outer.battleNetUI.getGamingNetworkSessionToken(), mapSeqNo++,
										mapDataBuffer);
								mapDataBuffer.clear();
							}
							this.outer.gamingNetworkConnection
									.mapDone(this.outer.battleNetUI.getGamingNetworkSessionToken(), mapSeqNo);
						}
						catch (final IOException e) {
							throw new IllegalStateException(e);
						}
					}

					@Override
					public void leaveCustomGame() {
						this.outer.gamingNetworkConnection
								.leaveGame(this.outer.battleNetUI.getGamingNetworkSessionToken());
					}

					@Override
					public void gameLobbySetPlayerRace(final int serverSlot, final int raceItemIndex) {
						this.outer.gamingNetworkConnection.gameLobbySetPlayerRace(
								this.outer.battleNetUI.getGamingNetworkSessionToken(), serverSlot, raceItemIndex);
					}

					@Override
					public void gameLobbySetPlayerSlot(final int serverSlot, final LobbyPlayerType lobbyPlayerType) {
						this.outer.gamingNetworkConnection.gameLobbySetPlayerSlot(
								this.outer.battleNetUI.getGamingNetworkSessionToken(), serverSlot, lobbyPlayerType);
					}

					@Override
					public void startGame() {
						this.outer.gamingNetworkConnection
								.gameLobbyStartGame(this.outer.battleNetUI.getGamingNetworkSessionToken());
					}
				}
