package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

public interface CItemEnumFunction {
	/** 对物品执行操作，返回 true 表示应停止执行。@param item 为物品，@return 返回是否停止
	 */
	boolean call(CItem destructable);
}
