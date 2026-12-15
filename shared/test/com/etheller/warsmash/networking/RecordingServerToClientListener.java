package com.etheller.warsmash.networking;
// 职责：记录对局服务器到客户端分发事件名与参数的具名测试监听器。
public class RecordingServerToClientListener implements ServerToClientListener {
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
	public void acceptJoin(final int playerIndex) {
		record("acceptJoin", Integer.toString(playerIndex));
	}

	@Override
	public void issueTargetOrder(final int playerIndex, final int unitHandleId, final int abilityHandleId,
			final int orderId, final int targetHandleId, final boolean queue) {
		record("issueTargetOrder", playerIndex + ":" + unitHandleId + ":" + abilityHandleId + ":" + orderId
				+ ":" + targetHandleId + ":" + queue);
	}

	@Override
	public void issuePointOrder(final int playerIndex, final int unitHandleId, final int abilityHandleId,
			final int orderId, final float x, final float y, final boolean queue) {
		record("issuePointOrder", playerIndex + ":" + unitHandleId + ":" + abilityHandleId + ":" + orderId
				+ ":" + x + ":" + y + ":" + queue);
	}

	@Override
	public void issueDropItemAtPointOrder(final int playerIndex, final int unitHandleId,
			final int abilityHandleId, final int orderId, final int targetHandleId, final float x,
			final float y, final boolean queue) {
		record("issueDropItemAtPointOrder", playerIndex + ":" + unitHandleId + ":" + abilityHandleId + ":"
				+ orderId + ":" + targetHandleId + ":" + x + ":" + y + ":" + queue);
	}

	@Override
	public void issueDropItemAtTargetOrder(final int playerIndex, final int unitHandleId,
			final int abilityHandleId, final int orderId, final int targetHandleId,
			final int targetHeroHandleId, final boolean queue) {
		record("issueDropItemAtTargetOrder", playerIndex + ":" + unitHandleId + ":" + abilityHandleId + ":"
				+ orderId + ":" + targetHandleId + ":" + targetHeroHandleId + ":" + queue);
	}

	@Override
	public void issueImmediateOrder(final int playerIndex, final int unitHandleId,
			final int abilityHandleId, final int orderId, final boolean queue) {
		record("issueImmediateOrder", playerIndex + ":" + unitHandleId + ":" + abilityHandleId + ":"
				+ orderId + ":" + queue);
	}

	@Override
	public void unitCancelTrainingItem(final int playerIndex, final int unitHandleId, final int cancelIndex) {
		record("unitCancelTrainingItem", playerIndex + ":" + unitHandleId + ":" + cancelIndex);
	}

	@Override
	public void issueGuiPlayerEvent(final int playerIndex, final int eventId) {
		record("issueGuiPlayerEvent", playerIndex + ":" + eventId);
	}

	@Override
	public void startGame() {
		record("startGame", "");
	}

	@Override
	public void finishedTurn(final int gameTurnTick) {
		record("finishedTurn", Integer.toString(gameTurnTick));
	}

	@Override
	public void heartbeat() {
		record("heartbeat", "");
	}
}
