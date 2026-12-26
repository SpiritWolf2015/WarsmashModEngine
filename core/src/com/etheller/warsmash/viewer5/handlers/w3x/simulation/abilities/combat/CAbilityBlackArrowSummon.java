package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.combat;

import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitClassification;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilityPassiveSpellBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util.CBuffBlackArrowMark;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityFields;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbstractCAbilityTypeDefinition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackPreDamageListenerPriority;

/** 职责：黑暗之球 / 黑暗之箭的击杀召唤被动（ANbs），按 1.27a AbilityData 字段接线。
 * DataA 为攻击附带伤害，DataB 为召唤数量，DataC 为召唤单位持续时间，UnitID1 为黑暗之奴，
 * BuffID1 为尸体标记，Dur1 为标记时长；命中后给可留尸体的目标挂标记，标记存在期间死亡即在尸体位置召唤。
 * 未复刻「抗性皮肤」「6 级野怪」等额外免疫判据，属近似边界。 */
public class CAbilityBlackArrowSummon extends CAbilityPassiveSpellBase {
	private static final float DEFAULT_MARK_DURATION = 2f;
	private float bonusDamage;
	private int summonCount;
	private float summonDuration;
	private War3ID summonUnitId;
	private War3ID markBuffId;
	private War3ID summonedBuffId;
	private CBlackArrowAttackListener listener;

	public CAbilityBlackArrowSummon(final int handleId, final War3ID alias) {
		super(handleId, alias, alias);
	}

	/** 逐等级读取能力编辑器字段；数值全部来自资产，不在此硬编码技能数值。 */
	@Override
	public void populateData(final GameObject worldEditorAbility, final int level) {
		this.bonusDamage = worldEditorAbility.getFieldAsFloat(AbilityFields.DATA_A + level, 0);
		this.summonCount = worldEditorAbility.getFieldAsInteger(AbilityFields.DATA_B + level, 0);
		this.summonDuration = worldEditorAbility.getFieldAsFloat(AbilityFields.DATA_C + level, 0);
		this.summonUnitId = worldEditorAbility.getFieldAsWar3ID(AbilityFields.UNIT_ID + level, 0);
		this.markBuffId = AbstractCAbilityTypeDefinition.getBuffId(worldEditorAbility, level);
		this.summonedBuffId = AbstractCAbilityTypeDefinition.getBuffId(worldEditorAbility, level, 1);
		if (this.summonedBuffId == War3ID.NONE) {
			this.summonedBuffId = this.markBuffId;
		}
	}

	/** 挂载攻击前伤害与攻击后标记的同一个监听器。 */
	@Override
	public void onAdd(final CSimulation game, final CUnit unit) {
		this.listener = new CBlackArrowAttackListener(this);
		unit.addPreDamageListener(CUnitAttackPreDamageListenerPriority.STACKING, this.listener);
		unit.addPostDamageListener(this.listener);
	}

	/** 移除监听器，避免能力被移除后仍对攻击生效。 */
	@Override
	public void onRemove(final CSimulation game, final CUnit unit) {
		if (this.listener != null) {
			unit.removePreDamageListener(CUnitAttackPreDamageListenerPriority.STACKING, this.listener);
			unit.removePostDamageListener(this.listener);
			this.listener = null;
		}
	}

	/** 攻击结算后处理：能留下尸体的目标死亡时直接召唤，否则挂上随死亡触发的标记 buff。 */
	public void onAttackHit(final CSimulation simulation, final CUnit attacker, final AbilityTarget target) {
		final CUnit targetUnit = target.visit(AbilityTargetVisitor.UNIT);
		if ((targetUnit == null) || !canRaise(targetUnit)) {
			return;
		}
		float markDuration = getDuration();
		if (markDuration <= 0) {
			markDuration = DEFAULT_MARK_DURATION;
		}
		final CBuffBlackArrowMark mark = new CBuffBlackArrowMark(
				simulation.getHandleIdAllocator().createId(), this.markBuffId, markDuration,
				this.summonUnitId, this.summonCount, this.summonDuration, attacker.getPlayerIndex(),
				this.summonedBuffId);
		if (targetUnit.isDead()) {
			mark.summonFrom(simulation, targetUnit);
		} else {
			targetUnit.add(simulation, mark);
		}
	}

	/** 与原版一致地排除建筑、英雄、召唤物与魔法免疫目标；抗性皮肤等判据无对应接口，留作近似边界。 */
	private boolean canRaise(final CUnit targetUnit) {
		return (this.summonUnitId != War3ID.NONE) && !targetUnit.isBuilding() && !targetUnit.isHero()
				&& !targetUnit.getClassifications().contains(CUnitClassification.SUMMONED)
				&& !targetUnit.isMagicImmune();
	}

	public float getBonusDamage() {
		return this.bonusDamage;
	}

	public int getSummonCount() {
		return this.summonCount;
	}

	public float getSummonDuration() {
		return this.summonDuration;
	}

	public War3ID getSummonUnitId() {
		return this.summonUnitId;
	}

	public War3ID getMarkBuffId() {
		return this.markBuffId;
	}

	public War3ID getSummonedBuffId() {
		return this.summonedBuffId;
	}
}
