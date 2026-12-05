package com.etheller.warsmash.viewer5.handlers.w3x.simulation.players;

public class CPlayerUnitOrderListenerDelayingTargetOrder implements Runnable {
	private final CPlayerUnitOrderListener delegate;
	private final int unitHandleId;
	private final int abilityHandleId;
	private final int orderId;
	private final int targetHandleId;
	private final boolean queue;

	public CPlayerUnitOrderListenerDelayingTargetOrder(final CPlayerUnitOrderListener delegate, final int unitHandleId, final int abilityHandleId, final int orderId, final int targetHandleId, final boolean queue) {
		this.delegate = delegate;
		this.unitHandleId = unitHandleId;
		this.abilityHandleId = abilityHandleId;
		this.orderId = orderId;
		this.targetHandleId = targetHandleId;
		this.queue = queue;
	}

	@Override
	public void run() {
		this.delegate.issueTargetOrder(this.unitHandleId, this.abilityHandleId, this.orderId, this.targetHandleId, this.queue);
	}
}
