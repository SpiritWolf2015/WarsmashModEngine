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

public class WarsmashClientAnon1301 extends WarsmashClient.QueuedMessage {
	private final WarsmashClient outer;
	private final int eventId;
	private final CPlayerUnitOrderExecutor executor;

	public WarsmashClientAnon1301(final WarsmashClient outer, final int currentServerTurnInProgress, final int eventId, final CPlayerUnitOrderExecutor executor) {
		super(currentServerTurnInProgress);
		this.outer = outer;
		this.eventId = eventId;
		this.executor = executor;
	}

						@Override
						public void run() {
							this.executor.issueGuiPlayerEvent(this.eventId);
						}
					}
