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

public class WarsmashClientAnon1307 extends WarsmashClient.QueuedMessage {
	private final WarsmashClient outer;
	private final int abilityHandleId;
	private final CPlayerUnitOrderExecutor executor;
	private final int orderId;
	private final boolean queue;
	private final int targetHandleId;
	private final int unitHandleId;

	public WarsmashClientAnon1307(final WarsmashClient outer, final int currentServerTurnInProgress, final int abilityHandleId, final CPlayerUnitOrderExecutor executor, final int orderId, final boolean queue, final int targetHandleId, final int unitHandleId) {
		super(currentServerTurnInProgress);
		this.outer = outer;
		this.abilityHandleId = abilityHandleId;
		this.executor = executor;
		this.orderId = orderId;
		this.queue = queue;
		this.targetHandleId = targetHandleId;
		this.unitHandleId = unitHandleId;
	}

						@Override
						public void run() {
							this.executor.issueTargetOrder(this.unitHandleId, this.abilityHandleId, this.orderId, this.targetHandleId, this.queue);
						}
					}
