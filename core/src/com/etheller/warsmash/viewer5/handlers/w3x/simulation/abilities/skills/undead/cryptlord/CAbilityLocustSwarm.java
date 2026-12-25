package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.undead.cryptlord;

import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilityNoTargetSpellBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityFields;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers.CTimer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;

/** 职责：地穴领主「蝗虫群」的近似移植，引导期间按 DataB 间隔对作用范围内敌方单位造成波次伤害，并按 DataD 系数把累计伤害回传
 * 治疗施法者。原版的蝗虫单位召唤、逐口撕咬、每目标数量上限、携带伤害返航与结束清理均未实现；本项目缺少这些单位操作与攻击后
 * 监听接口，故以范围波次近似，每波伤害量借用 DataE 返回阈值作为量级，属近似移植。 */
public class CAbilityLocustSwarm extends CAbilityNoTargetSpellBase {
	private int releaseIntervalTicks;
	private float returnFactor;
	private float damagePerBite;
	private float areaOfEffect;
	private int channelEndTick;
	private int nextReleaseTick;

	public CAbilityLocustSwarm(final int handleId, final War3ID alias) {
		super(handleId, alias);
	}

	@Override
	public int getBaseOrderId() {
		return OrderIds.locustswarm;
	}

	/** 从能力编辑器数据读取 DataB 释放间隔、DataD 返回系数、DataE 伤害量级与 Area 作用范围，数值完全由 SLK 字段驱动。 */
	@Override
	public void populateData(final GameObject worldEditorAbility, final int level) {
		final float releaseInterval = Math.max(0.05f,
				worldEditorAbility.getFieldAsFloat(AbilityFields.DATA_B + level, 0));
		this.releaseIntervalTicks = CTimer.ceilSteps(releaseInterval);
		this.returnFactor = worldEditorAbility.getFieldAsFloat(AbilityFields.DATA_D + level, 0);
		this.damagePerBite = worldEditorAbility.getFieldAsFloat(AbilityFields.DATA_E + level, 0);
		this.areaOfEffect = worldEditorAbility.getFieldAsFloat(AbilityFields.AREA_OF_EFFECT + level, 0);
	}

	/** 记录引导结束与首次释放的仿真 tick，并返回 true 让仿真持续调用引导 tick。 */
	@Override
	public boolean doEffect(final CSimulation simulation, final CUnit caster, final AbilityTarget target) {
		final int tick = simulation.getGameTurnTick();
		this.channelEndTick = tick + CTimer.wholeSteps(getDuration());
		this.nextReleaseTick = tick;
		simulation.createTemporarySpellEffectOnUnit(caster, getAlias(), CEffectType.CASTER);
		return true;
	}

	/** 按固定步长结算一波范围伤害并按返回系数治疗施法者；不引入随机数，步长仅取 SLK 字段与仿真 tick。 */
	@Override
	public boolean doChannelTick(final CSimulation simulation, final CUnit caster, final AbilityTarget target) {
		final int tick = simulation.getGameTurnTick();
		if (tick >= this.nextReleaseTick) {
			this.nextReleaseTick = tick + this.releaseIntervalTicks;
			final CLocustSwarmWaveEnum wave = new CLocustSwarmWaveEnum(simulation, caster, getTargetsAllowed(),
					this.damagePerBite);
			simulation.getWorldCollision().enumUnitsInRange(caster.getX(), caster.getY(), this.areaOfEffect, wave);
			caster.heal(simulation, wave.getCarried() * this.returnFactor);
		}
		return tick < this.channelEndTick;
	}
}
