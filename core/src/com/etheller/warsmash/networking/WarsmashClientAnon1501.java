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

public class WarsmashClientAnon1501 implements Runnable {
	private final WarsmashClient outer;
	private final int eventId;
	private final CPlayerUnitOrderExecutor executor;

	public WarsmashClientAnon1501(final WarsmashClient outer, final int eventId, final CPlayerUnitOrderExecutor executor) {
		this.outer = outer;
		this.eventId = eventId;
		this.executor = executor;
	}

			@Override
			public void run() {
				final int currentServerTurnInProgress = this.outer.latestCompletedTurn + 1;
				if (currentServerTurnInProgress > this.outer.latestLocallyRequestedTurn) {
					this.outer.queuedMessages.add(new WarsmashClientAnon1301(this.outer, currentServerTurnInProgress, this.eventId, this.executor));
				}
				else if (currentServerTurnInProgress == this.outer.latestLocallyRequestedTurn) {
					this.executor.issueGuiPlayerEvent(this.eventId);
				}
				else {
					WarsmashClient.LOGGER.error("Turn tick system mismatch: " + currentServerTurnInProgress + " < "
							+ this.outer.latestLocallyRequestedTurn);
				}
			}
		}
