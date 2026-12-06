package com.etheller.warsmash.util;

public interface QuadtreeIntersector<T> {
	/** 处理相交器找到相交对象时的行为，返回 true 表示应停止相交检测且不再处理后续对象。@param intersectingObject 为相交对象，@return 返回是否停止 */
	boolean onIntersect(T intersectingObject);
}
