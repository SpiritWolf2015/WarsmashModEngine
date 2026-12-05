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

public class MenuUIAnon1103 implements GamingNetworkServerToClientListener {
	private final MenuUI outer;
	private final DataSource dataSource;
	private final GamingNetworkConnection gamingNetworkConnection;
	private final String mapDownloadDir;

	public MenuUIAnon1103(final MenuUI outer, final DataSource dataSource, final GamingNetworkConnection gamingNetworkConnection, final String mapDownloadDir) {
		this.outer = outer;
		this.dataSource = dataSource;
		this.gamingNetworkConnection = gamingNetworkConnection;
		this.mapDownloadDir = mapDownloadDir;
	}

			boolean creatingGame = false;
			private CurrentNetGameMapLookup currentNetGameMapLookup;
			private long lastJoinGameChecksum;

			@Override
			public void disconnected() {
				Gdx.app.postRunnable(new MenuUIAnon932(this.outer));
			}

			@Override
			public void loginOk(final long sessionToken, final String welcomeMessage) {
				Gdx.app.postRunnable(new MenuUIAnon931(this.outer, sessionToken, welcomeMessage));
			}

			@Override
			public void loginFailed(final LoginFailureReason loginFailureReason) {
				Gdx.app.postRunnable(new MenuUIAnon930(this.outer, loginFailureReason));
			}

			@Override
			public void joinedChannel(final String channelName) {
				Gdx.app.postRunnable(new MenuUIAnon929(this.outer, channelName));
			}

			@Override
			public void handshakeDenied(final HandshakeDeniedReason reason) {
				Gdx.app.postRunnable(new MenuUIAnon928(this.outer, reason));
			}

			@Override
			public void handshakeAccepted() {
				Gdx.app.postRunnable(new MenuUIAnon927(this.outer));
			}

			@Override
			public void channelMessage(final String userName, final String message) {
				Gdx.app.postRunnable(new MenuUIAnon926(this.outer, message, userName));
			}

			@Override
			public void channelEmote(final String userName, final String message) {
				Gdx.app.postRunnable(new MenuUIAnon925(this.outer, message, userName));
			}

			@Override
			public void channelServerMessage(final String userName, final ChannelServerMessageType messageType) {
				Gdx.app.postRunnable(new MenuUIAnon924(this.outer, messageType, userName));
			}

			@Override
			public void badSession() {
				Gdx.app.postRunnable(new MenuUIAnon923(this.outer));
			}

			@Override
			public void accountCreationOk() {
				Gdx.app.postRunnable(new MenuUIAnon922(this.outer));
			}

			@Override
			public void accountCreationFailed(final AccountCreationFailureReason reason) {
				Gdx.app.postRunnable(new MenuUIAnon921(this.outer, reason));
			}

			@Override
			public void joinedGame(final String gameName, final String mapName, final long mapChecksum) {
				this.lastJoinGameChecksum = mapChecksum;
				Gdx.app.postRunnable(new MenuUIAnon920(this.outer, this, mapChecksum, currentNetGameMapLookup, this.dataSource, gameName, this.gamingNetworkConnection, this.mapDownloadDir, mapName));
			}

			@Override
			public void joinGameFailed(final JoinGameFailureReason reason) {
				Gdx.app.postRunnable(new MenuUIAnon919(this.outer, reason));
			}

			@Override
			public void serverErrorMessage(final ServerErrorMessageType messageType) {
				Gdx.app.postRunnable(new MenuUIAnon918(this.outer, messageType));
			}

			@Override
			public void gameCreationFailed(final GameCreationFailureReason reason) {
				Gdx.app.postRunnable(new MenuUIAnon917(this.outer, reason));
			}

			@Override
			public void gameCreationOk() {
				MenuUI.LOGGER.info("NOTE: Server says we created a game OK");
				// NOTE: immediately following this the server should tell us we joined a game
				Gdx.app.postRunnable(new MenuUIAnon916(this.outer, creatingGame));
			}

			@Override
			public void beginGamesList() {
				Gdx.app.postRunnable(new MenuUIAnon915(this.outer));
			}

			@Override
			public void gamesListItem(final String gameName, final int openSlots, final int totalSlots) {
				Gdx.app.postRunnable(new MenuUIAnon914(this.outer, gameName, openSlots, totalSlots));
			}

			@Override
			public void endGamesList() {
				Gdx.app.postRunnable(new MenuUIAnon913(this.outer));
			}

			private NetMapDownloader netMapDownloader;

			@Override
			public void beginSendMap() {
				Gdx.app.postRunnable(new MenuUIAnon912(this.outer, currentNetGameMapLookup, netMapDownloader));
			}

			@Override
			public void sendMapData(final int sequenceNumber, final ByteBuffer data) {
				final ByteBuffer gdxThreadBuffer = ByteBuffer.allocate(data.remaining());
				gdxThreadBuffer.clear();
				gdxThreadBuffer.put(data);
				gdxThreadBuffer.flip();
				Gdx.app.postRunnable(new MenuUIAnon911(this.outer, gdxThreadBuffer, netMapDownloader, sequenceNumber));
			}

			@Override
			public void endSendMap(final int sequenceNumber) {
				Gdx.app.postRunnable(new MenuUIAnon910(this.outer, currentNetGameMapLookup, this.gamingNetworkConnection, lastJoinGameChecksum, netMapDownloader, sequenceNumber));
			}

			@Override
			public void gameLobbySlotSetPlayerType(final int slot, final LobbyPlayerType playerType) {
				Gdx.app.postRunnable(new MenuUIAnon909(this.outer, playerType, slot));
			}

			@Override
			public void gameLobbySlotSetPlayer(final int slot, final String userName) {
				Gdx.app.postRunnable(new MenuUIAnon908(this.outer, slot, userName));
			}

			@Override
			public void gameLobbySlotSetPlayerRace(final int slot, final int raceItemIndex) {
				Gdx.app.postRunnable(new MenuUIAnon907(this.outer, raceItemIndex, slot));
			}

			@Override
			public void gameLobbyStartGame(final byte[] hostIpAddressBytes, final short hostUdpPort,
					final int yourServerPlayerSlot) {
				Gdx.app.postRunnable(new MenuUIAnon906(this.outer, currentNetGameMapLookup, hostIpAddressBytes, hostUdpPort, yourServerPlayerSlot));
			}
		}
