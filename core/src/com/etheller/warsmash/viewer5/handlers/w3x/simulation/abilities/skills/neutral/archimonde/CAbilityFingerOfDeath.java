package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.archimonde;

import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilityTargetSpellBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityFields;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CWeaponSoundTypeJass;

/** 职责：死亡之指，闪电命中目标后按 DataC 立即造成伤害，闪电按 DataB 持续显示；省略原版的存档序列化与魔免抗性覆写。 */
public class CAbilityFingerOfDeath extends CAbilityTargetSpellBase {
	private float graphicDuration;
	private float damage;
	private String lightningName;

	public CAbilityFingerOfDeath(final int handleId, final War3ID alias) {
		super(handleId, alias);
	}

	@Override
	public int getBaseOrderId() {
		return OrderIds.fingerofdeath;
	}

	/** 从能力编辑器数据读取闪电特效名与 DataB 显示时长、DataC 伤害量，数值完全由 SLK 字段驱动。 */
	@Override
	public void populateData(final GameObject worldEditorAbility, final int level) {
		this.graphicDuration = worldEditorAbility.getFieldAsFloat(AbilityFields.DATA_B + level, 0);
		this.damage = worldEditorAbility.getFieldAsFloat(AbilityFields.DATA_C + level, 0);
		final String lightning = worldEditorAbility.getFieldAsString(AbilityFields.LIGHTNING, 0);
		this.lightningName = (lightning == null) ? "" : lightning.trim();
	}

	@Override
	public boolean doEffect(final CSimulation simulation, final CUnit caster, final AbilityTarget target) {
		final CUnit targetUnit = target.visit(AbilityTargetVisitor.UNIT);
		if (targetUnit == null) {
			return false;
		}
		if (!this.lightningName.isEmpty()) {
			simulation.createLightning(caster, War3ID.fromString(this.lightningName), targetUnit,
					this.graphicDuration);
		}
		simulation.createTemporarySpellEffectOnUnit(targetUnit, getAlias(), CEffectType.TARGET);
		if (targetUnit.isMagicImmune()) {
			return false;
		}
		targetUnit.damage(simulation, caster, false, true, CAttackType.SPELLS, CDamageType.UNIVERSAL,
				CWeaponSoundTypeJass.WHOKNOWS.name(), this.damage);
		return false;
	}
}
