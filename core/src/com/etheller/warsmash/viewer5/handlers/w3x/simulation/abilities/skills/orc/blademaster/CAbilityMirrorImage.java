package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.orc.blademaster;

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

/** 职责：剑圣「镜像」的近似移植，按 DataA 数量在施法者周围创建同类型单位并挂定时生命 buff，落点角度用种子随机决定。原版的清除
 * buff、施法者隐藏无敌与随机归位、幻象属性/技能/物品复制、投射物飞行与再次施法清理旧镜像均未实现；本项目缺幻象与隐藏接口，
 * 属近似移植。 */
public class CAbilityMirrorImage extends CAbilityNoTargetSpellBase {
	private static final float SPREAD = 128;

	private int numberOfImages;
	private War3ID buffId;

	public CAbilityMirrorImage(final int handleId, final War3ID alias) {
		super(handleId, alias);
	}

	@Override
	public int getBaseOrderId() {
		return OrderIds.mirrorimage;
	}

	/** 从能力编辑器数据读取 DataA 镜像数量与标记 buff，数值完全由 SLK 字段驱动。 */
	@Override
	public void populateData(final GameObject worldEditorAbility, final int level) {
		this.numberOfImages = worldEditorAbility.getFieldAsInteger(AbilityFields.DATA_A + level, 0);
		this.buffId = AbstractCAbilityTypeDefinition.getBuffId(worldEditorAbility, level);
	}

	/** 按种子随机起始角等角分布创建镜像单位并挂定时生命 buff；随机数仍取仿真的种子随机，不引入墙钟或线程调度。 */
	@Override
	public boolean doEffect(final CSimulation simulation, final CUnit caster, final AbilityTarget target) {
		simulation.createTemporarySpellEffectOnUnit(caster, getAlias(), CEffectType.SPECIAL);
		final int count = Math.max(0, this.numberOfImages);
		if (count == 0) {
			return false;
		}
		final double startAngle = simulation.getSeededRandom().nextDouble() * 2 * StrictMath.PI;
		for (int i = 0; i < count; i++) {
			final double angle = startAngle + ((2 * StrictMath.PI * i) / count);
			final float x = caster.getX() + (float) (StrictMath.cos(angle) * SPREAD);
			final float y = caster.getY() + (float) (StrictMath.sin(angle) * SPREAD);
			final CUnit image = simulation.createUnitSimple(caster.getTypeId(), caster.getPlayerIndex(), x, y,
					caster.getFacing());
			if (image != null) {
				image.add(simulation, new CBuffTimedLife(simulation.getHandleIdAllocator().createId(), this.buffId,
						getDuration(), false));
			}
		}
		return false;
	}
}
