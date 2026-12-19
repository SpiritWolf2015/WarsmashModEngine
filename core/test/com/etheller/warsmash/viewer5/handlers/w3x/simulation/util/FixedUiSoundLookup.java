package com.etheller.warsmash.viewer5.handlers.w3x.simulation.util;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.viewer5.handlers.w3x.UnitSound;

/** 职责：记录错误音效键并返回空音效，具名录音查询桩不触碰音频设备。 */
public class FixedUiSoundLookup implements UiSoundLookup {

	public final List<String> keys = new ArrayList<>();

	@Override
	public UnitSound getSound(final String commandStringErrorKey) {
		this.keys.add(commandStringErrorKey);
		return null;
	}
}
