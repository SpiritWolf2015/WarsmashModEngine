package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic;

import com.etheller.interpreter.ast.util.CHandle;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.Aliased;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;

public interface CDestructableBuff extends CHandle, Aliased {
	/* 技能添加到单位时应触发 */
	void onAdd(CSimulation game, CDestructable dest);

	/* 技能从单位移除时应触发 */
	void onRemove(CSimulation game, CDestructable dest);

	void onDeath(CSimulation game, CDestructable dest);
	
	int getLevel();

	void setLevel(int level);
}
