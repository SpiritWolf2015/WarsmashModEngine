package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util;

import java.util.Random;

import com.etheller.warsmash.util.WarsmashConstants;

/** 职责：每个单位各自计时的范围打击技能（流星雨、季风）的等待步长，按 20 Hz 固定步长把秒数换算为整数 tick，随机数只取仿真种子随机。 */
public final class CStrikeRhythm {
	private static final float LANDING_DELAY = 0.1f;

	private CStrikeRhythm() {
	}

	/** 返回单位进入范围到第一发打击出现的等待 tick。 */
	public static int firstMissile(final Random random, final float interval) {
		return StrictMath.round(steps(random.nextFloat())) + nextMissile(random, interval);
	}

	/** 返回一次打击到下一发打击出现的等待 tick，取不小于 0 的整步长。 */
	public static int nextMissile(final Random random, final float interval) {
		return Math.max(0, (int) StrictMath.floor(steps(interval - random.nextFloat())));
	}

	/** 返回打击出现到落地结算的等待 tick。 */
	public static int landing(final Random random) {
		return (int) StrictMath.ceil(steps(LANDING_DELAY + random.nextFloat()));
	}

	private static float steps(final float seconds) {
		return seconds / WarsmashConstants.SIMULATION_STEP_TIME;
	}
}
