package net.warsmash.nio.util;
// 职责：记录回调与断连通知调用次数的具名测试实现。
public class RecordingCallback implements Callback, DisconnectListener {
	private int callCount;
	private int disconnectCount;

	@Override
	public void call() {
		this.callCount++;
	}

	@Override
	public void disconnected() {
		this.disconnectCount++;
	}

	public int getCallCount() {
		return this.callCount;
	}

	public int getDisconnectCount() {
		return this.disconnectCount;
	}
}
