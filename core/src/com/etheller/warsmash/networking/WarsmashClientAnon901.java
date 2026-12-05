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

public class WarsmashClientAnon901 implements Runnable {
	private final WarsmashClient outer;
	private final int gameTurnTick;

	public WarsmashClientAnon901(final WarsmashClient outer, final int gameTurnTick) {
		this.outer = outer;
		this.gameTurnTick = gameTurnTick;
	}

			@Override
			public void run() {
				this.outer.latestCompletedTurn = this.gameTurnTick;
			}
		}
