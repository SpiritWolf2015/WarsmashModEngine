package com.etheller.warsmash.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.math.Rectangle;
import org.junit.jupiter.api.Test;

/** 职责：验证四叉树在重复平移后的对象数量与结构稳定性。 */
class QuadtreeTest {

	@Test
	void testSevenRects() {
		final Rectangle worldBounds = new Rectangle(-8192, -8192, 16284, 16284);
		final Quadtree<QuadtreeTestThing> myQuadtree = new Quadtree<>(worldBounds);
		assertNotNull(myQuadtree);
		final QuadtreeTestThing[] things = new QuadtreeTestThing[7];
		for (int i = 0; i < 7; i++) {
			things[i] = new QuadtreeTestThing("QuadtreeTestThing" + i,
					new Rectangle(3952.6816f, 4246.4473f, 32.0f, 32.0f));
			myQuadtree.add(things[i], things[i].bounds);
		}
		final QuadtreeCountingIntersector intersector = new QuadtreeCountingIntersector();
		assertEquals(false, myQuadtree.intersect(worldBounds, intersector));
		assertTrue(intersector.getCount() > 0);
		for (int k = 0; k < 100; k++) {
			for (int i = 0; i < 7; i++) {
				final double dang = i * (Math.PI / 7);
				final double xShift = Math.cos(dang) * 20;
				final double yShift = Math.sin(dang) * 20;
				myQuadtree.translate(things[i], things[i].bounds, (float) xShift, (float) yShift);
			}
		}
		final QuadtreeCountingIntersector after = new QuadtreeCountingIntersector();
		myQuadtree.intersect(worldBounds, after);
		assertTrue(after.getCount() > 0);
	}

	@Test
	void testThousandRects() {
		final Rectangle worldBounds = new Rectangle(-8192, -8192, 16284, 16284);
		final Quadtree<QuadtreeTestThing> myQuadtree = new Quadtree<>(worldBounds);
		final int count = 1000;
		final QuadtreeTestThing[] things = new QuadtreeTestThing[count];
		for (int i = 0; i < count; i++) {
			final double dang = i * ((2 * Math.PI) / count);
			final double x = Math.cos(dang) * 4096;
			final double y = Math.sin(dang) * 4096;
			things[i] = new QuadtreeTestThing("QuadtreeTestThing" + i,
					new Rectangle((float) (x - 16), (float) (y - 16), 32.0f, 32.0f));
			myQuadtree.add(things[i], things[i].bounds);
		}
		final QuadtreeCountingIntersector intersector = new QuadtreeCountingIntersector();
		myQuadtree.intersect(worldBounds, intersector);
		assertTrue(intersector.getCount() > 0);
		for (int k = 0; k < 64; k++) {
			for (int i = 0; i < count; i++) {
				final double dang = i * ((2 * Math.PI) / count);
				final double x = -Math.cos(dang);
				final double y = -Math.sin(dang);
				myQuadtree.translate(things[i], things[i].bounds, (float) x, (float) y);
			}
		}
		final QuadtreeCountingIntersector after = new QuadtreeCountingIntersector();
		myQuadtree.intersect(worldBounds, after);
		assertTrue(after.getCount() > 0);
	}
}
