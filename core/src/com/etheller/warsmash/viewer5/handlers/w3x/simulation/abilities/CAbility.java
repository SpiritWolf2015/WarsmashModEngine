package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities;

import com.etheller.interpreter.ast.util.CExtensibleHandle;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehavior;

public interface CAbility extends CAbilityView, CExtensibleHandle {
	/* 技能添加到单位时应触发 */
	void onAddDisabled(CSimulation game, CUnit unit);
	
	/* 仅当技能当时未被禁用时，技能添加到单位才应触发 */
	void onAdd(CSimulation game, CUnit unit);

	/* 仅当技能当时未被禁用时，技能从单位移除才应触发 */
	void onRemove(CSimulation game, CUnit unit);

	/* 技能从单位移除时应触发 */
	void onRemoveDisabled(CSimulation game, CUnit unit);

	void onTick(CSimulation game, CUnit unit);

	void onDeath(CSimulation game, CUnit cUnit);

	/* 应对单位类型变化后保留的"永久"技能触发
	 */
	void onSetUnitType(CSimulation game, CUnit cUnit);

	void onCancelFromQueue(CSimulation game, CUnit unit, int orderId);

	/* 返回 false 表示不做任何处理，例如切换自动施法 */
	boolean checkBeforeQueue(CSimulation game, CUnit caster, int orderId, AbilityTarget target);

	CBehavior begin(CSimulation game, CUnit caster, int orderId, CWidget target);

	CBehavior begin(CSimulation game, CUnit caster, int orderId, AbilityPointTarget point);

	CBehavior beginNoTarget(CSimulation game, CUnit caster, int orderId);

	void setDisabled(boolean disabled, CAbilityDisableType type);

	void setIconShowing(boolean iconShowing);

	void setPermanent(boolean permanent);

	void setItemAbility(CItem item, int slot);

	CItem getItem();

}
