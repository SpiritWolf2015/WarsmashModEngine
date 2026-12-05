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

public class WarsmashServerAnon905 implements Runnable {
	private final WarsmashServer outer;
	private final int abilityHandleId;
	private final int orderId;
	private final int playerIndex;
	private final boolean queue;
	private final int targetHandleId;
	private final int unitHandleId;
	private final float x;
	private final float y;

	public WarsmashServerAnon905(final WarsmashServer outer, final int abilityHandleId, final int orderId, final int playerIndex, final boolean queue, final int targetHandleId, final int unitHandleId, final float x, final float y) {
		this.outer = outer;
		this.abilityHandleId = abilityHandleId;
		this.orderId = orderId;
		this.playerIndex = playerIndex;
		this.queue = queue;
		this.targetHandleId = targetHandleId;
		this.unitHandleId = unitHandleId;
		this.x = x;
		this.y = y;
	}

			@Override
			public void run() {
				this.outer.writer.issueDropItemAtPointOrder(this.playerIndex, this.unitHandleId, this.abilityHandleId,
						this.orderId, this.targetHandleId, this.x, this.y, this.queue);
				this.outer.writer.send();
			}
		}
