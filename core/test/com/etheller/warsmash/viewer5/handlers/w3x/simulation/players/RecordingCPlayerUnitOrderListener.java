package com.etheller.warsmash.viewer5.handlers.w3x.simulation.players;

import java.util.ArrayList;
import java.util.List;

/** 职责：为延迟订单监听器装配记录每次下发方法名与参数的具名记录器。 */
public class RecordingCPlayerUnitOrderListener implements CPlayerUnitOrderListener {

	private final List<String> calls = new ArrayList<>();

	public List<String> getCalls() {
		return this.calls;
	}

	@Override
	public void issueTargetOrder(final int unitHandleId, final int abilityHandleId, final int orderId,
			final int targetHandleId, final boolean queue) {
		this.calls.add("target:" + unitHandleId + "," + abilityHandleId + "," + orderId + ","
				+ targetHandleId + "," + queue);
	}

	@Override
	public void issuePointOrder(final int unitHandleId, final int abilityHandleId, final int orderId,
			final float x, final float y, final boolean queue) {
		this.calls.add("point:" + unitHandleId + "," + abilityHandleId + "," + orderId + "," + x + ","
				+ y + "," + queue);
	}

	@Override
	public void issueDropItemAtPointOrder(final int unitHandleId, final int abilityHandleId, final int orderId,
			final int targetHandleId, final float x, final float y, final boolean queue) {
		this.calls.add("dropPoint:" + unitHandleId + "," + abilityHandleId + "," + orderId + ","
				+ targetHandleId + "," + x + "," + y + "," + queue);
	}

	@Override
	public void issueDropItemAtTargetOrder(final int unitHandleId, final int abilityHandleId,
			final int orderId, final int targetItemHandleId, final int targetHeroHandleId,
			final boolean queue) {
		this.calls.add("dropTarget:" + unitHandleId + "," + abilityHandleId + "," + orderId + ","
				+ targetItemHandleId + "," + targetHeroHandleId + "," + queue);
	}

	@Override
	public void issueImmediateOrder(final int unitHandleId, final int abilityHandleId, final int orderId,
			final boolean queue) {
		this.calls.add("immediate:" + unitHandleId + "," + abilityHandleId + "," + orderId + ","
				+ queue);
	}

	@Override
	public void unitCancelTrainingItem(final int unitHandleId, final int cancelIndex) {
		this.calls.add("cancel:" + unitHandleId + "," + cancelIndex);
	}

	@Override
	public void issueGuiPlayerEvent(final int eventId) {
		this.calls.add("gui:" + eventId);
	}
}
