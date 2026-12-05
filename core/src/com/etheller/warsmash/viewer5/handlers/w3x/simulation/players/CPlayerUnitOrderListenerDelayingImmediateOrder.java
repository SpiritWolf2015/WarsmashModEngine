package com.etheller.warsmash.viewer5.handlers.w3x.simulation.players;

public class CPlayerUnitOrderListenerDelayingImmediateOrder implements Runnable {
	private final CPlayerUnitOrderListener delegate;
	private final int unitHandleId;
	private final int abilityHandleId;
	private final int orderId;
	private final boolean queue;

	public CPlayerUnitOrderListenerDelayingImmediateOrder(final CPlayerUnitOrderListener delegate, final int unitHandleId, final int abilityHandleId, final int orderId, final boolean queue) {
		this.delegate = delegate;
		this.unitHandleId = unitHandleId;
		this.abilityHandleId = abilityHandleId;
		this.orderId = orderId;
		this.queue = queue;
	}

	@Override
	public void run() {
		this.delegate.issueImmediateOrder(this.unitHandleId, this.abilityHandleId, this.orderId, this.queue);
	}
}
