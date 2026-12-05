package net.warsmash.uberserver;
import static net.warsmash.uberserver.GamingNetworkServerToClientListener.*;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import net.warsmash.nio.util.DisconnectListener;

	public class GamingNetworkServerToClientListenerProtocol2 {
public final GamingNetworkServerToClientListener outer;
	public GamingNetworkServerToClientListenerProtocol2(final GamingNetworkServerToClientListener outer) {
this.outer = outer;
}

		public static final int HANDSHAKE_ACCEPTED = 1;
		public static final int HANDSHAKE_DENIED = 2;
		public static final int ACCOUNT_CREATION_OK = 3;
		public static final int ACCOUNT_CREATION_FAILED = 4;
		public static final int LOGIN_OK = 5;
		public static final int LOGIN_FAILED = 6;
		public static final int JOINED_CHANNEL = 7;
		public static final int BAD_SESSION = 8;
		public static final int CHANNEL_MESSAGE = 9;
		public static final int CHANNEL_EMOTE = 10;
		public static final int BEGIN_GAMES_LIST = 11;
		public static final int GAMES_LIST_ITEM = 12;
		public static final int END_GAMES_LIST = 13;
		public static final int JOINED_GAME = 14;
		public static final int JOIN_GAME_FAILED = 15;
		public static final int GAME_CREATION_OK = 16;
		public static final int GAME_CREATION_FAILED = 17;
		public static final int CHANNEL_SERVER_MESSAGE = 18;
		public static final int BEGIN_SEND_MAP = 19;
		public static final int SEND_MAP_DATA = 20;
		public static final int END_SEND_MAP = 21;
		public static final int SERVER_ERROR_MESSAGE = 22;
		public static final int GAME_LOBBY_SET_PLAYER = 23;
		public static final int GAME_LOBBY_SET_PLAYER_TYPE = 24;
		public static final int GAME_LOBBY_SET_PLAYER_RACE = 25;
		public static final int GAME_LOBBY_START_GAME = 30;
	}
