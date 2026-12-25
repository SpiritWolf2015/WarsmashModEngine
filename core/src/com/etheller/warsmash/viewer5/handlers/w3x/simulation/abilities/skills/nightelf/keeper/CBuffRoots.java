package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.nightelf.keeper;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util.CBuffStun;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CWeaponSoundTypeJass;

/** 职责：缠绕根须的定身 buff，按仿真步长周期结算每秒伤害；伤害口径改用本项目的 damage 布尔标志形式。 */
public class CBuffRoots extends CBuffStun {
	private static final int TICKS_PER_SECOND = (int) StrictMath
			.round(1 / WarsmashConstants.SIMULATION_STEP_TIME);
	private final CUnit source;
	private final float damagePerSecond;
	private int nextDamageTick = -1;

	public CBuffRoots(final int handleId, final War3ID alias, final float duration, final CUnit source,
			final float damagePerSecond) {
		super(handleId, alias, duration);
		this.source = source;
		this.damagePerSecond = damagePerSecond;
	}

	/** 按仿真步长每秒结算一次伤害，首次伤害在根须生效时立即产生。 */
	@Override
	public void onTick(final CSimulation game, final CUnit unit) {
		final int tick = game.getGameTurnTick();
		if ((this.nextDamageTick < 0) || (tick >= this.nextDamageTick)) {
			this.nextDamageTick = tick + TICKS_PER_SECOND;
			unit.damage(game, this.source, false, true, CAttackType.SPELLS, CDamageType.UNIVERSAL,
					CWeaponSoundTypeJass.WHOKNOWS.name(), this.damagePerSecond);
		}
		super.onTick(game, unit);
	}
}
