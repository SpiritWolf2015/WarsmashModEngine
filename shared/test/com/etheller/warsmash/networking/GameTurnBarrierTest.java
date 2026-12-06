package com.etheller.warsmash.networking;
// 职责：回合 barrier 必须等待全部客户端完成的单元测试。

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

public class GameTurnBarrierTest {
	@Test
	public void serverWaitsUntilEveryClientFinishedTheTurn() throws Exception {
		final Map<Long, Integer> tokens = new HashMap<>();
		tokens.put(1L, 0);
		tokens.put(2L, 1);
		final WarsmashServer server = new WarsmashServer(0, tokens);
		final SocketAddress first = new InetSocketAddress("127.0.0.1", 23456);
		final SocketAddress second = new InetSocketAddress("127.0.0.1", 23457);
		try {
			server.joinGame(first, 1L);
			server.joinGame(second, 2L);
			final int before = server.getCurrentTurnTick();
			server.finishedTurn(first, 1L, 1);
			assertEquals(before, server.getCurrentTurnTick());
			server.finishedTurn(second, 2L, 1);
			assertEquals(before + 1, server.getCurrentTurnTick());
		}
		finally {
			server.close();
		}
	}
}
