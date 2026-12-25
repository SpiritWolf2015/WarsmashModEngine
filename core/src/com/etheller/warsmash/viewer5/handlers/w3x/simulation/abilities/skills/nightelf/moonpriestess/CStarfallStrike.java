package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.nightelf.moonpriestess;

/** 职责：流星雨中单个单位的下一次打击节拍，保存出现或落地的 tick 与是否正处于下落状态。 */
public class CStarfallStrike {
	private int tick;
	private boolean falling;

	public CStarfallStrike(final int tick) {
		this.tick = tick;
	}

	public int getTick() {
		return this.tick;
	}

	public void setTick(final int tick) {
		this.tick = tick;
	}

	public boolean isFalling() {
		return this.falling;
	}

	public void setFalling(final boolean falling) {
		this.falling = falling;
	}
}
