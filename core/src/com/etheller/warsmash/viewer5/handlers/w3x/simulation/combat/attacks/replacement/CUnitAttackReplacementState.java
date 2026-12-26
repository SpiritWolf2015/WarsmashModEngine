package com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.replacement;

import java.util.EnumMap;
import java.util.Map;

/** 职责：按优先级维护单位当前的攻击替换效果，只保留唯一生效效果供 CUnit 挂到每个 CUnitAttack。
 * 裁决顺序固定为枚举声明顺序（AUTOCAST 最高、NOPRIORITY 最低），不依赖可变的优先级数值，以维持 20 Hz 锁步确定性。 */
public class CUnitAttackReplacementState {
	private final Map<CUnitAttackReplacementPriority, CUnitAttackReplacementEffect> effects = new EnumMap<>(
			CUnitAttackReplacementPriority.class);
	private CUnitAttackReplacementEffect effective;

	/** 登记或覆盖某优先级的效果；传入 null 等价于移除该优先级，随后重新裁决生效效果。 */
	public void set(final CUnitAttackReplacementPriority priority, final CUnitAttackReplacementEffect effect) {
		if (effect == null) {
			this.effects.remove(priority);
		} else {
			this.effects.put(priority, effect);
		}
		recomputeEffective();
	}

	/** 移除某优先级的效果，剩余效果按优先级回落，全空时生效效果为 null。 */
	public void remove(final CUnitAttackReplacementPriority priority) {
		this.effects.remove(priority);
		recomputeEffective();
	}

	public CUnitAttackReplacementEffect getEffective() {
		return this.effective;
	}

	private void recomputeEffective() {
		this.effective = null;
		for (final CUnitAttackReplacementPriority priority : CUnitAttackReplacementPriority.values()) {
			final CUnitAttackReplacementEffect effect = this.effects.get(priority);
			if (effect != null) {
				this.effective = effect;
				return;
			}
		}
	}
}
