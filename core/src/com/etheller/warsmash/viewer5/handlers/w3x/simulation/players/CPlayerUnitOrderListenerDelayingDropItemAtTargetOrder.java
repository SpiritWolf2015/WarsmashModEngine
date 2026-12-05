package com.etheller.warsmash.viewer5.handlers.w3x.simulation.players;

public class CPlayerUnitOrderListenerDelayingDropItemAtTargetOrder implements Runnable {
	private final CPlayerUnitOrderListener delegate;
	private final int unitHandleId;
	private final int abilityHandleId;
	private final int orderId;
	private final int targetItemHandleId;
	private final int targetHeroHandleId;
	private final boolean queue;

	public CPlayerUnitOrderListenerDelayingDropItemAtTargetOrder(final CPlayerUnitOrderListener delegate, final int unitHandleId, final int abilityHandleId, final int orderId, final int targetItemHandleId, final int targetHeroHandleId, final boolean queue) {
		this.delegate = delegate;
		this.unitHandleId = unitHandleId;
		this.abilityHandleId = abilityHandleId;
		this.orderId = orderId;
		this.targetItemHandleId = targetItemHandleId;
		this.targetHeroHandleId = targetHeroHandleId;
		this.queue = queue;
	}

	@Override
	public void run() {
		this.delegate.issueDropItemAtTargetOrder(this.unitHandleId, this.abilityHandleId, this.orderId,
				this.targetItemHandleId, this.targetHeroHandleId, this.queue);
	}
}
