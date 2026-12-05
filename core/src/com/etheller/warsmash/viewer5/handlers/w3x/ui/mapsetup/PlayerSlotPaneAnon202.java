package com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup;

import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.datamodel.MenuItem;
import com.etheller.warsmash.parsers.fdf.frames.BackdropFrame;
import com.etheller.warsmash.parsers.fdf.frames.GlueButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.GlueTextButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.MenuFrame;
import com.etheller.warsmash.parsers.fdf.frames.MenuFrameMenuClickListener;
import com.etheller.warsmash.parsers.fdf.frames.PopupMenuFrame;
import com.etheller.warsmash.parsers.fdf.frames.SimpleFrame;
import com.etheller.warsmash.parsers.fdf.frames.StringFrame;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.mdx.ReplaceableIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai.AIDifficulty;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CMapControl;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRaceManagerEntry;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRacePreference;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CPlayerSlotState;
import net.warsmash.uberserver.LobbyPlayerType;

public class PlayerSlotPaneAnon202 implements MenuFrameMenuClickListener {
	private final PlayerSlotPane outer;

	public PlayerSlotPaneAnon202(final PlayerSlotPane outer) {
		this.outer = outer;
	}

	@Override
	public void onClick(final int button, final int menuItemIndex) {
								{
					final Object _sw129 = menuItemIndex;
						if ((((Number) _sw129).intValue() == 0)) {

												// open
												this.outer.playerSlotPaneListener.setPlayerSlot(this.outer.index,
														LobbyPlayerType.OPEN);


						}
						else if ((((Number) _sw129).intValue() == 1)) {

												// close
												this.outer.playerSlotPaneListener.setPlayerSlot(this.outer.index,
														LobbyPlayerType.CLOSED);


						}
						else if ((((Number) _sw129).intValue() == 2)) {

												this.outer.playerSlotPaneListener.setPlayerSlot(this.outer.index,
														LobbyPlayerType.COMPUTER_NEWBIE);


						}
						else if ((((Number) _sw129).intValue() == 3)) {

												this.outer.playerSlotPaneListener.setPlayerSlot(this.outer.index,
														LobbyPlayerType.COMPUTER_NORMAL);


						}
						else if ((((Number) _sw129).intValue() == 4)) {

												this.outer.playerSlotPaneListener.setPlayerSlot(this.outer.index,
														LobbyPlayerType.COMPUTER_INSANE);


						}
				}
				}
}
