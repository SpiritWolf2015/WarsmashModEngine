package com.etheller.warsmash.networking.transport;
// 职责：对局客户端的有序层、解码与分发 pipeline。

import com.etheller.warsmash.networking.ServerToClientListener;
import com.etheller.warsmash.networking.WarsmashClientParser;
import com.etheller.warsmash.networking.codec.GameDatagramDecoder;
import com.etheller.warsmash.networking.codec.OrderedGameDatagramHandler;
import com.etheller.warsmash.networking.codec.ServerEnvelopeParser;

import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;

public class GameClientPipeline extends ChannelInitializer<Channel> {
	private final ServerToClientListener listener;

	public GameClientPipeline(final ServerToClientListener listener) {
		this.listener = listener;
	}

	@Override
	protected void initChannel(final Channel ch) throws Exception {
		ch.pipeline().addLast(new OrderedGameDatagramHandler());
		ch.pipeline().addLast(new GameDatagramDecoder(new ServerEnvelopeParser()));
		ch.pipeline().addLast(new WarsmashClientParser(this.listener));
	}
}
