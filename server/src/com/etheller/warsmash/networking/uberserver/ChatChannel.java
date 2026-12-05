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

	public  final class ChatChannel {
		final String channelName;
		final List<SessionImpl> userSessions = new ArrayList<>();

		public ChatChannel(final String channelName) {
			this.channelName = channelName;
		}

		public void removeUser(final SessionImpl session) {
			this.userSessions.remove(session);
		}

		public void addUser(final SessionImpl session) {
			this.userSessions.add(session);
		}

		public boolean isEmpty() {
			return this.userSessions.isEmpty();
		}

		public void sendMessage(final String sourceUserName, final String message) {
			for (final SessionImpl session : this.userSessions) {
				try {
					session.mostRecentConnectionContext.channelMessage(sourceUserName, message);
				}
				catch (final Exception exc) {
					LOGGER.catching(exc);
				}
			}
		}

		public void sendEmote(final String sourceUserName, final String message) {
			for (final SessionImpl session : this.userSessions) {
				try {
					session.mostRecentConnectionContext.channelEmote(sourceUserName, message);
				}
				catch (final Exception exc) {
					LOGGER.catching(exc);
				}
			}
		}
	}
