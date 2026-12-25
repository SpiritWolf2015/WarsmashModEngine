package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.undead.deathknight;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilityNoTargetSpellBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util.CBuffTimedLife;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityFields;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbstractCAbilityTypeDefinition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CommandStringErrorKeys;

/** 职责：死亡骑士「操纵死尸」的近似移植，收集范围内非英雄尸体并创建同类型单位、挂定时生命 buff。本项目 CUnit 缺
 * `resurrectAsAnimatedCorpse` / `markTakenBySpell` / `setInvulnerableSource` 与无敌来源常量，也没有野怪自动施法钩子，
 * 因此不复活尸体本身、不改归属与无敌状态、不实现 `CCreepCastAbility` 接口，属近似移植。 */
public class CAbilityAnimateDead extends CAbilityNoTargetSpellBase {
	private int numberOfCorpsesRaised;
	private float areaOfEffect;
	private War3ID buffId;

	public CAbilityAnimateDead(final int handleId, final War3ID alias) {
		super(handleId, alias);
	}

	@Override
	public int getBaseOrderId() {
		return OrderIds.animatedead;
	}

	/** 从能力编辑器数据读取 DataA 尸体数量上限、Area 作用范围与标记 buff，数值完全由 SLK 字段驱动。 */
	@Override
	public void populateData(final GameObject worldEditorAbility, final int level) {
		this.numberOfCorpsesRaised = worldEditorAbility.getFieldAsInteger(AbilityFields.DATA_A + level, 0);
		this.areaOfEffect = worldEditorAbility.getFieldAsFloat(AbilityFields.AREA_OF_EFFECT + level, 0);
		this.buffId = AbstractCAbilityTypeDefinition.getBuffId(worldEditorAbility, level);
	}

	/** 按施法者周围范围收集尸体；遍历顺序由仿真的范围枚举决定，不引入随机数。 */
	private List<CUnit> findCorpses(final CSimulation simulation, final CUnit caster) {
		final List<CUnit> corpses = new ArrayList<>();
		simulation.getWorldCollision().enumCorpsesInRange(caster.getX(), caster.getY(), this.areaOfEffect,
				new CAnimateDeadCorpseEnum(simulation, caster, getTargetsAllowed(), this.numberOfCorpsesRaised,
						corpses));
		return corpses;
	}

	/** 物品形态下附近无可用尸体时拒绝施放，沿用原版的命令错误提示口径。 */
	@Override
	protected void innerCheckCanUseSpell(final CSimulation game, final CUnit unit, final int orderId,
			final AbilityActivationReceiver receiver) {
		if ((getItem() != null) && findCorpses(game, unit).isEmpty()) {
			receiver.activationCheckFailed(CommandStringErrorKeys.THERE_ARE_NO_USABLE_CORPSES_NEARBY);
			return;
		}
		super.innerCheckCanUseSpell(game, unit, orderId, receiver);
	}

	/** 按收集到的尸体创建同类型单位、挂定时生命 buff 并播放特效；不改动尸体与施法者状态。 */
	@Override
	public boolean doEffect(final CSimulation simulation, final CUnit caster, final AbilityTarget target) {
		for (final CUnit corpse : findCorpses(simulation, caster)) {
			final CUnit raised = simulation.createUnitSimple(corpse.getTypeId(), caster.getPlayerIndex(),
					corpse.getX(), corpse.getY(), caster.getFacing());
			if (raised != null) {
				raised.add(simulation, new CBuffTimedLife(simulation.getHandleIdAllocator().createId(), this.buffId,
						getDuration(), false));
				simulation.createTemporarySpellEffectOnUnit(raised, getAlias(), CEffectType.SPECIAL);
			}
		}
		simulation.createTemporarySpellEffectOnUnit(caster, getAlias(), CEffectType.CASTER);
		return false;
	}
}
