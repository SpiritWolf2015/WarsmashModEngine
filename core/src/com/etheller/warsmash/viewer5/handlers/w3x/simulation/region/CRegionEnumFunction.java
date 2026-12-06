package com.etheller.warsmash.viewer5.handlers.w3x.simulation.region;

public interface CRegionEnumFunction {
	/** 对区域执行操作，返回 true 表示应停止执行。@param region 为区域，@return 返回是否停止
	 */
	boolean call(CRegion region);
}
