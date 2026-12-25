package com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers;

import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;

public abstract class CTimer {
	private int engineFireTick;
	private int scheduleTick;
	private float timeoutTime;
	private float remainingTimeAfterPause;
	private boolean running = false;
	private boolean repeats;

	public void setTimeoutTime(final float timeoutTime) {
		this.timeoutTime = timeoutTime;
	}

	public boolean isRepeats() {
		return this.repeats;
	}

	public boolean isRunning() {
		return this.running;
	}

	public float getTimeoutTime() {
		return this.timeoutTime;
	}

	/**
	 * @param simulation
	 */
	public void start(final CSimulation simulation) {
		this.running = true;
		final int currentTick = simulation.getGameTurnTick();
		this.scheduleTick = currentTick;
		innerStart(this.timeoutTime, simulation, currentTick);
	}

	public void startRepeatingTimerWithDelay(final CSimulation simulation, final float delay) {
		this.running = true;
		this.repeats = true;
		final int currentTick = simulation.getGameTurnTick();
		this.scheduleTick = currentTick;
		innerStart(delay, simulation, currentTick);
	}

	private void innerStart(final float timeoutTime, final CSimulation simulation, final int currentTick) {
		final int ticks = (int) (timeoutTime / WarsmashConstants.SIMULATION_STEP_TIME);
		this.engineFireTick = currentTick + ticks;
		simulation.registerTimer(this);
	}

	public void pause(final CSimulation simulation) {
		this.remainingTimeAfterPause = getRemaining(simulation);
		simulation.unregisterTimer(this);
	}

	public void resume(final CSimulation simulation) {
		if (this.remainingTimeAfterPause == 0) {
			start(simulation);
			return;
		}
		final int currentTick = simulation.getGameTurnTick();
		innerStart(this.remainingTimeAfterPause, simulation, currentTick);
		this.remainingTimeAfterPause = 0;
	}

	public float getElapsed(final CSimulation simulation) {
		final int currentTick = simulation.getGameTurnTick();
		final int elapsedTicks = currentTick - this.scheduleTick;
		return Math.min(elapsedTicks * WarsmashConstants.SIMULATION_STEP_TIME, this.timeoutTime);
	}

	public float getRemaining(final CSimulation simulation) {
		return this.timeoutTime - getElapsed(simulation);
	}

	public void setRepeats(final boolean repeats) {
		this.repeats = repeats;
	}

	private static final double WHOLE_STEP_SLACK = 1e-3;
	private static final double WHOLE_STEP_RELATIVE_SLACK = 2e-7;
	private static final int EXACT_LENGTH_MAX_DECIMALS = 6;
	private static final double FLOAT_HALF_RELATIVE_PRECISION = 0x1p-24;

	/** 把秒数换算为完整的仿真步数，不足一步的余量按浮点误差容差处理。 */
	public static int wholeSteps(final double seconds) {
		final double steps = seconds / WarsmashConstants.SIMULATION_STEP_TIME;
		return (int) (steps + stepSlack(steps));
	}

	/** 把秒数换算为覆盖该时长所需的仿真步数，不足一步按一整步计入。 */
	public static int ceilSteps(final double seconds) {
		final double steps = seconds / WarsmashConstants.SIMULATION_STEP_TIME;
		return (int) Math.ceil(steps - stepSlack(steps));
	}

	/** 把秒数还原为它原本给出的十进制小数长度，避免浮点表示引入额外偏差。 */
	public static double exactLength(final double seconds) {
		if (seconds <= 0) {
			return 0;
		}
		final double tolerance = seconds * FLOAT_HALF_RELATIVE_PRECISION;
		double scale = 1;
		for (int decimals = 0; decimals <= EXACT_LENGTH_MAX_DECIMALS; decimals++) {
			final double decimal = Math.rint(seconds * scale) / scale;
			if (Math.abs(decimal - seconds) <= tolerance) {
				return decimal;
			}
			scale *= 10;
		}
		return seconds;
	}

	/** 以仿真步数表示的当前游戏时间，供移植技能做精确时序比较。 */
	public static double currentTime(final CSimulation simulation) {
		return simulation.getGameTurnTick() * (double) WarsmashConstants.SIMULATION_STEP_TIME;
	}

	private static double stepSlack(final double steps) {
		return Math.min(0.5, WHOLE_STEP_SLACK + (Math.abs(steps) * WHOLE_STEP_RELATIVE_SLACK));
	}

	public int getEngineFireTick() {
		return this.engineFireTick;
	}

	public abstract void onFire(final CSimulation simulation);

	public void fire(final CSimulation simulation) {
		// 按约定 "unregisterTimer" 会在
		// 此处调用之前自动发生
		this.running = false;
		// this.repeats 的值在触发前会快照，因为它允许
		// 被修改
		// while firing (we might recycle this timer object)
		final boolean repeats = this.repeats;
		onFire(simulation);
		if (repeats) {
			start(simulation);
		}
	}
}
