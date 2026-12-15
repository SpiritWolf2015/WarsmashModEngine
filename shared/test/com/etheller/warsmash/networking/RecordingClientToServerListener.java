package com.etheller.warsmash.networking;
// 职责：记录对局客户端到服务器分发事件名与参数的具名测试监听器。
import java.net.SocketAddress;

public class RecordingClientToServerListener implements ClientToServerListener {
	private int eventCount;
	private String lastEventName;
	private String lastDetail;

	private void record(final String eventName, final String detail) {
		this.eventCount++;
		this.lastEventName = eventName;
		this.lastDetail = detail;
	}

	public int getEventCount() {
		return this.eventCount;
	}

	public String getLastEventName() {
		return this.lastEventName;
	}

	public String getLastDetail() {
		return this.lastDetail;
	}

	@Override
	public void joinGame(final SocketAddress sourceAddress, final long sessionToken) {
		record("joinGame", sourceAddress + ":" + sessionToken);
	}

	@Override
	public void issueTargetOrder(final SocketAddress sourceAddress, final long sessionToken,
			final int unitHandleId, final int abilityHandleId, final int orderId,
			final int targetHandleId, final boolean queue) {
		record("issueTargetOrder", sourceAddress + ":" + sessionToken + ":" + unitHandleId + ":"
				+ abilityHandleId + ":" + orderId + ":" + targetHandleId + ":" + queue);
	}

	@Override
	public void issuePointOrder(final SocketAddress sourceAddress, final long sessionToken,
			final int unitHandleId, final int abilityHandleId, final int orderId,
			final float x, final float y, final boolean queue) {
		record("issuePointOrder", sourceAddress + ":" + sessionToken + ":" + unitHandleId + ":"
				+ abilityHandleId + ":" + orderId + ":" + x + ":" + y + ":" + queue);
	}

	@Override
	public void issueDropItemAtPointOrder(final SocketAddress sourceAddress, final long sessionToken,
			final int unitHandleId, final int abilityHandleId, final int orderId,
			final int targetHandleId, final float x, final float y, final boolean queue) {
		record("issueDropItemAtPointOrder", sourceAddress + ":" + sessionToken + ":" + unitHandleId + ":"
				+ abilityHandleId + ":" + orderId + ":" + targetHandleId + ":" + x + ":" + y + ":"
				+ queue);
	}

	@Override
	public void issueDropItemAtTargetOrder(final SocketAddress sourceAddress, final long sessionToken,
			final int unitHandleId, final int abilityHandleId, final int orderId,
			final int targetHandleId, final int targetHeroHandleId, final boolean queue) {
		record("issueDropItemAtTargetOrder", sourceAddress + ":" + sessionToken + ":" + unitHandleId + ":"
				+ abilityHandleId + ":" + orderId + ":" + targetHandleId + ":" + targetHeroHandleId
				+ ":" + queue);
	}

	@Override
	public void issueImmediateOrder(final SocketAddress sourceAddress, final long sessionToken,
			final int unitHandleId, final int abilityHandleId, final int orderId, final boolean queue) {
		record("issueImmediateOrder", sourceAddress + ":" + sessionToken + ":" + unitHandleId + ":"
				+ abilityHandleId + ":" + orderId + ":" + queue);
	}

	@Override
	public void unitCancelTrainingItem(final SocketAddress sourceAddress, final long sessionToken,
			final int unitHandleId, final int cancelIndex) {
		record("unitCancelTrainingItem", sourceAddress + ":" + sessionToken + ":" + unitHandleId + ":"
				+ cancelIndex);
	}

	@Override
	public void issueGuiPlayerEvent(final SocketAddress sourceAddress, final long sessionToken,
			final int eventId) {
		record("issueGuiPlayerEvent", sourceAddress + ":" + sessionToken + ":" + eventId);
	}

	@Override
	public void finishedTurn(final SocketAddress sourceAddress, final long sessionToken,
			final int gameTurnTick) {
		record("finishedTurn", sourceAddress + ":" + sessionToken + ":" + gameTurnTick);
	}

	@Override
	public void framesSkipped(final long sessionToken, final int nFramesSkipped) {
		record("framesSkipped", sessionToken + ":" + nFramesSkipped);
	}
}
