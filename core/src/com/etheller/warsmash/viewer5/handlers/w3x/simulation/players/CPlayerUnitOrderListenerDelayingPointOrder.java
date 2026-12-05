package com.etheller.warsmash.viewer5.handlers.w3x.simulation.players;

public class CPlayerUnitOrderListenerDelayingPointOrder implements Runnable {
	private final CPlayerUnitOrderListener delegate;
	private final int unitHandleId;
	private final int abilityHandleId;
	private final int orderId;
	private final float x;
	private final float y;
	private final boolean queue;

	public CPlayerUnitOrderListenerDelayingPointOrder(final CPlayerUnitOrderListener delegate, final int unitHandleId, final int abilityHandleId, final int orderId, final float x, final float y, final boolean queue) {
		this.delegate = delegate;
		this.unitHandleId = unitHandleId;
		this.abilityHandleId = abilityHandleId;
		this.orderId = orderId;
		this.x = x;
		this.y = y;
		this.queue = queue;
	}

	@Override
	public void run() {
		this.delegate.issuePointOrder(this.unitHandleId, this.abilityHandleId, this.orderId, this.x, this.y, this.queue);
	}
}
