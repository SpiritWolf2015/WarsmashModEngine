package com.etheller.warsmash.networking.codec;

import java.util.HashMap;
import java.util.Map;

import io.netty.buffer.ByteBuf;

public class OrderedPeerState {
	int nextSequenceNumber = 0;
	int expectedSequenceNumber = 0;
	final Map<Integer, ByteBuf> sentFrames = new HashMap<>();
	final Map<Integer, ByteBuf> pendingFrames = new HashMap<>();
}
