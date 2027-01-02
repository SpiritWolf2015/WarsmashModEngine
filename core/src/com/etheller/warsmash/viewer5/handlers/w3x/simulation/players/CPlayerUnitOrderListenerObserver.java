package com.etheller.warsmash.viewer5.handlers.w3x.simulation.players;

/** 职责：观战/裁判位的空命令门，丢弃所有单位命令，避免与 AI 抢控制。 */
public class CPlayerUnitOrderListenerObserver implements CPlayerUnitOrderListener {

	@Override
	public void issueTargetOrder(final int unitHandleId, final int abilityHandleId, final int orderId,
			final int targetHandleId, final boolean queue) {
	}

	@Override
	public void issuePointOrder(final int unitHandleId, final int abilityHandleId, final int orderId, final float x,
			final float y, final boolean queue) {
	}

	@Override
	public void issueDropItemAtPointOrder(final int unitHandleId, final int abilityHandleId, final int orderId,
			final int targetHandleId, final float x, final float y, final boolean queue) {
	}

	@Override
	public void issueDropItemAtTargetOrder(final int unitHandleId, final int abilityHandleId, final int orderId,
			final int targetItemHandleId, final int targetHeroHandleId, final boolean queue) {
	}

	@Override
	public void issueImmediateOrder(final int unitHandleId, final int abilityHandleId, final int orderId,
			final boolean queue) {
	}

	@Override
	public void unitCancelTrainingItem(final int unitHandleId, final int cancelIndex) {
	}

	@Override
	public void issueGuiPlayerEvent(final int eventId) {
	}
}
