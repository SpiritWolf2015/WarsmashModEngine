package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills;

import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityFields;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;

/** 职责：无目标范围伤害技能的通用基类，读取 DataA 伤害与 Area 范围，并枚举范围内敌方单位造成伤害；不附带减速或锥形方向等其它技能语义。 */
public abstract class CAbilityNoTargetAreaDamageBase extends CAbilityNoTargetSpellBase {
	float damage;
	private float areaOfEffect;

	public CAbilityNoTargetAreaDamageBase(final int handleId, final War3ID alias) {
		super(handleId, alias);
	}

	/** 从能力编辑器数据读取 DataA 伤害量与 Area 作用范围，数值完全由 SLK 字段驱动。 */
	@Override
	public void populateData(final GameObject worldEditorAbility, final int level) {
		this.damage = worldEditorAbility.getFieldAsFloat(AbilityFields.DATA_A + level, 0);
		this.areaOfEffect = worldEditorAbility.getFieldAsFloat(AbilityFields.AREA_OF_EFFECT + level, 0);
	}

	/** 按作用范围枚举敌方单位造成伤害并创建施法特效；不引入随机数，伤害由仿真自身结算。 */
	@Override
	public boolean doEffect(final CSimulation simulation, final CUnit caster, final AbilityTarget target) {
		simulation.getWorldCollision().enumUnitsInRange(caster.getX(), caster.getY(), this.areaOfEffect,
				new CAreaDamageSpellEnum(this, simulation, caster));
		simulation.createTemporarySpellEffectOnUnit(caster, getAlias(), CEffectType.CASTER);
		return false;
	}
}
