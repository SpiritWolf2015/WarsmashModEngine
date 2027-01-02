package com.etheller.warsmash.viewer5.handlers.w3x.ui;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;

import com.etheller.warsmash.WarsmashGdxMapScreen;
import com.etheller.warsmash.WarsmashGdxMenuScreen;
import com.etheller.warsmash.networking.WarsmashClient;
import com.etheller.warsmash.networking.WarsmashClientSendingOrderListener;
import com.etheller.warsmash.networking.WarsmashClientWriter;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerUnitOrderExecutor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerUnitOrderListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerUnitOrderListenerDelaying;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerUnitOrderListenerObserver;
import org.apache.logging.log4j.Logger;

public class MenuUIUpdatePart1 {
	public Logger LOGGER;
	public CPlayerUnitOrderListener uiOrderListener;
	public int localPlayerIndex;
	public WarsmashClient warsmashClient;
	public final MenuUI outer;
	public MenuUIUpdatePart1(final MenuUI outer, final Logger LOGGER) {
		this.outer = outer;
		this.localPlayerIndex = this.outer.beginGameInformation.localPlayerIndex;

		this.LOGGER = LOGGER;

	}

	public void run() {
								if (this.outer.beginGameInformation.hostInetAddress != null) {

									try {
										final InetAddress byAddress = InetAddress
												.getByAddress(this.outer.beginGameInformation.hostInetAddress);
										LOGGER.error("Connecting to address: " + byAddress);
										warsmashClient = new WarsmashClient(byAddress,
												this.outer.beginGameInformation.hostUdpPort, this.outer.loadingMap.viewer,
												this.outer.beginGameInformation.sessionToken,
												this.outer.beginGameInformation.serverSlotToMapSlot);
									}
									catch (final UnknownHostException e) {
										throw new RuntimeException(e);
									}
									catch (final IOException e) {
										throw new RuntimeException(e);
									}
									final WarsmashClientWriter warsmashClientWriter = warsmashClient.getWriter();
									warsmashClientWriter.joinGame();
									warsmashClientWriter.send();
									uiOrderListener = new WarsmashClientSendingOrderListener(warsmashClientWriter);
								} else {
									final War3MapViewer mapViewer = this.outer.loadingMap.viewer;
									final CPlayerUnitOrderListenerDelaying delayingListener;
									if (this.outer.beginGameInformation.observer) {
										delayingListener = new CPlayerUnitOrderListenerDelaying(new CPlayerUnitOrderListenerObserver());
									} else {
										final CPlayerUnitOrderExecutor executor = new CPlayerUnitOrderExecutor(
												this.outer.loadingMap.viewer.simulation, localPlayerIndex);
										delayingListener = new CPlayerUnitOrderListenerDelaying(executor);
									}
									uiOrderListener = delayingListener;
									warsmashClient = null;
									mapViewer.setGameTurnManager(new MenuUIGameTurnManager(this.outer, delayingListener));
								}

								// 待办：不要对菜单屏幕做强制转换
								this.outer.screenManager.setScreen(new WarsmashGdxMapScreen(this.outer.loadingMap.viewer,
										this.outer.screenManager, (WarsmashGdxMenuScreen) this.outer.menuScreen, uiOrderListener));
								this.outer.loadingMap = null;
								this.outer.beginGameInformation = null;

								this.outer.loadingBar.setVisible(false);
								this.outer.loadingFrame.setVisible(false);
								this.outer.loadingBackground.setVisible(false);
	}
}
