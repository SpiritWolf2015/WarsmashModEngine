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

public class WarsmashServerAnon902 implements Runnable {
	private final WarsmashServer outer;
	private final int cancelIndex;
	private final int playerIndex;
	private final int unitHandleId;

	public WarsmashServerAnon902(final WarsmashServer outer, final int cancelIndex, final int playerIndex, final int unitHandleId) {
		this.outer = outer;
		this.cancelIndex = cancelIndex;
		this.playerIndex = playerIndex;
		this.unitHandleId = unitHandleId;
	}

			@Override
			public void run() {
				this.outer.writer.unitCancelTrainingItem(this.playerIndex, this.unitHandleId, this.cancelIndex);
				this.outer.writer.send();
			}
		}
