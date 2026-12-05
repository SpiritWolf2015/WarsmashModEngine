package com.etheller.warsmash.viewer5.handlers.w3x.simulation.players;

public class CPlayerUnitOrderListenerDelayingGuiPlayerEvent implements Runnable {
	private final CPlayerUnitOrderListener delegate;
	private final int eventId;

	public CPlayerUnitOrderListenerDelayingGuiPlayerEvent(final CPlayerUnitOrderListener delegate, final int eventId) {
		this.delegate = delegate;
		this.eventId = eventId;
	}

	@Override
	public void run() {
		this.delegate.issueGuiPlayerEvent(this.eventId);
	}
}
