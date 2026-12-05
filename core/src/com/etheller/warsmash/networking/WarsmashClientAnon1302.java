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

public class WarsmashClientAnon1302 extends WarsmashClient.QueuedMessage {
	private final WarsmashClient outer;
	private final int cancelIndex;
	private final CPlayerUnitOrderExecutor executor;
	private final int unitHandleId;

	public WarsmashClientAnon1302(final WarsmashClient outer, final int currentServerTurnInProgress, final int cancelIndex, final CPlayerUnitOrderExecutor executor, final int unitHandleId) {
		super(currentServerTurnInProgress);
		this.outer = outer;
		this.cancelIndex = cancelIndex;
		this.executor = executor;
		this.unitHandleId = unitHandleId;
	}

						@Override
						public void run() {
							this.executor.unitCancelTrainingItem(this.unitHandleId, this.cancelIndex);
						}
					}
