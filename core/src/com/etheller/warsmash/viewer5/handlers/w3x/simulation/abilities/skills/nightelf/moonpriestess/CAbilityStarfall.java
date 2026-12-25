package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.nightelf.moonpriestess;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilityNoTargetSpellBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util.CBuffSpellArt;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util.CStrikeRhythm;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityFields;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbstractCAbilityTypeDefinition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers.CTimer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CWeaponSoundTypeJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.SimulationRenderComponentModel;

/** 职责：月之女祭司「流星雨」的近似移植，引导期间按每个单位各自的节拍落下打击并造成波次伤害，建筑按系数减伤。原版的范围可见性
 * 口径、电脑玩家走出有害区域 AI 与存档字段均未实现；本项目以指向性目标判定近似可见性，且有害区域只登记不驱动 AI，属近似移植。 */
public class CAbilityStarfall extends CAbilityNoTargetSpellBase {
	private float damagePerWave;
	private float interval;
	private float buildingFactor;
	private float areaOfEffect;
	private War3ID buffId;
	private War3ID effectId;
	private int channelEndTick;
	private SimulationRenderComponentModel sky;
	private final Map<CUnit, CBuffSpellArt> buffed = new LinkedHashMap<>();
	private final Map<CUnit, CStarfallStrike> strikes = new LinkedHashMap<>();

	public CAbilityStarfall(final int handleId, final War3ID alias) {
		super(handleId, alias);
	}

	@Override
	public int getBaseOrderId() {
		return OrderIds.starfall;
	}

	/** 从能力编辑器数据读取 DataA 波次伤害、DataB 间隔、DataC 建筑系数、Area、标记 buff 与天空特效，数值完全由 SLK 字段驱动。 */
	@Override
	public void populateData(final GameObject worldEditorAbility, final int level) {
		this.damagePerWave = worldEditorAbility.getFieldAsFloat(AbilityFields.DATA_A + level, 0);
		this.interval = Math.max(0.1f, worldEditorAbility.getFieldAsFloat(AbilityFields.DATA_B + level, 0));
		this.buildingFactor = worldEditorAbility.getFieldAsFloat(AbilityFields.DATA_C + level, 0);
		this.areaOfEffect = worldEditorAbility.getFieldAsFloat(AbilityFields.AREA_OF_EFFECT + level, 0);
		this.buffId = AbstractCAbilityTypeDefinition.getBuffId(worldEditorAbility, level);
		this.effectId = AbstractCAbilityTypeDefinition.getEffectId(worldEditorAbility, level);
	}

	/** 登记有害区域、创建天空特效并开启引导；区域伤害生效延迟取两个间隔，步长只取 SLK 字段与仿真 tick。 */
	@Override
	public boolean doEffect(final CSimulation simulation, final CUnit caster, final AbilityTarget target) {
		this.channelEndTick = simulation.getGameTurnTick() + ticks(getDuration());
		this.strikes.clear();
		simulation.getHarmfulAreas().add(simulation, caster, caster.getX(), caster.getY(), this.areaOfEffect,
				this.interval * 2, getDuration(), true);
		simulation.createTemporarySpellEffectOnUnit(caster, getAlias(), CEffectType.CASTER);
		removeSky();
		if (isSet(this.effectId)) {
			this.sky = simulation.spawnSpellEffectOnPoint(caster.getX(), caster.getY(), caster.getFacing(),
					this.effectId, CEffectType.EFFECT, 0);
		}
		return true;
	}

	/** 按每个单位各自的节拍结算打击；节拍由种子随机与固定步长决定，不引入墙钟或线程调度。 */
	@Override
	public boolean doChannelTick(final CSimulation simulation, final CUnit caster, final AbilityTarget target) {
		final int tick = simulation.getGameTurnTick();
		final Set<CUnit> inArea = new LinkedHashSet<>();
		simulation.getWorldCollision().enumUnitsInRange(caster.getX(), caster.getY(), this.areaOfEffect,
				new CStarfallAreaEnum(simulation, caster, getTargetsAllowed(), inArea));
		updateBuffs(simulation, inArea);
		final Random random = simulation.getSeededRandom();
		this.strikes.keySet().retainAll(inArea);
		for (final CUnit unit : inArea) {
			if (!this.strikes.containsKey(unit)) {
				this.strikes.put(unit, new CStarfallStrike(tick + CStrikeRhythm.firstMissile(random, this.interval)));
			}
		}
		for (final CUnit unit : inArea) {
			final CStarfallStrike strike = this.strikes.get(unit);
			if (strike == null) {
				break;
			}
			if (strike.isFalling() && (tick >= strike.getTick())) {
				strike.setFalling(false);
				strike.setTick(tick + CStrikeRhythm.nextMissile(random, this.interval));
				unit.damage(simulation, caster, false, true, CAttackType.SPELLS, CDamageType.UNIVERSAL,
						CWeaponSoundTypeJass.WHOKNOWS.name(),
						unit.isBuilding() ? this.damagePerWave * this.buildingFactor : this.damagePerWave);
			}
			if (!strike.isFalling() && (tick >= strike.getTick())) {
				strike.setFalling(true);
				strike.setTick(tick + CStrikeRhythm.landing(random));
				if (isSet(this.buffId)) {
					simulation.createTemporarySpellEffectOnUnit(unit, this.buffId, CEffectType.TARGET);
				}
			}
		}
		return tick < this.channelEndTick;
	}

	/** 给范围内单位挂标记 buff 并在离开或被移除时清理，buff 只承载特效，不改变单位状态。 */
	private void updateBuffs(final CSimulation simulation, final Set<CUnit> inArea) {
		if (!isSet(this.buffId)) {
			return;
		}
		final Map<CUnit, CBuffSpellArt> attached = new LinkedHashMap<>(this.buffed);
		for (final Map.Entry<CUnit, CBuffSpellArt> entry : attached.entrySet()) {
			final boolean stillThere = entry.getKey().getAbilities().contains(entry.getValue());
			if (!stillThere || !inArea.contains(entry.getKey())) {
				if (stillThere) {
					entry.getKey().remove(simulation, entry.getValue());
				}
				this.buffed.remove(entry.getKey());
			}
		}
		for (final CUnit unit : inArea) {
			if (!this.buffed.containsKey(unit)) {
				final CBuffSpellArt buff = new CBuffSpellArt(simulation.getHandleIdAllocator().createId(),
						this.buffId, false, false);
				unit.add(simulation, buff);
				this.buffed.put(unit, buff);
			}
		}
	}

	/** 引导结束时清理所有标记 buff、打击状态与天空特效。 */
	@Override
	public void doChannelEnd(final CSimulation game, final CUnit unit, final AbilityTarget target,
			final boolean interrupted) {
		for (final Map.Entry<CUnit, CBuffSpellArt> entry : this.buffed.entrySet()) {
			if (entry.getKey().getAbilities().contains(entry.getValue())) {
				entry.getKey().remove(game, entry.getValue());
			}
		}
		this.buffed.clear();
		this.strikes.clear();
		removeSky();
	}

	private void removeSky() {
		if (this.sky != null) {
			this.sky.remove();
			this.sky = null;
		}
	}

	private static boolean isSet(final War3ID id) {
		return (id != null) && !War3ID.NONE.equals(id);
	}

	private static int ticks(final float seconds) {
		return CTimer.ceilSteps(seconds);
	}
}
