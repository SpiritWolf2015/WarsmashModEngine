package com.etheller.warsmash.viewer5.handlers.w3x.ui;

/** 职责：把裁判位席位广播回交到渲染线程的大厅界面。 */
public class MenuUIObserverSeatRunnable implements Runnable {
	private final MenuUI outer;
	private final int slot;
	private final String userName;

	public MenuUIObserverSeatRunnable(final MenuUI outer, final int slot, final String userName) {
		this.outer = outer;
		this.slot = slot;
		this.userName = userName;
	}

	@Override
	public void run() {
		MenuUI.LOGGER.error("gameLobbySetObserver " + this.slot + " " + this.userName);
		this.outer.battleNetUI.gameLobbySlotSetObserver(this.slot, this.userName);
	}
}
