package com.etheller.warsmash.networking.codec;
// 职责：对局 UDP 有序层，负责序号、缺口重传请求与按序交付。

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.HashMap;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.protobuf.MessageLite;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import io.netty.channel.socket.DatagramPacket;

public class OrderedGameDatagramHandler extends ChannelDuplexHandler {
	public static final int MAGIC_MESSAGE = 'M';
	public static final int MAGIC_REPLAY_REQUEST = 'R';
	public static final int HEADER_BYTES = 8;

	private static final Logger LOGGER = LogManager.getLogger(OrderedGameDatagramHandler.class);

	private final Map<SocketAddress, OrderedPeerState> peers = new HashMap<>();

	private OrderedPeerState peer(final SocketAddress address) {
		OrderedPeerState state = this.peers.get(address);
		if (state == null) {
			state = new OrderedPeerState();
			this.peers.put(address, state);
		}
		return state;
	}

	@Override
	public void write(final ChannelHandlerContext ctx, final Object msg, final ChannelPromise promise)
			throws Exception {
		if (msg instanceof GameOutboundMessage) {
			final GameOutboundMessage outbound = (GameOutboundMessage) msg;
			final Object envelope = outbound.getEnvelope();
			if (envelope instanceof MessageLite && outbound.getRecipient() instanceof InetSocketAddress) {
				final SocketAddress recipient = outbound.getRecipient();
				final OrderedPeerState state = peer(recipient);
				final int seqNo = state.nextSequenceNumber;
				state.nextSequenceNumber = seqNo + 1;
				final ByteBuf payload = GameFrameCodecUtil.encode((MessageLite) envelope);
				final ByteBuf datagram = Unpooled.buffer(HEADER_BYTES + payload.readableBytes());
				datagram.writeInt(MAGIC_MESSAGE);
				datagram.writeInt(seqNo);
				datagram.writeBytes(payload);
				payload.release();
				state.sentFrames.put(seqNo, Unpooled.copiedBuffer(datagram));
				ctx.write(new DatagramPacket(datagram, (InetSocketAddress) recipient), promise);
				return;
			}
			promise.setFailure(new IllegalArgumentException("unsupported outbound game message"));
			return;
		}
		ctx.write(msg, promise);
	}

	@Override
	public void channelRead(final ChannelHandlerContext ctx, final Object msg) throws Exception {
		if (!(msg instanceof DatagramPacket)) {
			ctx.fireChannelRead(msg);
			return;
		}
		final DatagramPacket packet = (DatagramPacket) msg;
		final ByteBuf content = packet.content();
		if (content.readableBytes() < HEADER_BYTES) {
			packet.release();
			return;
		}
		final int magic = content.getInt(content.readerIndex());
		final int seqNo = content.getInt(content.readerIndex() + 4);
		InetSocketAddress sender = packet.sender();
		if (sender == null) {
			sender = packet.recipient();
		}
		if (sender == null) {
			packet.release();
			return;
		}
		final OrderedPeerState state = peer(sender);
		if (magic == MAGIC_REPLAY_REQUEST) {
			final ByteBuf cached = state.sentFrames.get(seqNo);
			if (cached != null) {
				ctx.writeAndFlush(new DatagramPacket(Unpooled.copiedBuffer(cached), sender));
			}
			packet.release();
			return;
		}
		if (magic != MAGIC_MESSAGE) {
			LOGGER.warn("discarding datagram with unknown magic " + magic);
			packet.release();
			return;
		}
		content.skipBytes(HEADER_BYTES);
		final ByteBuf payload = Unpooled.copiedBuffer(content);
		packet.release();
		if (seqNo == state.expectedSequenceNumber) {
			deliver(ctx, state, sender, seqNo, payload);
			while (true) {
				final int next = state.expectedSequenceNumber;
				final ByteBuf buffered = state.pendingFrames.remove(next);
				if (buffered == null) {
					break;
				}
				deliver(ctx, state, sender, next, buffered);
			}
			return;
		}
		if (seqNo > state.expectedSequenceNumber) {
			state.pendingFrames.put(seqNo, payload);
			requestReplay(ctx, sender, state.expectedSequenceNumber);
			return;
		}
		payload.release();
	}

	private static void deliver(final ChannelHandlerContext ctx, final OrderedPeerState state,
			final InetSocketAddress sender, final int seqNo, final ByteBuf payload) {
		state.expectedSequenceNumber = seqNo + 1;
		ctx.fireChannelRead(new DatagramPacket(payload, null, sender));
	}

	private static void requestReplay(final ChannelHandlerContext ctx, final InetSocketAddress sender,
			final int seqNo) {
		final ByteBuf request = Unpooled.buffer(HEADER_BYTES);
		request.writeInt(MAGIC_REPLAY_REQUEST);
		request.writeInt(seqNo);
		ctx.writeAndFlush(new DatagramPacket(request, sender));
	}
}
