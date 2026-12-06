package com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;

public interface CBehavior {
	/** 执行当前命令的一步游戏模拟，然后返回本次更新周期后该单位的下一个行为。@return 返回下一个行为
	 */
	CBehavior update(CSimulation game);

	void begin(CSimulation game);

	void end(CSimulation game, boolean interrupted);

	int getHighlightOrderId();
	
	boolean interruptable();
	
	CBehaviorCategory getBehaviorCategory();

	public <T> T visit(CBehaviorVisitor<T> visitor);
}
