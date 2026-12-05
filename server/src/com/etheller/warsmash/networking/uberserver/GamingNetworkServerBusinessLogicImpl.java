package com.etheller.warsmash.networking.uberserver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import com.etheller.warsmash.networking.WarsmashServer;
import com.etheller.warsmash.networking.uberserver.users.PasswordAuthentication;
import com.etheller.warsmash.networking.uberserver.users.User;
import com.etheller.warsmash.networking.uberserver.users.UserManager;

import net.warsmash.map.NetMapDownloader;
import net.warsmash.uberserver.*;

public class GamingNetworkServerBusinessLogicImpl {
	 static final Logger LOGGER = LogManager.getLogger(GamingNetworkServerBusinessLogicImpl.class);

	private final Set<AcceptedGameListKey> acceptedGames;
	private final UserManager userManager;
	private final String welcomeMessage;
	private final GamingNetworkServerTracker tracker;
	private final Map<Integer, SessionImpl> userIdToCurrentSession = new HashMap<>();
	private final Map<Long, SessionImpl> tokenToSession;
	private final Map<String, ChatChannel> nameLowerCaseToChannel = new HashMap<>();
	private final Map<String, HostedGame> nameLowerCaseToGame = new HashMap<>();
	private final Random random;

	public GamingNetworkServerBusinessLogicImpl(final Set<AcceptedGameListKey> acceptedGames,
			final UserManager userManager, final String welcomeMessage, GamingNetworkServerTracker tracker) {
		this.acceptedGames = acceptedGames;
		this.userManager = userManager;
		this.welcomeMessage = welcomeMessage;
		this.tracker = tracker;
		this.tokenToSession = new HashMap<>();
		this.random = new Random();
	}

	public void disconnected(GamingNetworkServerToClientWriter writer) {
		// TODO this is not efficient, and may make DDOS hit us badly
		SessionImpl sessionToKill = null;
		for (final SessionImpl session : this.tokenToSession.values()) {
			if (session.mostRecentConnectionContext == writer) {
				sessionToKill = session;
			}
		}
		if (sessionToKill != null) {
			killSession(sessionToKill);
			tracker.disconnectedSession(writer.getAddressString(), sessionToKill.getUser());
		}
	}

	public void handshake(final String gameId, final int version,
			final GamingNetworkClientConnectionContext connectionContext) {
		AcceptedGameListKey acceptedGameListKey = new AcceptedGameListKey(gameId, version);
		if (this.acceptedGames.contains(acceptedGameListKey)) {
			connectionContext.handshakeAccepted();
			tracker.handshakeAccepted(connectionContext.getAddressString(), acceptedGameListKey);
		}
		else {
			connectionContext.handshakeDenied(HandshakeDeniedReason.BAD_GAME_VERSION);
			tracker.handshakeDenied(connectionContext.getAddressString(), HandshakeDeniedReason.BAD_GAME_VERSION);
		}
	}

	public void createAccount(final String username, final char[] passwordHash,
			final GamingNetworkClientConnectionContext connectionContext) {
		final User user = this.userManager.createUser(username, passwordHash);
		if (user == null) {
			connectionContext.accountCreationFailed(AccountCreationFailureReason.USERNAME_ALREADY_EXISTS);
			tracker.accountCreationFailed(connectionContext.getAddressString(), username);
		}
		else {
			connectionContext.accountCreationOk();
			tracker.accountCreatedOk(connectionContext.getAddressString(), username);
		}
	}

	public void login(final String username, final char[] passwordHash,
			final GamingNetworkClientConnectionContext connectionContext) {
		final User user = this.userManager.getUserByName(username);
		if (user != null) {
			if (PasswordAuthentication.authenticate(passwordHash, user.getPasswordHash())) {
				final SessionImpl currentSession = this.userIdToCurrentSession.get(user.getId());
				if (currentSession != null) {
					killSession(currentSession);
				}
				final long timestamp = System.currentTimeMillis();
				final SessionImpl session = new SessionImpl(user, timestamp, this.random.nextLong(), connectionContext);
				this.tokenToSession.put(session.getToken(), session);
				this.userIdToCurrentSession.put(user.getId(), session);
				connectionContext.loginOk(session.getToken(), GamingNetworkServerBusinessLogicImpl.this.welcomeMessage);
				tracker.loginOk(connectionContext.getAddressString(), username);
			}
			else {
				connectionContext.loginFailed(LoginFailureReason.INVALID_CREDENTIALS);
				tracker.loginFailed(connectionContext.getAddressString(), LoginFailureReason.INVALID_CREDENTIALS);
			}
		}
		else {
			connectionContext.loginFailed(LoginFailureReason.UNKNOWN_USER);
			tracker.loginFailed(connectionContext.getAddressString(), LoginFailureReason.UNKNOWN_USER);
		}
	}

	private void killSession(final SessionImpl currentSession) {
		removeSessionFromCurrentChannel(currentSession);
		removeSessionFromCurrentGame(currentSession);
		this.tokenToSession.remove(currentSession.getToken());
		this.userIdToCurrentSession.remove(currentSession.getUser().getId());
		try {
			String addressString = currentSession.mostRecentConnectionContext.getAddressString();
			currentSession.mostRecentConnectionContext.disconnected();
			tracker.killedSession(addressString, currentSession.getUser());
		}
		catch (final Exception exc) {
			LOGGER.error("Exception while killing session for user: " + exc);
			LOGGER.catching(exc);
		}
	}

	public void joinChannel(final long sessionToken, final String channelName,
			final GamingNetworkClientConnectionContext connectionContext) {
		final SessionImpl session = getSession(sessionToken, connectionContext);
		if (session != null) {
			removeSessionFromCurrentChannel(session);

			final String channelKey = channelName.toLowerCase(Locale.US);
			ChatChannel chatChannel = this.nameLowerCaseToChannel.get(channelKey);
			if (chatChannel == null) {
				chatChannel = new ChatChannel(channelName);
				this.nameLowerCaseToChannel.put(channelKey, chatChannel);
			}
			chatChannel.addUser(session);
			session.currentChatChannel = channelKey;
			session.lastActiveChatChannel = chatChannel.channelName;
			connectionContext.joinedChannel(channelName);
			tracker.joinedChannel(connectionContext.getAddressString(), session.getUser(), channelName);
		}
		else {
			connectionContext.badSession();
			tracker.badSession(connectionContext.getAddressString());
		}
	}

	public void joinGame(final long sessionToken, final String gameName,
			final GamingNetworkClientConnectionContext connectionContext) {
		final SessionImpl session = getSession(sessionToken, connectionContext);
		if (session != null) {
			if (session.currentGameName != null) {
				connectionContext.joinGameFailed(JoinGameFailureReason.SESSION_ERROR);
				tracker.joinGameFailed(connectionContext.getAddressString(), session.getUser(), gameName, JoinGameFailureReason.SESSION_ERROR);
			}
			else {
				removeSessionFromCurrentChannel(session);

				final String gameKey = gameName.toLowerCase(Locale.US);
				final HostedGame game = this.nameLowerCaseToGame.get(gameKey);
				if (game == null) {
					connectionContext.joinGameFailed(JoinGameFailureReason.NO_SUCH_GAME);
					tracker.joinGameFailed(connectionContext.getAddressString(), session.getUser(), gameName, JoinGameFailureReason.NO_SUCH_GAME);
				}
				else {
					if (game.getUsedSlots() >= game.totalSlots) {
						connectionContext.joinGameFailed(JoinGameFailureReason.GAME_FULL);
						tracker.joinGameFailed(connectionContext.getAddressString(), session.getUser(), gameName, JoinGameFailureReason.GAME_FULL);
					}
					else {
						game.addUser(session);
						session.currentGameName = gameKey;
						connectionContext.joinedGame(gameName, game.mapName, game.mapChecksum);
						game.sendServerMessage(session.getUser().getUsername(), ChannelServerMessageType.JOIN_GAME);
						game.resendLobby(connectionContext);
						tracker.joinedGame(connectionContext.getAddressString(), session.getUser(), gameName);
					}
				}
			}
		}
		else {
			connectionContext.badSession();
			tracker.badSession(connectionContext.getAddressString());
		}
	}

	public void leaveGame(long sessionToken, GamingNetworkServerToClientWriter connectionContext) {
		final SessionImpl session = getSession(sessionToken, connectionContext);
		if (session != null) {
			removeSessionFromCurrentGame(session);
			sendSessionToDefaultChannel(sessionToken, connectionContext, session);
			tracker.leftGame(connectionContext.getAddressString(), session.getUser());
		}
		else {
			connectionContext.badSession();
			tracker.badSession(connectionContext.getAddressString());
		}
	}

	public void uploadMapData(long sessionToken, int sequenceNumber, ByteBuffer data,
			GamingNetworkServerToClientWriter connectionContext) {
		final SessionImpl session = getSession(sessionToken, connectionContext);
		if (session != null) {
			if (session.currentGameName == null) {
				connectionContext.serverErrorMessage(ServerErrorMessageType.ERROR_HANDLING_REQUEST);
				tracker.updateMapFailedNoGame(connectionContext.getAddressString(), session.getUser());
			}
			else {
				final HostedGame hostedGame = this.nameLowerCaseToGame.get(session.currentGameName);
				hostedGame.writeMap(sessionToken, sequenceNumber, data);
				tracker.writeMap(connectionContext.getAddressString(), session.getUser());
			}
		}
		else {
			connectionContext.badSession();
			tracker.badSession(connectionContext.getAddressString());
		}
	}

	public void mapDone(long sessionToken, int sequenceNumber, GamingNetworkServerToClientWriter connectionContext) {
		final SessionImpl session = getSession(sessionToken, connectionContext);
		if (session != null) {
			if (session.currentGameName == null) {
				connectionContext.serverErrorMessage(ServerErrorMessageType.ERROR_HANDLING_REQUEST);
				tracker.mapDoneFailedNoGame(connectionContext.getAddressString(), session.getUser());
			}
			else {
				final HostedGame hostedGame = this.nameLowerCaseToGame.get(session.currentGameName);
				if (!hostedGame.mapDone(sessionToken, sequenceNumber)) {
					closeGame(session.currentGameName, hostedGame);
					connectionContext.serverErrorMessage(ServerErrorMessageType.UPLOAD_MAP_FAILED);
					tracker.uploadMapFailed(connectionContext.getAddressString(), session.getUser());
				}
				else {
					hostedGame.sendMapToAwaitingUsers();
					tracker.uploadMapSucceeded(connectionContext.getAddressString(), session.getUser());
				}
			}
		}
		else {
			connectionContext.badSession();
			tracker.badSession(connectionContext.getAddressString());
		}
	}

	public void requestMap(long sessionToken, GamingNetworkServerToClientWriter connectionContext) {
		final SessionImpl session = getSession(sessionToken, connectionContext);
		if (session != null) {
			if (session.currentGameName == null) {
				connectionContext.serverErrorMessage(ServerErrorMessageType.ERROR_HANDLING_REQUEST);
				tracker.requestMapFailedNoGame(connectionContext.getAddressString(), session.getUser());
			}
			else {
				final HostedGame hostedGame = this.nameLowerCaseToGame.get(session.currentGameName);
				if (hostedGame.isMapFullyLoaded()) {
					// easy case: send map
					LOGGER.error(session.getUser().getUsername() + " - sending map");
					hostedGame.sendMap(connectionContext);
					hostedGame.resendLobby(connectionContext);
					tracker.sentMap(connectionContext.getAddressString(), session.getUser());
				}
				else {
					LOGGER.error(
							session.getUser().getUsername() + " - waiting for map because server wasn't ready");
					hostedGame.addPlayerAwaitingMap(session);
					tracker.subscribedForMap(connectionContext.getAddressString(), session.getUser());
				}
			}
		}
		else {
			connectionContext.badSession();
			tracker.badSession(connectionContext.getAddressString());
		}
	}

	private void sendSessionToDefaultChannel(SessionImpl session) {
		sendSessionToDefaultChannel(session.getToken(), session.mostRecentConnectionContext, session);
	}

	private void sendSessionToDefaultChannel(long sessionToken, GamingNetworkClientConnectionContext connectionContext,
			final SessionImpl session) {
		if (session.lastActiveChatChannel != null) {
			joinChannel(sessionToken, session.lastActiveChatChannel, connectionContext);
		}
		else {
			// TODO maybe some other message here to let client know to return to
			// the welcome screen?? Should we just let them handle both of these cases?
			joinChannel(sessionToken, "Default Channel", connectionContext);
		}
	}

	public void createGame(long sessionToken, String gameName, String mapName, int totalSlots, LobbyGameSpeed gameSpeed,
			HostedGameVisibility visibility, long mapChecksum, GamingNetworkServerToClientWriter connectionContext) {
		final SessionImpl session = getSession(sessionToken, connectionContext);
		if (session != null) {

			final String gameKey = gameName.toLowerCase(Locale.US);
			HostedGame game = this.nameLowerCaseToGame.get(gameKey);
			if (game != null) {
				connectionContext.gameCreationFailed(GameCreationFailureReason.GAME_NAME_ALREADY_USED);
				tracker.gameCreationFailed(connectionContext.getAddressString(), session.getUser(), GameCreationFailureReason.GAME_NAME_ALREADY_USED);
			}
			else {
				removeSessionFromCurrentChannel(session);
				game = new HostedGame(session.getUser(), gameName, mapName, totalSlots, gameSpeed, visibility,
						mapChecksum);
				this.nameLowerCaseToGame.put(gameKey, game);
				connectionContext.gameCreationOk();
				game.addUser(session);
				session.currentGameName = gameKey;
				connectionContext.joinedGame(gameName, game.mapName, game.mapChecksum);
				game.sendServerMessage(session.getUser().getUsername(), ChannelServerMessageType.JOIN_GAME);
				game.resendLobby(connectionContext);
				tracker.createdGame(connectionContext.getAddressString(), session.getUser(), gameName, mapName, totalSlots, gameSpeed, visibility, mapChecksum);
			}
		}
		else {
			connectionContext.badSession();
			tracker.badSession(connectionContext.getAddressString());
		}
	}

	public void gameLobbySetPlayerSlot(long sessionToken, int slot, LobbyPlayerType lobbyPlayerType,
			GamingNetworkServerToClientWriter connectionContext) {
		final SessionImpl session = getSession(sessionToken, connectionContext);
		if (session != null) {
			if (session.currentGameName != null) {
				final String channelKey = session.currentGameName.toLowerCase(Locale.US);
				final HostedGame game = this.nameLowerCaseToGame.get(channelKey);
				if (game != null) {
					if (game.hostUser == session.getUser()) {
						game.setPlayerSlotType(slot, lobbyPlayerType);
						tracker.gameLobbySetPlayerSlotType(connectionContext.getAddressString(), session.getUser(), slot, lobbyPlayerType);
					}
					else {
						connectionContext.serverErrorMessage(ServerErrorMessageType.ERROR_HANDLING_REQUEST);
						tracker.gameLobbySetPlayerSlotTypeFailed(connectionContext.getAddressString(), session.getUser(), slot, lobbyPlayerType, LobbyActionFailureReason.NOT_HOST);
					}
				}
				else {
					connectionContext.serverErrorMessage(ServerErrorMessageType.ERROR_HANDLING_REQUEST);
					tracker.gameLobbySetPlayerSlotTypeFailed(connectionContext.getAddressString(), session.getUser(), slot, lobbyPlayerType, LobbyActionFailureReason.NO_GAME);
				}
			}
			else {
				connectionContext.serverErrorMessage(ServerErrorMessageType.ERROR_HANDLING_REQUEST);
				tracker.gameLobbySetPlayerSlotTypeFailed(connectionContext.getAddressString(), session.getUser(), slot, lobbyPlayerType, LobbyActionFailureReason.NO_SESSION_GAME);
			}
		}
		else {
			connectionContext.badSession();
			tracker.badSession(connectionContext.getAddressString());
		}
	}

	public void gameLobbySetPlayerRace(long sessionToken, int slot, int raceItemIndex,
			GamingNetworkServerToClientWriter connectionContext) {
		final SessionImpl session = getSession(sessionToken, connectionContext);
		if (session != null) {
			if (session.currentGameName != null) {
				final String channelKey = session.currentGameName.toLowerCase(Locale.US);
				final HostedGame game = this.nameLowerCaseToGame.get(channelKey);
				if (game != null) {
					if (game.canSetRace(session, slot)) {
						game.setPlayerRace(slot, raceItemIndex);
						tracker.gameLobbySetPlayerRace(connectionContext.getAddressString(), session.getUser(), slot, raceItemIndex);
					}
					else {
						connectionContext.serverErrorMessage(ServerErrorMessageType.ERROR_HANDLING_REQUEST);
						tracker.gameLobbySetPlayerRaceFailed(connectionContext.getAddressString(), session.getUser(), slot, raceItemIndex, LobbyActionFailureReason.NOT_HOST_OR_SLOT);
					}
				}
				else {
					connectionContext.serverErrorMessage(ServerErrorMessageType.ERROR_HANDLING_REQUEST);
					tracker.gameLobbySetPlayerRaceFailed(connectionContext.getAddressString(), session.getUser(), slot, raceItemIndex, LobbyActionFailureReason.NO_GAME);
				}
			}
			else {
				connectionContext.serverErrorMessage(ServerErrorMessageType.ERROR_HANDLING_REQUEST);
				tracker.gameLobbySetPlayerRaceFailed(connectionContext.getAddressString(), session.getUser(), slot, raceItemIndex, LobbyActionFailureReason.NO_SESSION_GAME);
			}
		}
		else {
			connectionContext.badSession();
			tracker.badSession(connectionContext.getAddressString());
		}
	}

	public void gameLobbyStartGame(long sessionToken, GamingNetworkServerToClientWriter connectionContext) {
		final SessionImpl session = getSession(sessionToken, connectionContext);
		if (session != null) {
			if (session.currentGameName != null) {
				final String channelKey = session.currentGameName.toLowerCase(Locale.US);
				final HostedGame game = this.nameLowerCaseToGame.get(channelKey);
				if (game != null) {
					if (game.getHostUser() == session.getUser()) {
						game.onStartGame();
						tracker.gameLobbyStartGame(connectionContext.getAddressString(), session.getUser(), channelKey);
					}
					else {
						connectionContext.serverErrorMessage(ServerErrorMessageType.ERROR_HANDLING_REQUEST);
						tracker.gameLobbyStartGameFailed(connectionContext.getAddressString(), session.getUser(), channelKey, LobbyActionFailureReason.NOT_HOST);
					}
				}
				else {
					connectionContext.serverErrorMessage(ServerErrorMessageType.ERROR_HANDLING_REQUEST);
					tracker.gameLobbyStartGameFailed(connectionContext.getAddressString(), session.getUser(), channelKey, LobbyActionFailureReason.NO_GAME);
				}
			}
			else {
				connectionContext.serverErrorMessage(ServerErrorMessageType.ERROR_HANDLING_REQUEST);
				tracker.gameLobbyStartGameFailed(connectionContext.getAddressString(), session.getUser(), null, LobbyActionFailureReason.NO_SESSION_GAME);
			}
		}
		else {
			connectionContext.badSession();
			tracker.badSession(connectionContext.getAddressString());
		}
	}

	private void removeSessionFromCurrentChannel(final SessionImpl session) {
		final String previousChatChannel = session.currentChatChannel;
		if (previousChatChannel != null) {
			final String previousChannelKey = previousChatChannel.toLowerCase(Locale.US);
			final ChatChannel previousChannel = this.nameLowerCaseToChannel.get(previousChannelKey);
			previousChannel.removeUser(session);
			if (previousChannel.isEmpty()) {
				this.nameLowerCaseToChannel.remove(previousChannelKey);
			}
			session.currentChatChannel = null;
		}
	}

	private void removeSessionFromCurrentGame(final SessionImpl session) {
		final String previousGameName = session.currentGameName;
		if (previousGameName != null) {
			final String previousGameKey = previousGameName.toLowerCase(Locale.US);
			final HostedGame previousGame = this.nameLowerCaseToGame.get(previousGameKey);
			previousGame.removeUser(session);
			session.currentGameName = null;
			if (previousGame.isEmpty()) {
				this.nameLowerCaseToGame.remove(previousGameKey);
			}
			else if (session.getUser() == previousGame.getHostUser()) {
				// host leaves the game, but it is not empty.
				closeGame(previousGameKey, previousGame);

			}
			else {
				previousGame.sendServerMessage(session.getUser().getUsername(), ChannelServerMessageType.LEAVE_GAME);
			}
		}
	}

	private void closeGame(final String previousGameKey, final HostedGame previousGame) {
		// 1.) notify clients that they were booted from game
		for (final SessionImpl nonHostUserSession : previousGame.userSessionSlots) {
			if (nonHostUserSession != null) {
				nonHostUserSession.currentGameName = null;
				sendSessionToDefaultChannel(nonHostUserSession);
			}
		}
		// 2.) close down the game
		this.nameLowerCaseToGame.remove(previousGameKey);
		previousGame.onCloseGame();
	}

	public void chatMessage(final long sessionToken, final String text,
			final GamingNetworkClientConnectionContext connectionContext) {
		final SessionImpl session = getSession(sessionToken, connectionContext);
		if (session != null) {
			if (session.currentChatChannel != null) {
				final String channelKey = session.currentChatChannel.toLowerCase(Locale.US);
				final ChatChannel chatChannel = this.nameLowerCaseToChannel.get(channelKey);
				if (chatChannel != null) {
					chatChannel.sendMessage(session.getUser().getUsername(), text);
					tracker.channelChatMessage(connectionContext.getAddressString(), session.getUser(), channelKey, text);
				}
			}
			else if (session.currentGameName != null) {
				final String channelKey = session.currentGameName.toLowerCase(Locale.US);
				final HostedGame chatChannel = this.nameLowerCaseToGame.get(channelKey);
				if (chatChannel != null) {
					chatChannel.sendMessage(session.getUser().getUsername(), text);
					tracker.gameLobbyChatMessage(connectionContext.getAddressString(), session.getUser(), channelKey, text);
				}
			}
			else {
				connectionContext.serverErrorMessage(ServerErrorMessageType.ERROR_HANDLING_REQUEST);
				tracker.chatMessageFailed(connectionContext.getAddressString(), session.getUser(), text);
			}
		}
		else {
			connectionContext.badSession();
			tracker.badSession(connectionContext.getAddressString());
		}
	}

	public void emoteMessage(final long sessionToken, final String text,
			final GamingNetworkClientConnectionContext connectionContext) {
		final SessionImpl session = getSession(sessionToken, connectionContext);
		if (session != null) {
			if (session.currentChatChannel != null) {
				final String channelKey = session.currentChatChannel.toLowerCase(Locale.US);
				final ChatChannel chatChannel = this.nameLowerCaseToChannel.get(channelKey);
				if (chatChannel != null) {
					chatChannel.sendEmote(session.getUser().getUsername(), text);
					tracker.channelEmoteMessage(connectionContext.getAddressString(), session.getUser(), channelKey, text);
				}
			}
			else if (session.currentGameName != null) {
				final String channelKey = session.currentGameName.toLowerCase(Locale.US);
				final HostedGame chatChannel = this.nameLowerCaseToGame.get(channelKey);
				if (chatChannel != null) {
					chatChannel.sendEmote(session.getUser().getUsername(), text);
					tracker.gameLobbyEmoteMessage(connectionContext.getAddressString(), session.getUser(), channelKey, text);
				}
			}
			else {
				connectionContext.serverErrorMessage(ServerErrorMessageType.ERROR_HANDLING_REQUEST);
				tracker.emoteMessageFailed(connectionContext.getAddressString(), session.getUser(), text);
			}
		}
		else {
			connectionContext.badSession();
			tracker.badSession(connectionContext.getAddressString());
		}
	}

	public void queryGamesList(final long sessionToken, final GamingNetworkClientConnectionContext connectionContext) {
		final SessionImpl session = getSession(sessionToken, connectionContext);
		if (session != null) {
			// TODO this code paradigm is stupid and gives the client an incentive to modify
			// their client to request this as frequently as possible. That is stupid, and
			// the client should instead send us some form of subscribe message after which
			// we would send them a throttled feed. However, the setup for the throttled
			// feed felt like it would be a waste of time so in the interest of development
			// time, for now I am doing a basic request/reply that allows the client to ask
			// us for the games list whenever they want.
			connectionContext.beginGamesList();
			for (final Map.Entry<String, HostedGame> nameAndGame : this.nameLowerCaseToGame.entrySet()) {
				final HostedGame game = nameAndGame.getValue();
				if (game.visibility == HostedGameVisibility.PUBLIC) {
					connectionContext.gamesListItem(game.getGameName(), game.getUsedSlots(), game.getTotalSlots());
				}
			}
			connectionContext.endGamesList();
			tracker.queriedGamesList(connectionContext.getAddressString(), session.getUser());
		}
		else {
			connectionContext.badSession();
			tracker.badSession(connectionContext.getAddressString());
		}
	}

	public void queryGameInfo(final long sessionToken, final GamingNetworkServerToClientWriter connectionContext) {
		final SessionImpl session = getSession(sessionToken, connectionContext);
		if (session != null) {
			// TODO
		}
		else {
			connectionContext.badSession();
			tracker.badSession(connectionContext.getAddressString());
		}
	}

	private SessionImpl getSession(final long token,
			final GamingNetworkClientConnectionContext mostRecentConnectionContext) {
		final SessionImpl session = this.tokenToSession.get(token);
		if (session != null) {
			if (session.getLastActiveTime() < (System.currentTimeMillis() - (60 * 60 * 1000))) {
				killSession(session);
				return null;
			}
			else {
				session.notifyUsed(mostRecentConnectionContext);
				return session;
			}
		}
		return null;
	}








	
	 static InetAddress getLocalHost() throws SocketException {
	    Enumeration<NetworkInterface> n = NetworkInterface.getNetworkInterfaces();
	    InetAddress somePublicAddress = null;
	    for (; n.hasMoreElements();)
	    {
	        NetworkInterface e = n.nextElement();

	        if(!e.isLoopback() && e.isUp()) {
	        	Enumeration<InetAddress> a = e.getInetAddresses();
	        	for (; a.hasMoreElements();)
	        	{
	        		InetAddress addr = a.nextElement();
	        		somePublicAddress = addr;
	        	}
	        }
	    }
	    return somePublicAddress;
	}

}
