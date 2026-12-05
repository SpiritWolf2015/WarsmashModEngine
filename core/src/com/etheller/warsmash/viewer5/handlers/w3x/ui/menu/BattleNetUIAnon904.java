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
import com.etheller.warsmash.parsers.fdf.frames.ListBoxFrame.ListBoxSelelectionListener;
import com.etheller.warsmash.parsers.fdf.frames.ScrollBarFrame;
import com.etheller.warsmash.parsers.fdf.frames.ScrollBarFrame.ScrollBarChangeListener;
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

public class BattleNetUIAnon904 implements Runnable {
	private final BattleNetUI outer;
	private final BattleNetUIActionListener actionListener;
	private final EditBoxFrame customCreatePanelNameEditBox;
	private final GameUI rootFrame;
	private final Scene uiScene;
	private final Viewport uiViewport;

	public BattleNetUIAnon904(final BattleNetUI outer, final BattleNetUIActionListener actionListener, final EditBoxFrame customCreatePanelNameEditBox, final GameUI rootFrame, final Scene uiScene, final Viewport uiViewport) {
		this.outer = outer;
		this.actionListener = actionListener;
		this.customCreatePanelNameEditBox = customCreatePanelNameEditBox;
		this.rootFrame = rootFrame;
		this.uiScene = uiScene;
		this.uiViewport = uiViewport;
	}

			private final CRC32C mapChecksumCalculator = new CRC32C();

			@Override
			public void run() {
				if (this.outer.customCreateCurrentMapInfo == null) {
					this.actionListener.showError("NETERROR_NOMAPSELECTED");
					return;
				}
				final String gameName = customCreatePanelNameEditBox.getText();
				if ((gameName == null) || gameName.isEmpty()) {
					this.actionListener.showError("NETERROR_NOGAMENAMESPECIFIED");
					return;
				}
				boolean nonSpace = false;
				for (int i = 0; i < gameName.length(); i++) {
					if (gameName.charAt(i) != ' ') {
						nonSpace = true;
					}
				}
				if (!nonSpace) {
					this.actionListener.showError("NETERROR_EMPTYGAMENAMESPECIFIED");
					return;
				}
				final int speedSliderValue = this.outer.createGameSpeedSlider.getValue();

				LobbyGameSpeed gameSpeed;
				if ((speedSliderValue >= 0) && (speedSliderValue < LobbyGameSpeed.VALUES.length)) {
					gameSpeed = LobbyGameSpeed.VALUES[speedSliderValue];
				}
				else {
					this.actionListener.showError("NETERROR_DEFAULTERROR");
					return;
				}
				final HostedGameVisibility hostedGameVisibility = this.outer.publicGameRadio.isChecked()
						? HostedGameVisibility.PUBLIC
						: HostedGameVisibility.PRIVATE;
				Jass2.loadConfig(this.outer.customCreateCurrentMap, this.uiViewport, this.uiScene, this.rootFrame,
						this.outer.customCreateCurrentMapConfig, WarsmashConstants.JASS_FILE_LIST).config();
				int mapPlayerSlots = 0;
				for (int i = 0; (i < (WarsmashConstants.MAX_PLAYERS - 4))
						&& (mapPlayerSlots < this.outer.customCreateCurrentMapConfig.getPlayerCount()); i++) {
					if (this.outer.customCreateCurrentMapConfig.getPlayer(i)
							.getController() == CMapControl.USER) {
						mapPlayerSlots++;
					}
				}

				final long mapChecksum = this.outer.customCreateCurrentMap
						.computeChecksum(this.mapChecksumCalculator);

				String mapName = this.outer.customCreatePanelCurrentSelectedMapPath;
				mapName = mapName.substring(Math.max(mapName.lastIndexOf('/'), mapName.lastIndexOf('\\')) + 1);

				this.actionListener.createGame(gameName, mapName, mapPlayerSlots, gameSpeed, hostedGameVisibility,
						mapChecksum, this.outer.customCreateCurrentMap);
			}
		}
