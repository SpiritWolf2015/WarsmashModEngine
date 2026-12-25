package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers.CTimer;

/** 职责：持续伤害区域（暴风雪、流星雨、死亡凋零等）的登记与查询，按仿真 tick 管理生效与过期，供技能共享。本项目没有
 * W3AndroidEngine 的电脑玩家单位「走出有害区域」AI 与 `isRemovedFromGame` 接口，故只实现注册、武装、命中查询与过期清理，
 * 单位躲避行为未实现，属近似移植。 */
public class CHarmfulAreas {
	private final List<CHarmfulArea> areas = new ArrayList<>();

	/** 登记一条有害区域，伤害在 hurtDelay 之后生效，到 duration 后过期；hurtOnly 表示只对实际受伤的单位生效。 */
	public CHarmfulArea add(final CSimulation game, final CUnit source, final float x, final float y, final float radius,
			final float hurtDelay, final float duration) {
		return add(game, source, x, y, radius, hurtDelay, duration, false, false);
	}

	public CHarmfulArea add(final CSimulation game, final CUnit source, final float x, final float y, final float radius,
			final float hurtDelay, final float duration, final boolean hurtOnly) {
		return add(game, source, x, y, radius, hurtDelay, duration, hurtOnly, false);
	}

	/** 登记时先清理已过期或来源已死亡的区域，避免列表无限增长；步长只取 SLK 时长与仿真 tick。 */
	public CHarmfulArea add(final CSimulation game, final CUnit source, final float x, final float y, final float radius,
			final float hurtDelay, final float duration, final boolean hurtOnly, final boolean stay) {
		final int tick = game.getGameTurnTick();
		prune(tick);
		final CHarmfulArea area = new CHarmfulArea(source, x, y, radius,
				tick + CTimer.wholeSteps(hurtDelay) + 1, tick + CTimer.wholeSteps(duration), hurtOnly, stay);
		this.areas.add(area);
		return area;
	}

	/** 登记一条尚未武装的区域，伤害生效 tick 置为极大值，直到 arm 指定延迟。 */
	public CHarmfulArea addUnarmed(final CSimulation game, final CUnit source, final float x, final float y,
			final float radius, final float duration) {
		final CHarmfulArea area = add(game, source, x, y, radius, 0, duration, false);
		area.setHurtTick(Integer.MAX_VALUE);
		return area;
	}

	/** 把指定区域的伤害生效时刻设为当前 tick 加延迟，用于波次技能在第二波才让单位开始躲避。 */
	public void arm(final CSimulation game, final CHarmfulArea area, final float hurtDelay) {
		area.setHurtTick(game.getGameTurnTick() + CTimer.wholeSteps(hurtDelay));
	}

	/** 判断单位是否站在指定来源仍在生效的有害区域内；半径按单位碰撞尺寸折算，不引入随机数。 */
	public boolean hurtsUnit(final CSimulation game, final CUnit unit, final CUnit source) {
		final int tick = game.getGameTurnTick();
		for (final CHarmfulArea area : this.areas) {
			if ((area.getSource() == source) && (tick < area.getEndTick()) && !source.isDead()
					&& ((StrictMath.hypot(unit.getX() - area.getX(), unit.getY() - area.getY())
							- unit.getUnitType().getCollisionSize()) <= area.getRadius())) {
				return true;
			}
		}
		return false;
	}

	/** 清理过期或来源已死亡的区域；只由注册与查询路径调用，不改动仿真主循环。 */
	private void prune(final int tick) {
		final List<CHarmfulArea> ended = new ArrayList<>();
		for (final CHarmfulArea area : this.areas) {
			if ((tick >= area.getEndTick()) || area.getSource().isDead()) {
				ended.add(area);
			}
		}
		this.areas.removeAll(ended);
	}
}
