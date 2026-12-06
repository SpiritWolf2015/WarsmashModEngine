package com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttack;

public interface IncomingAttackInterceptor {
	/** 攻击即将发射时调用，返回 false 表示投射物不会发出。@param attackingUnit 为攻击单位，@param attack 为攻击，@param targetWidth 为目标宽度，@return 返回是否发出
	 */
	boolean onLaunch(CUnit attackingUnit, CUnitAttack attack, CWidget targetWidth);
}
