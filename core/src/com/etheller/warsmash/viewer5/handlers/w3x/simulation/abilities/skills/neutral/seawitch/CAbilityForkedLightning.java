package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.seawitch;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilityTargetSpellBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityFields;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbstractCAbilityTypeDefinition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CWeaponSoundTypeJass;

/** 职责：娜迦女海巫「叉状闪电」，从施法者向主目标及锥形内最近的若干敌方单位连闪电并造成伤害；移植时剥离了原版的存档字段与
 * 闪电名兼容逻辑，闪电类型改用本项目的 War3ID 字段，范围可见性以非指向性目标判定近似，属近似移植。 */
public class CAbilityForkedLightning extends CAbilityTargetSpellBase {
	private float damage;
	private int maximumTargets;
	private float distance;
	private float finalArea;
	private float areaOfEffect;
	private War3ID lightningId;

	public CAbilityForkedLightning(final int handleId, final War3ID alias) {
		super(handleId, alias);
	}

	@Override
	public int getBaseOrderId() {
		return OrderIds.forkedlightning;
	}

	/** 从能力编辑器数据读取 DataA 伤害、DataB 目标上限、DataC 距离、DataD 末端范围、Area 与闪电类型，数值完全由 SLK 字段驱动。 */
	@Override
	public void populateData(final GameObject worldEditorAbility, final int level) {
		this.damage = worldEditorAbility.getFieldAsFloat(AbilityFields.DATA_A + level, 0);
		this.maximumTargets = worldEditorAbility.getFieldAsInteger(AbilityFields.DATA_B + level, 0);
		this.distance = worldEditorAbility.getFieldAsFloat(AbilityFields.DATA_C + level, 0);
		this.finalArea = worldEditorAbility.getFieldAsFloat(AbilityFields.DATA_D + level, 0);
		this.areaOfEffect = worldEditorAbility.getFieldAsFloat(AbilityFields.AREA_OF_EFFECT + level, 0);
		this.lightningId = AbstractCAbilityTypeDefinition.getLightningId(worldEditorAbility, level);
	}

	/** 按锥形收集候选单位并按距离取前若干个，逐个连闪电、播放命中特效与结算伤害；不引入随机数。 */
	@Override
	public boolean doEffect(final CSimulation simulation, final CUnit caster, final AbilityTarget target) {
		final CUnit primary = target.visit(AbilityTargetVisitor.UNIT);
		if (primary == null) {
			return false;
		}
		final float originX = caster.getX();
		final float originY = caster.getY();
		final double angle = caster.angleTo(primary);
		final float dirX = (float) StrictMath.cos(angle);
		final float dirY = (float) StrictMath.sin(angle);
		final boolean alliesHit = primary.isUnitAlly(simulation.getPlayer(caster.getPlayerIndex()))
				&& (primary.getPlayerIndex() != caster.getPlayerIndex());
		final List<CUnit> candidates = new ArrayList<>();
		final float searchRadius = this.distance + this.finalArea;
		simulation.getWorldCollision().enumUnitsInRange(originX, originY, searchRadius,
				new CForkedLightningTargetCollector(simulation, caster, primary, originX, originY, dirX, dirY,
						alliesHit, this.distance, this.areaOfEffect, this.finalArea, getTargetsAllowed(),
						candidates));
		candidates.sort(new CForkedLightningDistanceComparator(originX, originY));
		final List<CUnit> targets = new ArrayList<>();
		targets.add(primary);
		for (final CUnit candidate : candidates) {
			if (targets.size() >= this.maximumTargets) {
				break;
			}
			targets.add(candidate);
		}
		final Float boltDuration = getDuration();
		for (final CUnit unit : targets) {
			simulation.createLightning(caster, this.lightningId, unit, boltDuration);
			simulation.createTemporarySpellEffectOnUnit(unit, getAlias(), CEffectType.TARGET);
			unit.damage(simulation, caster, false, true, CAttackType.SPELLS, CDamageType.LIGHTNING,
					CWeaponSoundTypeJass.WHOKNOWS.name(), this.damage);
		}
		return false;
	}
}
