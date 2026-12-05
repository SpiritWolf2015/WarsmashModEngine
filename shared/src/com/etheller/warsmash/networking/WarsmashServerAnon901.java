package com.etheller.warsmash.networking;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import net.warsmash.networking.udp.OrderedUdpServer;
import net.warsmash.uberserver.GamingNetwork;

public class WarsmashServerAnon901 implements Runnable {
	private final WarsmashServer outer;
	private final int eventId;
	private final int playerIndex;

	public WarsmashServerAnon901(final WarsmashServer outer, final int eventId, final int playerIndex) {
		this.outer = outer;
		this.eventId = eventId;
		this.playerIndex = playerIndex;
	}

			@Override
			public void run() {
				this.outer.writer.issueGuiPlayerEvent(this.playerIndex, this.eventId);
				this.outer.writer.send();
			}
		}
