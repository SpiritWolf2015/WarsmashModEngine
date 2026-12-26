package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl;

import java.util.List;

import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.CAbilityType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.impl.CAbilityTypeColdArrows;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.impl.CAbilityTypeColdArrowsLevelData;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.replacement.CUnitAttackReplacementEffect;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;

/** 职责：自动施法箭的能力类型定义，逐等级读取 DataA 额外伤害、Cost 法力消耗与目标类型，并把该技能的指令 id 传给能力；
 * 投射物美术、速度、弧度与追踪标志来自 Units\*AbilityFunc.txt 的 Profile 表，由合并后的能力编辑器对象读取。 */
public class CAbilityTypeDefinitionColdArrows extends AbstractCAbilityTypeDefinition<CAbilityTypeColdArrowsLevelData> {
	private final int autoCastOnOrderId;
	private final int autoCastOffOrderId;
	private final int targetOrderId;

	/** 无参形态沿用寒冰箭的指令 id，保持既有 AHca 注册路径不变。 */
	public CAbilityTypeDefinitionColdArrows() {
		this(OrderIds.coldarrows, OrderIds.uncoldarrows, OrderIds.coldarrowstarg);
	}

	public CAbilityTypeDefinitionColdArrows(final int autoCastOnOrderId, final int autoCastOffOrderId,
			final int targetOrderId) {
		this.autoCastOnOrderId = autoCastOnOrderId;
		this.autoCastOffOrderId = autoCastOffOrderId;
		this.targetOrderId = targetOrderId;
	}

	/** 按等级从能力编辑器数据读取数值；字段语义依据 1.27a AbilityMetaData 的 Hca1 与 amcs(Cost)。 */
	@Override
	protected CAbilityTypeColdArrowsLevelData createLevelData(final GameObject abilityEditorData, final int level) {
		return new CAbilityTypeColdArrowsLevelData(getTargetsAllowed(abilityEditorData, level),
				abilityEditorData.getFieldAsFloat(DATA_A + level, 0),
				abilityEditorData.getFieldAsInteger(MANA_COST + level, 0));
	}

	/** 从 AbilityFunc 的 Profile 表装配投射物替换值对象；监听器留空，使单位自身的攻击前监听器链保持原样。 */
	@Override
	protected CAbilityType<?> innerCreateAbilityType(final War3ID alias, final GameObject abilityEditorData,
			final List<CAbilityTypeColdArrowsLevelData> levelData) {
		final CUnitAttackReplacementEffect projectileReplacement = new CUnitAttackReplacementEffect(null,
				abilityEditorData.getFieldAsFloat(PROJECTILE_ARC, 0),
				abilityEditorData.getFieldAsString(PROJECTILE_ART, 0),
				abilityEditorData.getFieldAsBoolean(PROJECTILE_HOMING_ENABLED, 0),
				abilityEditorData.getFieldAsInteger(PROJECTILE_SPEED, 0));
		return new CAbilityTypeColdArrows(alias, abilityEditorData.getFieldAsWar3ID(CODE, -1), levelData,
				this.autoCastOnOrderId, this.autoCastOffOrderId, this.targetOrderId, projectileReplacement);
	}

}
