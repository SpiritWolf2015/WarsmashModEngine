package com.etheller.warsmash.networking.uberserver;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.networking.uberserver.users.PasswordAuthentication;
import com.etheller.warsmash.networking.uberserver.users.PasswordResetListener;
import com.etheller.warsmash.networking.uberserver.users.User;
import com.etheller.warsmash.networking.uberserver.users.UserImpl;
import com.etheller.warsmash.networking.uberserver.users.UserManager;

import net.warsmash.uberserver.PasswordResetFailureReason;

// 职责：内存用户管理器，记录创建、重置与变更通知次数，避免 users.db 文件副作用。
public class RecordingUserManager implements UserManager {
	private final List<UserImpl> users = new ArrayList<>();
	private final PasswordAuthentication passwordAuthentication = new PasswordAuthentication(1);
	private int updateCount;
	private int createCallCount;
	private int resetCallCount;
	private String lastResetUsername;

	@Override
	public User getUserByName(final String username) {
		for (int index = 0; index < this.users.size(); index++) {
			final UserImpl user = this.users.get(index);
			if (user.getUsername().equals(username)) {
				return user;
			}
		}
		return null;
	}

	@Override
	public UserImpl createUser(final String username, final char[] password) {
		this.createCallCount++;
		if (getUserByName(username) != null) {
			return null;
		}
		final int id = this.users.size() + 1;
		final String hash = this.passwordAuthentication.hash(password);
		final UserImpl user = new UserImpl(username, hash, id, "user-hash-" + id, this);
		this.users.add(user);
		return user;
	}

	@Override
	public void passwordReset(final String username, final char[] password, final char[] newPassword,
			final PasswordResetListener listener) {
		this.resetCallCount++;
		this.lastResetUsername = username;
		final UserImpl user = (UserImpl) getUserByName(username);
		if (user == null) {
			listener.resetFailed(PasswordResetFailureReason.UNKNOWN_USER);
			return;
		}
		if (PasswordAuthentication.authenticate(password, user.getPasswordHash())) {
			user.setPasswordHash(this.passwordAuthentication.hash(newPassword));
			listener.resetOk();
		} else {
			listener.resetFailed(PasswordResetFailureReason.INVALID_CREDENTIALS);
		}
	}

	@Override
	public void notifyUsersUpdated() {
		this.updateCount++;
	}

	public int getUpdateCount() {
		return this.updateCount;
	}

	public int getCreateCallCount() {
		return this.createCallCount;
	}

	public int getResetCallCount() {
		return this.resetCallCount;
	}

	public String getLastResetUsername() {
		return this.lastResetUsername;
	}

	public int getUserCount() {
		return this.users.size();
	}
}
