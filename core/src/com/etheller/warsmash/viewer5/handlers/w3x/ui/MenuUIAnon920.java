package com.etheller.warsmash.viewer5.handlers.w3x.ui;

import java.io.File;
import java.util.Locale;
import java.util.zip.CRC32C;

import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.parsers.w3x.War3Map;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.CurrentNetGameMapLookup;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.CurrentNetGameMapLookupFile;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.CurrentNetGameMapLookupPath;
import net.warsmash.uberserver.GamingNetworkConnection;

public class MenuUIAnon920 implements Runnable {
	private final MenuUI outer;
private final MenuUIAnon1103 listener;
private final long mapChecksum;
	private CurrentNetGameMapLookup currentNetGameMapLookup;
	private final DataSource dataSource;
	private final String gameName;
	private final GamingNetworkConnection gamingNetworkConnection;
	private final String mapDownloadDir;
	private final String mapName;

	public MenuUIAnon920(final MenuUI outer, final MenuUIAnon1103 listener, final long mapChecksum,
			final CurrentNetGameMapLookup currentNetGameMapLookup, final DataSource dataSource, final String gameName,
			final GamingNetworkConnection gamingNetworkConnection, final String mapDownloadDir, final String mapName) {
		this.outer = outer;
this.listener = listener;
this.mapChecksum = mapChecksum;
		this.currentNetGameMapLookup = currentNetGameMapLookup;
		this.dataSource = dataSource;
		this.gameName = gameName;
		this.gamingNetworkConnection = gamingNetworkConnection;
		this.mapDownloadDir = mapDownloadDir;
		this.mapName = mapName;
	}

					@Override
					public void run() {
						boolean host = false;
						if (this.listener.creatingGame) {
							host = true;
							this.listener.creatingGame = false;
							this.outer.battleNetUI.setJoinGamePreviewMapToHostedMap();
							this.currentNetGameMapLookup = new CurrentNetGameMapLookupPath(
									this.outer.battleNetUI.getLastHostedGamePath());
						} else {
							// 以非主机身份加入游戏
							final String mapNameLower = mapName.toLowerCase(Locale.US);
							if (!(mapNameLower.endsWith(".w3m") || mapNameLower.endsWith(".w3x")
									|| mapNameLower.endsWith(".wsm"))) {
								// 错误，不是地图文件
								MenuUI.LOGGER.error("ERROR!!! NOT A MAP FILE: " + this.mapName);
								this.gamingNetworkConnection
										.leaveGame(this.outer.battleNetUI.getGamingNetworkSessionToken());
								this.currentNetGameMapLookup = null;
							} else {
								final String mapNameOnly = mapName
										.substring(Math.max(this.mapName.lastIndexOf('/'), this.mapName.lastIndexOf('\\')) + 1);
								final String mapFileLookupName = mapDownloadDir + File.separator + mapNameOnly;
								File mapLookupFile = new File(mapFileLookupName);
								boolean hasMap = false;
								final CRC32C checksumCalculator = new CRC32C();
								War3Map map = null;
								int tildeIndex = 1;
								while (mapLookupFile.exists()) {
									try {
										map = War3MapViewer.beginLoadingMap(this.dataSource, mapLookupFile.getPath());
										final long localHDDMapChecksum = map.computeChecksum(checksumCalculator);
										if (localHDDMapChecksum == this.mapChecksum) {
											hasMap = true;
											break;
										}
									}
									catch (final Exception e) {
										MenuUI.LOGGER.catching(e);
									}
									final int dotIndex = mapFileLookupName.lastIndexOf('.');
									mapLookupFile = new File(mapFileLookupName.substring(0, dotIndex) + "~"
											+ tildeIndex++ + mapFileLookupName.substring(dotIndex));
								}
								this.currentNetGameMapLookup = new CurrentNetGameMapLookupFile(mapLookupFile);
								if (hasMap) {
									this.outer.battleNetUI.setJoinGamePreviewMap(mapLookupFile);
								} else {
									this.outer.battleNetUI.clearJoinGamePreviewMap(mapNameOnly);
									this.gamingNetworkConnection
											.requestMap(this.outer.battleNetUI.getGamingNetworkSessionToken());
								}

							}
						}

						// 拆分后的具名类各持副本，需把地图查找状态回写监听器供 beginSendMap 等回调使用
						this.listener.currentNetGameMapLookup = this.currentNetGameMapLookup;
						this.outer.battleNetUI.joinedGame(this.gameName, host);
						this.outer.battleNetUI.hideCurrentScreen();
						this.outer.playCurrentBattleNetGlueSpriteDeath();
						this.outer.menuState = MenuState.GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY;
					}
				}
