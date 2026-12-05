package com.etheller.warsmash.networking.uberserver;
import static com.etheller.warsmash.networking.uberserver.GamingNetworkServerBusinessLogicImpl.*;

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

	public  final class SessionImpl {
		final User user;
		final long timestamp;
		final long secretKey;
		long lastActiveTime;
		String lastActiveChatChannel;
		String currentChatChannel;
		String currentGameName;
		GamingNetworkClientConnectionContext mostRecentConnectionContext;

		public SessionImpl(final User user, final long timestamp, final long secretKey,
				final GamingNetworkClientConnectionContext connectionContext) {
			this.user = user;
			this.timestamp = timestamp;
			this.secretKey = secretKey;
			this.lastActiveTime = timestamp;
			this.mostRecentConnectionContext = connectionContext;
		}

		public void notifyUsed(final GamingNetworkClientConnectionContext mostRecentConnectionContext) {
			this.lastActiveTime = System.currentTimeMillis();
			this.mostRecentConnectionContext = mostRecentConnectionContext;
		}

		public long getLastActiveTime() {
			return this.lastActiveTime;
		}

		public User getUser() {
			return this.user;
		}

		public long getTimestamp() {
			return this.timestamp;
		}

		public long getToken() {
			final int nameCode = this.user.getUsername().hashCode();
			return (this.timestamp & 0xFFFFFFFF)
					| (((this.secretKey << 32) + ((long) nameCode << 32)) & 0xFFFFFFFF00000000L);
		}
	}
