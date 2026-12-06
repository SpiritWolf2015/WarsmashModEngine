package com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackListener;

public interface CBehaviorAttackListener extends CUnitAttackListener {

	// 对这个函数，返回当前攻击行为以继续攻击，
	// 否则返回其它行为以中断它
	CBehavior onFirstUpdateAfterBackswing(CBehaviorAttack currentAttackBehavior);

	CBehavior onFinish(CSimulation game, final CUnit finishingUnit);

	CBehaviorAttackListener DO_NOTHING = new CBehaviorAttackListenerAnon701();
}
