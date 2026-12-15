package com.etheller.warsmash.networking.uberserver;

import com.etheller.warsmash.networking.uberserver.users.PasswordResetListener;

import net.warsmash.uberserver.PasswordResetFailureReason;

// 职责：内存密码重置监听器，记录成功次数与失败原因供断言。
public class RecordingPasswordResetListener implements PasswordResetListener {
	private int resetOkCount;
	private int resetFailedCount;
	private PasswordResetFailureReason lastFailureReason;

	@Override
	public void resetOk() {
		this.resetOkCount++;
	}

	@Override
	public void resetFailed(final PasswordResetFailureReason reason) {
		this.resetFailedCount++;
		this.lastFailureReason = reason;
	}

	public int getResetOkCount() {
		return this.resetOkCount;
	}

	public int getResetFailedCount() {
		return this.resetFailedCount;
	}

	public PasswordResetFailureReason getLastFailureReason() {
		return this.lastFailureReason;
	}
}
