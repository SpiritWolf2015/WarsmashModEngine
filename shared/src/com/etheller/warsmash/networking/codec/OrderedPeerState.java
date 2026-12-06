package com.etheller.warsmash.networking.codec;
// 职责：单个对端的发送序号、期望序号与帧缓存状态。

import java.util.HashMap;
import java.util.Map;

import io.netty.buffer.ByteBuf;

public class OrderedPeerState {
	int nextSequenceNumber = 0;
	int expectedSequenceNumber = 0;
	final Map<Integer, ByteBuf> sentFrames = new HashMap<>();
	final Map<Integer, ByteBuf> pendingFrames = new HashMap<>();
}
