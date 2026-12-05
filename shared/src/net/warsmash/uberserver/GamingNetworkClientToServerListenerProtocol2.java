package net.warsmash.uberserver;
import static net.warsmash.uberserver.GamingNetworkClientToServerListener.*;
import java.nio.ByteBuffer;
import net.warsmash.nio.util.DisconnectListener;

	public class GamingNetworkClientToServerListenerProtocol2 {
public final GamingNetworkClientToServerListener outer;
	public GamingNetworkClientToServerListenerProtocol2(final GamingNetworkClientToServerListener outer) {
this.outer = outer;
}

		public static final int HANDSHAKE = 1;
		public static final int CREATE_ACCOUNT = 2;
		public static final int LOGIN = 3;
		public static final int JOIN_CHANNEL = 4;
		public static final int CHAT_MESSAGE = 5;
		public static final int EMOTE_MESSAGE = 6;
		public static final int QUERY_GAMES_LIST = 7;
		public static final int QUERY_GAME_INFO = 8;
		public static final int JOIN_GAME = 9;
		public static final int CREATE_GAME = 10;
		public static final int LEAVE_GAME = 11;
		public static final int UPLOAD_MAP_DATA = 12;
		public static final int UPLOAD_MAP_DATA_DONE = 13;
		public static final int REQUEST_MAP = 14;
		public static final int GAME_LOBBY_SET_PLAYER_SLOT = 15;
		public static final int GAME_LOBBY_SET_PLAYER_RACE = 16;
		public static final int GAME_LOBBY_START_GAME = 21;
	}
