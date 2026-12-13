package com.etheller.warsmash.util;

/** 职责：统计四叉树相交检测命中的对象数量。 */
public class QuadtreeCountingIntersector implements QuadtreeIntersector<QuadtreeTestThing> {
	private int count;

	public int getCount() {
		return this.count;
	}

	@Override
	public boolean onIntersect(final QuadtreeTestThing intersectingObject) {
		this.count++;
		return false;
	}
}
