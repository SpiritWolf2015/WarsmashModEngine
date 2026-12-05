package com.etheller.warsmash.viewer5.handlers.w3x.ui.menu;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32C;
import com.badlogic.gdx.utils.IntIntMap;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.frames.BackdropFrame;
import com.etheller.warsmash.parsers.fdf.frames.CheckBoxFrame;
import com.etheller.warsmash.parsers.fdf.frames.EditBoxFrame;
import com.etheller.warsmash.parsers.fdf.frames.GlueButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.GlueTextButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.ListBoxFrame;
import com.etheller.warsmash.parsers.fdf.frames.ListBoxFrameListBoxSelelectionListener;
import com.etheller.warsmash.parsers.fdf.frames.ScrollBarFrame;
import com.etheller.warsmash.parsers.fdf.frames.ScrollBarFrameScrollBarChangeListener;
import com.etheller.warsmash.parsers.fdf.frames.SimpleFrame;
import com.etheller.warsmash.parsers.fdf.frames.SpriteFrame;
import com.etheller.warsmash.parsers.fdf.frames.StringFrame;
import com.etheller.warsmash.parsers.fdf.frames.TextAreaFrame;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;
import com.etheller.warsmash.parsers.jass.Jass2;
import com.etheller.warsmash.parsers.w3x.War3Map;
import com.etheller.warsmash.parsers.w3x.objectdata.Warcraft3MapObjectData;
import com.etheller.warsmash.parsers.w3x.w3i.War3MapW3i;
import com.etheller.warsmash.parsers.w3x.w3i.War3MapW3iFlags;
import com.etheller.warsmash.units.custom.WTS;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.Scene;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai.AIDifficulty;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.CBasePlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.War3MapConfig;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CMapControl;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRace;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRacePreference;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CPlayerSlotState;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.MapInfoPane;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.MapListContainer;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.PlayerSlotPaneListener;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.TeamSetupPane;
import net.warsmash.uberserver.ChannelServerMessageType;
import net.warsmash.uberserver.HostedGameVisibility;
import net.warsmash.uberserver.LobbyGameSpeed;
import net.warsmash.uberserver.LobbyPlayerType;

public class BattleNetUIAnon702 implements ListBoxFrameListBoxSelelectionListener {
	private final BattleNetUI outer;
	private final BattleNetUIActionListener actionListener;
	private final DataSource dataSource;
	private final GameUI rootFrame;
	private final Viewport uiViewport;

	public BattleNetUIAnon702(final BattleNetUI outer, final BattleNetUIActionListener actionListener, final DataSource dataSource, final GameUI rootFrame, final Viewport uiViewport) {
		this.outer = outer;
		this.actionListener = actionListener;
		this.dataSource = dataSource;
		this.rootFrame = rootFrame;
		this.uiViewport = uiViewport;
	}

			String prevSelectedItem = "";

			@Override
			public void onSelectionChanged(final int newSelectedIndex, final String newSelectedItem) {
				if (newSelectedItem != null) {
					if (newSelectedItem.compareTo(this.prevSelectedItem) == 0) {
						return;
					}
					this.prevSelectedItem = newSelectedItem;

					this.outer.customCreateCurrentMapConfig = null;
					this.outer.customCreateCurrentMapInfo = null;

					this.outer.customCreatePanelCurrentSelectedMapPath = newSelectedItem;

					try {
						final War3Map map = War3MapViewer.beginLoadingMap(dataSource, newSelectedItem);

						final War3MapW3i mapInfo = map.readMapInformation();
						final WTS wtsFile = Warcraft3MapObjectData.loadWTS(map);
						this.rootFrame.setMapStrings(wtsFile);
						final War3MapConfig war3MapConfig = new War3MapConfig(WarsmashConstants.MAX_PLAYERS);
						for (int i = 0; (i < WarsmashConstants.MAX_PLAYERS) && (i < mapInfo.getPlayers().size()); i++) {
							final CBasePlayer player = war3MapConfig.getPlayer(i);
							player.setName(this.rootFrame.getTrigStr(mapInfo.getPlayers().get(i).getName()));
						}
						war3MapConfig.setMapName(this.rootFrame.getTrigStr(mapInfo.getName()));
						war3MapConfig.setMapDescription(this.rootFrame.getTrigStr(mapInfo.getDescription()));
						this.outer.customCreateMapInfoPane.setMap(this.rootFrame, this.uiViewport, map, mapInfo,
								war3MapConfig);
						this.outer.customCreateCurrentMapConfig = war3MapConfig;
						this.outer.customCreateCurrentMapInfo = mapInfo;
						this.outer.customCreateCurrentMap = map;
					}
					catch (final Exception exc) {
						BattleNetUI.LOGGER.catching(exc);
						this.actionListener.showError("NETERROR_MAPLOADERROR");
					}
				}
				else {
					this.outer.customCreatePanelCurrentSelectedMapPath = null;
				}
			}
		}
