package com.etheller.warsmash.viewer5.handlers.w3x.simulation.players;

public class CPlayerUnitOrderListenerDelayingCancelTrainingItem implements Runnable {
	private final CPlayerUnitOrderListener delegate;
	private final int unitHandleId;
	private final int cancelIndex;

	public CPlayerUnitOrderListenerDelayingCancelTrainingItem(final CPlayerUnitOrderListener delegate, final int unitHandleId, final int cancelIndex) {
		this.delegate = delegate;
		this.unitHandleId = unitHandleId;
		this.cancelIndex = cancelIndex;
	}

	@Override
	public void run() {
		this.delegate.unitCancelTrainingItem(this.unitHandleId, this.cancelIndex);
	}
}
