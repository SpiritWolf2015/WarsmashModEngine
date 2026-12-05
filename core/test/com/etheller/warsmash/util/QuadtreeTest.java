package com.etheller.warsmash.util;

import org.junit.jupiter.api.Test;

import com.badlogic.gdx.math.Rectangle;

class QuadtreeTest {



	@Test
	void testSevenRects() {
		final Quadtree<QuadtreeTestThing> myQuadtree = new Quadtree<>(new Rectangle(-8192, -8192, 16284, 16284));

		final QuadtreeTestThing[] things = new QuadtreeTestThing[7];
		for (int i = 0; i < 7; i++) {
			things[i] = new QuadtreeTestThing("QuadtreeTestThing" + i, new Rectangle(3952.6816f, 4246.4473f, 32.0f, 32.0f));
			myQuadtree.add(things[i], things[i].bounds);
		}
		for (int k = 0; k < 100; k++) {
			for (int i = 0; i < 7; i++) {
				final double dang = i * (Math.PI / 7);
				final double xShift = Math.cos(dang) * 20;
				final double yShift = Math.sin(dang) * 20;
				myQuadtree.translate(things[i], things[i].bounds, (float) xShift, (float) yShift);
			}
		}
	}

	@Test
	void testThousandRects() {
		final Quadtree<QuadtreeTestThing> myQuadtree = new Quadtree<>(new Rectangle(-8192, -8192, 16284, 16284));

		final int count = 1000;
		final QuadtreeTestThing[] things = new QuadtreeTestThing[count];
		for (int i = 0; i < count; i++) {
			final double dang = i * ((2 * Math.PI) / count);
			final double x = Math.cos(dang) * 4096;
			final double y = Math.sin(dang) * 4096;
			things[i] = new QuadtreeTestThing("QuadtreeTestThing" + i, new Rectangle((float) (x - 16), (float) (y - 16), 32.0f, 32.0f));
			myQuadtree.add(things[i], things[i].bounds);
		}
		for (int k = 0; k < 8192; k++) {
			for (int i = 0; i < count; i++) {
				final double dang = i * ((2 * Math.PI) / count);
				final double x = -Math.cos(dang);
				final double y = -Math.sin(dang);
				myQuadtree.translate(things[i], things[i].bounds, (float) x, (float) y);
			}
		}
	}

}
