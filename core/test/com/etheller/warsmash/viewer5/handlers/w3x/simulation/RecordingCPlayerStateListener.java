package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import java.util.ArrayList;
import java.util.List;

/** 职责：为玩家状态通知器装配记录每次通知方法名的具名监听器。 */
public class RecordingCPlayerStateListener implements CPlayerStateListener {

	private final List<String> calls = new ArrayList<>();

	public List<String> getCalls() {
		return this.calls;
	}

	@Override
	public void goldChanged() {
		this.calls.add("goldChanged");
	}

	@Override
	public void lumberChanged() {
		this.calls.add("lumberChanged");
	}

	@Override
	public void foodChanged() {
		this.calls.add("foodChanged");
	}

	@Override
	public void upkeepChanged() {
		this.calls.add("upkeepChanged");
	}

	@Override
	public void heroDeath() {
		this.calls.add("heroDeath");
	}

	@Override
	public void heroTokensChanged() {
		this.calls.add("heroTokensChanged");
	}
}
