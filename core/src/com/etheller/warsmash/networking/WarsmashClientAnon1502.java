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

public class WarsmashClientAnon1502 implements Runnable {
	private final WarsmashClient outer;
	private final int cancelIndex;
	private final CPlayerUnitOrderExecutor executor;
	private final int unitHandleId;

	public WarsmashClientAnon1502(final WarsmashClient outer, final int cancelIndex, final CPlayerUnitOrderExecutor executor, final int unitHandleId) {
		this.outer = outer;
		this.cancelIndex = cancelIndex;
		this.executor = executor;
		this.unitHandleId = unitHandleId;
	}

			@Override
			public void run() {
				final int currentServerTurnInProgress = this.outer.latestCompletedTurn + 1;
				if (currentServerTurnInProgress > this.outer.latestLocallyRequestedTurn) {
					this.outer.queuedMessages.add(new WarsmashClientAnon1302(this.outer, currentServerTurnInProgress, this.cancelIndex, this.executor, this.unitHandleId));
				}
				else if (currentServerTurnInProgress == this.outer.latestLocallyRequestedTurn) {
					this.executor.unitCancelTrainingItem(this.unitHandleId, this.cancelIndex);
				}
				else {
					WarsmashClient.LOGGER.error("Turn tick system mismatch: " + currentServerTurnInProgress + " < "
							+ this.outer.latestLocallyRequestedTurn);
				}
			}
		}
