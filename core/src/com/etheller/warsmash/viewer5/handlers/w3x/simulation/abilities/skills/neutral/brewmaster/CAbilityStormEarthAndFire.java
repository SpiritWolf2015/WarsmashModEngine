package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.brewmaster;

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

/** 职责：熊猫酒仙「火土风暴」的近似移植，按 DataA 列出的三种单位类型在施法者周围召唤元素精灵并挂定时生命 buff。原版施法者隐藏无敌、
 * 分身结束时按最后存活精灵位置归位、精灵全灭则施法者阵亡的机制均未实现；本项目缺单位隐藏与重定位相关接口，属近似移植。 */
public class CAbilityStormEarthAndFire extends CAbilityNoTargetSpellBase {
	private static final double SPIRIT_ANGLE_OFFSET = StrictMath.toRadians(90);

	private final List<War3ID> spiritTypes = new ArrayList<>();
	private War3ID buffId;
	private float areaOfEffect;

	public CAbilityStormEarthAndFire(final int handleId, final War3ID alias) {
		super(handleId, alias);
	}

	@Override
	public int getBaseOrderId() {
		return OrderIds.elementalfury;
	}

	/** 从能力编辑器数据读取 DataA 的三个精灵单位类型、标记 buff 与 Area 分布半径，数值完全由 SLK 字段驱动。 */
	@Override
	public void populateData(final GameObject worldEditorAbility, final int level) {
		this.spiritTypes.clear();
		for (int i = 0; i < 3; i++) {
			final String type = worldEditorAbility.getFieldAsString(AbilityFields.DATA_A + level, i);
			if ((type != null) && (type.length() == 4)) {
				this.spiritTypes.add(War3ID.fromString(type));
			}
		}
		this.buffId = AbstractCAbilityTypeDefinition.getBuffId(worldEditorAbility, level);
		this.areaOfEffect = worldEditorAbility.getFieldAsFloat(AbilityFields.AREA_OF_EFFECT + level, 0);
	}

	/** 按施法者朝向等角分布召唤精灵，逐个挂定时生命 buff 与特效；不引入随机数，角度只由施法者朝向与固定偏移决定。 */
	@Override
	public boolean doEffect(final CSimulation simulation, final CUnit caster, final AbilityTarget target) {
		final float facingRad = (float) StrictMath.toRadians(caster.getFacing());
		final int count = this.spiritTypes.size();
		for (int i = 0; i < count; i++) {
			final double angle = (facingRad + SPIRIT_ANGLE_OFFSET) - ((2 * Math.PI * i) / count);
			final float x = caster.getX() + (float) (StrictMath.cos(angle) * this.areaOfEffect);
			final float y = caster.getY() + (float) (StrictMath.sin(angle) * this.areaOfEffect);
			final CUnit spirit = simulation.createUnitSimple(this.spiritTypes.get(i), caster.getPlayerIndex(), x, y,
					caster.getFacing());
			if (spirit == null) {
				continue;
			}
			spirit.add(simulation, new CBuffTimedLife(simulation.getHandleIdAllocator().createId(), this.buffId,
					getDuration(), false));
			simulation.createTemporarySpellEffectOnUnit(spirit, getAlias(), CEffectType.SPECIAL);
		}
		return false;
	}
}
