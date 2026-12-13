package com.etheller.warsmash.util;

import com.badlogic.gdx.math.Rectangle;

/** 职责：为四叉树测试提供带包围盒的可识别对象。 */
public class QuadtreeTestThing {
	String name;
	Rectangle bounds;

	public QuadtreeTestThing(final String name, final Rectangle bounds) {
		this.name = name;
		this.bounds = bounds;
	}
}
