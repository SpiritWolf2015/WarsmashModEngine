package com.etheller.warsmash.networking;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.IntIntMap;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerUnitOrderExecutor;
import net.warsmash.networking.udp.OrderedUdpClient;

public class WarsmashClientAnon1505 implements Runnable {
	private final WarsmashClient outer;
	private final int abilityHandleId;
	private final CPlayerUnitOrderExecutor executor;
	private final int orderId;
	private final boolean queue;
	private final int targetHandleId;
	private final int unitHandleId;
	private final float x;
	private final float y;

	public WarsmashClientAnon1505(final WarsmashClient outer, final int abilityHandleId, final CPlayerUnitOrderExecutor executor, final int orderId, final boolean queue, final int targetHandleId, final int unitHandleId, final float x, final float y) {
		this.outer = outer;
		this.abilityHandleId = abilityHandleId;
		this.executor = executor;
		this.orderId = orderId;
		this.queue = queue;
		this.targetHandleId = targetHandleId;
		this.unitHandleId = unitHandleId;
		this.x = x;
		this.y = y;
	}

			@Override
			public void run() {
				final int currentServerTurnInProgress = this.outer.latestCompletedTurn + 1;
				if (currentServerTurnInProgress > this.outer.latestLocallyRequestedTurn) {
					this.outer.queuedMessages.add(new WarsmashClientAnon1305(this.outer, currentServerTurnInProgress, this.abilityHandleId, this.executor, this.orderId, this.queue, this.targetHandleId, this.unitHandleId, this.x, this.y));
				}
				else if (currentServerTurnInProgress == this.outer.latestLocallyRequestedTurn) {
					this.executor.issueDropItemAtPointOrder(this.unitHandleId, this.abilityHandleId, this.orderId, this.targetHandleId, this.x, this.y,
							this.queue);
				}
				else {
					WarsmashClient.LOGGER.error("Turn tick system mismatch: " + currentServerTurnInProgress + " < "
							+ this.outer.latestLocallyRequestedTurn);
				}
			}
		}
