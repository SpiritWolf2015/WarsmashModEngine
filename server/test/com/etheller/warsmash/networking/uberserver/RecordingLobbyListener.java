package com.etheller.warsmash.networking.uberserver;
// 职责：记录大厅回调与会话令牌的测试监听器。

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import net.warsmash.uberserver.GamingNetworkServerToClientListenerAdapter;

public class RecordingLobbyListener extends GamingNetworkServerToClientListenerAdapter {
	private final CountDownLatch handshake = new CountDownLatch(1);
	private final CountDownLatch accountDone = new CountDownLatch(1);
	private final CountDownLatch login = new CountDownLatch(1);
	private final CountDownLatch joined = new CountDownLatch(1);
	private final CountDownLatch startGame = new CountDownLatch(1);
	private final AtomicLong sessionToken = new AtomicLong();
	private final AtomicInteger startGameSlot = new AtomicInteger(Integer.MIN_VALUE);
	private final AtomicBoolean startGameObserver = new AtomicBoolean();

	@Override
	public void handshakeAccepted() {
		this.handshake.countDown();
	}

	@Override
	public void accountCreationOk() {
		this.accountDone.countDown();
	}

	@Override
	public void accountCreationFailed(final net.warsmash.uberserver.AccountCreationFailureReason reason) {
		this.accountDone.countDown();
	}

	@Override
	public void loginOk(final long token, final String welcomeMessage) {
		this.sessionToken.set(token);
		this.login.countDown();
	}

	@Override
	public void joinedGame(final String gameName, final String mapName, final long mapChecksum) {
		this.joined.countDown();
	}

	@Override
	public void gameLobbyStartGame(final byte[] hostIpAddressBytes, final short hostUdpPort,
			final int yourServerPlayerSlot, final boolean observer) {
		this.startGameSlot.set(yourServerPlayerSlot);
		this.startGameObserver.set(observer);
		this.startGame.countDown();
	}

	public boolean awaitHandshake() {
		return await(this.handshake);
	}

	public boolean awaitAccount() {
		return await(this.accountDone);
	}

	public boolean awaitLogin() {
		return await(this.login);
	}

	public boolean awaitJoined() {
		return await(this.joined);
	}

	public boolean awaitStartGame() {
		return await(this.startGame);
	}

	public int getStartGameSlot() {
		return this.startGameSlot.get();
	}

	public boolean isStartGameObserver() {
		return this.startGameObserver.get();
	}

	public long getSessionToken() {
		return this.sessionToken.get();
	}

	private static boolean await(final CountDownLatch latch) {
		try {
			return latch.await(10, TimeUnit.SECONDS);
		}
		catch (final InterruptedException exc) {
			return false;
		}
	}
}
