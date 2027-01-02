package com.etheller.warsmash.viewer5.handlers.w3x.ui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/** 职责：验证观战者 bench 与开局消息的服务端 / 客户端形状契约。 */
public class ObserverStartGameContractTest {

	private static final Path REPO = Path.of("..");
	private static final Path HOSTED_GAME = REPO.resolve("server/src/com/etheller/warsmash/networking/uberserver");
	private static final Path HOSTED_SOURCE = HOSTED_GAME.resolve("HostedGame.java");
	private static final Path UI_ROOT = Path.of("src/com/etheller/warsmash/viewer5/handlers/w3x/ui");
	private static final Path START_GAME = UI_ROOT.resolve("MenuUIAnon1103.java");

	@Test
	public void hostKeepsObserverSessionsOnABench() throws Exception {
		final String text = Files.readString(HOSTED_SOURCE);
		assertTrue(text.contains("observerSessions"), "the host must keep an observer bench");
		assertTrue(text.contains("LobbyPlayerType.OBSERVER"), "bench moves must use the observer type");
		assertTrue(text.contains("broadcastSlotType"), "slot updates must reach the observer bench");
		assertTrue(text.contains("observerSessions.remove(session)"), "leaving sessions must leave the bench");
	}

	@Test
	public void observersReceiveAStartGameMessage() throws Exception {
		final String text = Files.readString(HOSTED_SOURCE);
		final String marker = "gameLobbyStartGame(bytes, port, observerBase, true)";
		assertTrue(text.contains(marker), "observers must receive the explicit observer flag");
		assertTrue(text.contains("if (sessionTokenToSlot.isEmpty())"), "empty player sessions must start");
		assertTrue(text.contains("this.warsmashGameServer.startGame()"), "the empty lobby game must start");
	}

	@Test
	public void observerClientRunsTheMapLocally() throws Exception {
		final String text = Files.readString(START_GAME);
		assertTrue(text.contains("if (observer)"), "the observer flag must be handled");
		assertTrue(text.contains("currentNetGameMapLookup, null"), "the observer must not join turns");
	}
}
