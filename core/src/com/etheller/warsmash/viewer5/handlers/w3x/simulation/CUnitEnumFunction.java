package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

public interface CUnitEnumFunction {
	/** 对单位执行操作，返回 true 表示应停止执行。@param unit 为单位，@return 返回是否停止
	 */
	boolean call(CUnit unit);
}
