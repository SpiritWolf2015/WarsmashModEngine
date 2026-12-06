package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

public interface CDestructableEnumFunction {
	/** 对可破坏物执行操作，返回 true 表示应停止执行。@param destructable 为可破坏物，@return 返回是否停止
	 */
	boolean call(CDestructable destructable);
}
