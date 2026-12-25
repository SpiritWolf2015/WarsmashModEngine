package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.undead.lich;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilityPointTargetSpellBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityFields;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers.CTimer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CWeaponSoundTypeJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.SimulationRenderComponentModel;

/** 职责：巫妖「死亡凋零」的近似移植，引导期间按每个单位各自的时钟每秒扣除最大生命的一定比例，并定期清除范围内树木。原版的
 * 范围可见性口径、电脑玩家走出有害区域 AI 与伤害标志枚举均未实现；本项目以指向性目标判定近似可见性、以布尔标志结算伤害，
 * 有害区域只登记不驱动 AI，属近似移植。 */
public class CAbilityDeathAndDecay extends CAbilityPointTargetSpellBase {
	private static final float INTERVAL = 1f;
	private static final float FIRST_TREE_PULSE_DELAY = 0.3125f;

	private float maxLifeFractionPerSecond;
	private float buildingFactor;
	private float areaOfEffect;
	private int channelEndTick;
	private int nextPulseTick;
	private SimulationRenderComponentModel areaEffect;
	private final Map<CUnit, Integer> nextHitTicks = new LinkedHashMap<>();

	public CAbilityDeathAndDecay(final int handleId, final War3ID alias) {
		super(handleId, alias);
	}

	@Override
	public int getBaseOrderId() {
		return OrderIds.deathanddecay;
	}

	/** 从能力编辑器数据读取 DataA 每秒最大生命比例、DataB 建筑系数与 Area 作用范围，数值完全由 SLK 字段驱动。 */
	@Override
	public void populateData(final GameObject worldEditorAbility, final int level) {
		this.maxLifeFractionPerSecond = worldEditorAbility.getFieldAsFloat(AbilityFields.DATA_A + level, 0);
		this.buildingFactor = worldEditorAbility.getFieldAsFloat(AbilityFields.DATA_B + level, 0);
		this.areaOfEffect = worldEditorAbility.getFieldAsFloat(AbilityFields.AREA_OF_EFFECT + level, 0);
	}

	/** 登记有害区域、创建地面特效并开启引导；首个树木脉冲延迟为固定常量，步长只取 SLK 字段与仿真 tick。 */
	@Override
	public boolean doEffect(final CSimulation simulation, final CUnit caster, final AbilityTarget target) {
		final int tick = simulation.getGameTurnTick();
		this.channelEndTick = tick + ticks(getDuration());
		this.nextPulseTick = tick + ticks(FIRST_TREE_PULSE_DELAY);
		this.nextHitTicks.clear();
		simulation.getHarmfulAreas().add(simulation, caster, target.getX(), target.getY(), this.areaOfEffect, 0,
				getDuration(), true);
		this.areaEffect = simulation.spawnSpellEffectOnPoint(target.getX(), target.getY(), 0, getAlias(),
				CEffectType.EFFECT, 0);
		simulation.createTemporarySpellEffectOnUnit(caster, getAlias(), CEffectType.CASTER);
		return true;
	}

	/** 每个引导 tick 结算单位伤害，并按固定间隔清除树木；首次命中延迟取种子随机，之后按整秒步长循环。 */
	@Override
	public boolean doChannelTick(final CSimulation simulation, final CUnit caster, final AbilityTarget target) {
		final int tick = simulation.getGameTurnTick();
		if (tick >= this.channelEndTick) {
			return false;
		}
		hitUnits(simulation, caster, target, tick);
		if (tick >= this.nextPulseTick) {
			this.nextPulseTick = tick + ticks(INTERVAL);
			simulation.getWorldCollision().enumDestructablesInRange(target.getX(), target.getY(), this.areaOfEffect,
					new CDeathAndDecayTreeEnum(simulation, caster));
		}
		return true;
	}

	/** 单位进入范围后各自获得一个在一秒内的随机首次命中时刻，之后每秒扣血；随机数只取仿真种子随机。 */
	private void hitUnits(final CSimulation simulation, final CUnit caster, final AbilityTarget target,
			final int tick) {
		final Set<CUnit> inArea = new LinkedHashSet<>();
		simulation.getWorldCollision().enumUnitsInRange(target.getX(), target.getY(), this.areaOfEffect,
				new CDeathAndDecayAreaEnum(simulation, caster, getTargetsAllowed(), inArea));
		this.nextHitTicks.keySet().retainAll(inArea);
		for (final CUnit unit : inArea) {
			if (!this.nextHitTicks.containsKey(unit)) {
				this.nextHitTicks.put(unit,
						tick + ticks(simulation.getSeededRandom().nextFloat() * INTERVAL));
			}
		}
		for (final CUnit unit : inArea) {
			final Integer nextHitTick = this.nextHitTicks.get(unit);
			if (nextHitTick == null) {
				break;
			}
			if (tick >= nextHitTick) {
				this.nextHitTicks.put(unit, tick + ticks(INTERVAL));
				unit.damage(simulation, caster, false, true, CAttackType.SPELLS, CDamageType.UNIVERSAL,
						CWeaponSoundTypeJass.WHOKNOWS.name(), unit.getMaximumLife() * this.maxLifeFractionPerSecond
								* INTERVAL * (unit.isBuilding() ? this.buildingFactor : 1f));
			}
		}
	}

	/** 引导结束时清理命中时钟与地面特效。 */
	@Override
	public void doChannelEnd(final CSimulation game, final CUnit unit, final AbilityTarget target,
			final boolean interrupted) {
		this.nextHitTicks.clear();
		if (this.areaEffect != null) {
			this.areaEffect.remove();
			this.areaEffect = null;
		}
	}

	private static int ticks(final float seconds) {
		return CTimer.ceilSteps(seconds);
	}
}
