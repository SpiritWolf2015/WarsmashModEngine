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

public class WarsmashServerAnon907 implements Runnable {
	private final WarsmashServer outer;
	private final int abilityHandleId;
	private final int orderId;
	private final int playerIndex;
	private final boolean queue;
	private final int targetHandleId;
	private final int unitHandleId;

	public WarsmashServerAnon907(final WarsmashServer outer, final int abilityHandleId, final int orderId, final int playerIndex, final boolean queue, final int targetHandleId, final int unitHandleId) {
		this.outer = outer;
		this.abilityHandleId = abilityHandleId;
		this.orderId = orderId;
		this.playerIndex = playerIndex;
		this.queue = queue;
		this.targetHandleId = targetHandleId;
		this.unitHandleId = unitHandleId;
	}

			@Override
			public void run() {
				this.outer.writer.issueTargetOrder(this.playerIndex, this.unitHandleId, this.abilityHandleId, this.orderId,
						this.targetHandleId, this.queue);
				this.outer.writer.send();
			}
		}
