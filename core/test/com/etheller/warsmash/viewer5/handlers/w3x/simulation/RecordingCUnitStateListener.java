package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import java.util.ArrayList;
import java.util.List;

/** 职责：为单位状态通知器装配记录每次通知方法名的具名监听器。 */
public class RecordingCUnitStateListener implements CUnitStateListener {

	private final List<String> calls = new ArrayList<>();

	public List<String> getCalls() {
		return this.calls;
	}

	@Override
	public void lifeChanged() {
		this.calls.add("lifeChanged");
	}

	@Override
	public void manaChanged() {
		this.calls.add("manaChanged");
	}

	@Override
	public void ordersChanged() {
		this.calls.add("ordersChanged");
	}

	@Override
	public void queueChanged() {
		this.calls.add("queueChanged");
	}

	@Override
	public void rallyPointChanged() {
		this.calls.add("rallyPointChanged");
	}

	@Override
	public void waypointsChanged() {
		this.calls.add("waypointsChanged");
	}

	@Override
	public void heroStatsChanged() {
		this.calls.add("heroStatsChanged");
	}

	@Override
	public void inventoryChanged() {
		this.calls.add("inventoryChanged");
	}

	@Override
	public void attacksChanged() {
		this.calls.add("attacksChanged");
	}

	@Override
	public void abilitiesChanged() {
		this.calls.add("abilitiesChanged");
	}

	@Override
	public void hideStateChanged() {
		this.calls.add("hideStateChanged");
	}
}
