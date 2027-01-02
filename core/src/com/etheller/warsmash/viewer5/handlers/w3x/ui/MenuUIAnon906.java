package com.etheller.warsmash.viewer5.handlers.w3x.ui;

import com.badlogic.gdx.utils.IntIntMap;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.CurrentNetGameMapLookup;

public class MenuUIAnon906 implements Runnable {
	private final MenuUI outer;
	private final CurrentNetGameMapLookup currentNetGameMapLookup;
	private final byte[] hostIpAddressBytes;
	private final short hostUdpPort;
	private final int yourServerPlayerSlot;
	private final boolean observer;

	public MenuUIAnon906(final MenuUI outer, final CurrentNetGameMapLookup currentNetGameMapLookup,
			final byte[] hostIpAddressBytes, final short hostUdpPort, final int yourServerPlayerSlot,
			final boolean observer) {
		this.observer = observer;
		this.outer = outer;
		this.currentNetGameMapLookup = currentNetGameMapLookup;
		this.hostIpAddressBytes = hostIpAddressBytes;
		this.hostUdpPort = hostUdpPort;
		this.yourServerPlayerSlot = yourServerPlayerSlot;
	}

					@Override
					public void run() {
						this.outer.campaignMenu.setVisible(false);
						this.outer.campaignBackButton.setVisible(false);
						this.outer.missionSelectFrame.setVisible(false);
						this.outer.campaignSelectFrame.setVisible(false);
						this.outer.campaignWarcraftIIILogo.setVisible(false);
						this.outer.campaignRootMenuUI.setVisible(false);
						this.outer.currentMissionSelectMenuUI.setVisible(false);
						this.outer.skirmish.setVisible(false);
						this.outer.battleNetUI.hideCurrentScreen();
						this.outer.playCurrentBattleNetGlueSpriteDeath();
						this.outer.beginGameInformation = new BeginGameInformation();
								this.outer.beginGameInformation.observer = this.observer;
						this.outer.beginGameInformation.gameMapLookup = this.currentNetGameMapLookup;
						this.outer.beginGameInformation.sessionToken = this.outer.battleNetUI
								.getGamingNetworkSessionToken();
						this.outer.beginGameInformation.hostInetAddress = this.hostIpAddressBytes;
						this.outer.beginGameInformation.hostUdpPort = this.hostUdpPort & 0xFFFF;
						final IntIntMap gameChatroomServerSlotToMapSlot = this.outer.battleNetUI
								.getGameChatroomServerSlotToMapSlot();
						this.outer.beginGameInformation.serverSlotToMapSlot = gameChatroomServerSlotToMapSlot;
						this.outer.beginGameInformation.mapSlotToServerSlot = this.outer.battleNetUI
								.getGameChatroomMapSlotToServerSlot();
						this.outer.beginGameInformation.localPlayerIndex = gameChatroomServerSlotToMapSlot
								.get(this.yourServerPlayerSlot, -1);
						this.outer.currentMapConfig = this.outer.battleNetUI.getGameChatroomMapConfig();
						this.outer.menuState = MenuState.GOING_TO_MAP;
					}
				}
