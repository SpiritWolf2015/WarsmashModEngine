package com.etheller.warsmash.networking.transport;
// 职责：对局服务器的有序层、解码与分发 pipeline。

import com.etheller.warsmash.networking.ClientToServerListener;
import com.etheller.warsmash.networking.WarsmashServerParser;
import com.etheller.warsmash.networking.codec.ClientEnvelopeParser;
import com.etheller.warsmash.networking.codec.GameDatagramDecoder;
import com.etheller.warsmash.networking.codec.OrderedGameDatagramHandler;

import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;

public class GameServerPipeline extends ChannelInitializer<Channel> {
	private final ClientToServerListener listener;

	public GameServerPipeline(final ClientToServerListener listener) {
		this.listener = listener;
	}

	@Override
	protected void initChannel(final Channel ch) throws Exception {
		ch.pipeline().addLast(new OrderedGameDatagramHandler());
		ch.pipeline().addLast(new GameDatagramDecoder(new ClientEnvelopeParser()));
		ch.pipeline().addLast(new WarsmashServerParser(this.listener));
	}
}
