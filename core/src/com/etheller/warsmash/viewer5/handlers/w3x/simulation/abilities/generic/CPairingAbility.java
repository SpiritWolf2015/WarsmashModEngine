package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic;

import java.util.Set;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

public interface CPairingAbility {

	// 查找配对单位的方法
	Set<CUnit> findPairUnits(CSimulation game, CUnit caster);
	
	// Methods to identify partner unit(s)
	War3ID getPairAbilityCode(CSimulation game, CUnit caster);
	
	War3ID getPairUnitID(CSimulation game, CUnit caster);
	
	float getPairSearchRadius(CSimulation game, CUnit caster);

	// 判定目标选取方式的方法
	boolean autoTargetParter(CSimulation game, CUnit caster);
	
	int maxPartners(CSimulation game, CUnit caster); // 仅当 autoTargetParter 为 false 时才可能只有一个
	
	//Internal order to give to casting unit (generally used if auto targeting a partner. Not always needed)
	Integer getPairOrderId(CSimulation game, CUnit caster);

	Integer getPairOffOrderId(CSimulation game, CUnit caster);
	
	// 可选地发送给配对单位的订单
	boolean orderPairedUnit(CSimulation game, CUnit caster);
	
	Integer orderPairedUnitOrderId(CSimulation game, CUnit caster);

	Integer orderPairedUnitOffOrderId(CSimulation game, CUnit caster);
	
	
}
