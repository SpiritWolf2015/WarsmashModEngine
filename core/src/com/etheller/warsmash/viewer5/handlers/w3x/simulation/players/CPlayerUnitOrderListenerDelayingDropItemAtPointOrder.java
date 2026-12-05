package com.etheller.warsmash.viewer5.handlers.w3x.simulation.players;

public class CPlayerUnitOrderListenerDelayingDropItemAtPointOrder implements Runnable {
	private final CPlayerUnitOrderListener delegate;
	private final int unitHandleId;
	private final int abilityHandleId;
	private final int orderId;
	private final int targetHandleId;
	private final float x;
	private final float y;
	private final boolean queue;

	public CPlayerUnitOrderListenerDelayingDropItemAtPointOrder(final CPlayerUnitOrderListener delegate, final int unitHandleId, final int abilityHandleId, final int orderId, final int targetHandleId, final float x, final float y, final boolean queue) {
		this.delegate = delegate;
		this.unitHandleId = unitHandleId;
		this.abilityHandleId = abilityHandleId;
		this.orderId = orderId;
		this.targetHandleId = targetHandleId;
		this.x = x;
		this.y = y;
		this.queue = queue;
	}

	@Override
	public void run() {
		this.delegate.issueDropItemAtPointOrder(this.unitHandleId, this.abilityHandleId, this.orderId, this.targetHandleId,
				this.x, this.y, this.queue);
	}
}
