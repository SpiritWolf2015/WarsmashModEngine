package com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup;

import com.etheller.warsmash.parsers.fdf.frames.MenuFrameMenuClickListener;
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


						} else if ((((Number) _sw129).intValue() == 1)) {

												// close
												this.outer.playerSlotPaneListener.setPlayerSlot(this.outer.index,
														LobbyPlayerType.CLOSED);


						} else if ((((Number) _sw129).intValue() == 2)) {

												this.outer.playerSlotPaneListener.setPlayerSlot(this.outer.index,
														LobbyPlayerType.COMPUTER_NEWBIE);


						} else if ((((Number) _sw129).intValue() == 3)) {

												this.outer.playerSlotPaneListener.setPlayerSlot(this.outer.index,
														LobbyPlayerType.COMPUTER_NORMAL);


						} else if ((((Number) _sw129).intValue() == 4)) {

												this.outer.playerSlotPaneListener.setPlayerSlot(this.outer.index,
														LobbyPlayerType.COMPUTER_INSANE);


						} else if ((((Number) _sw129).intValue() == 5)) {

												this.outer.playerSlotPaneListener.setPlayerSlot(this.outer.index,
														LobbyPlayerType.OBSERVER);


						}
				}
				}
}
