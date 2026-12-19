package com.etheller.warsmash.viewer5.handlers.mdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.Ray;

import org.junit.jupiter.api.Test;

/** 职责：用内存射线与节点矩阵验证 MDX 盒体/球体相交器的命中与未命中分支。 */
public class IntersectableContractTest {

	private static Ray ray(final float x, final float y, final float z, final float dx, final float dy,
			final float dz) {
		return new Ray(new Vector3(x, y, z), new Vector3(dx, dy, dz));
	}

	@Test
	public void boxIntersectsAndMissesDeclaredRays() {
		final IntersectableBox box = new IntersectableBox(new float[] { -1f, -1f, -1f },
				new float[] { 1f, 1f, 1f });
		final MdxNode node = new MdxNode();
		final Vector3 hit = new Vector3();
		assertTrue(box.checkIntersect(ray(0f, 0f, 5f, 0f, 0f, -1f), node, hit));
		assertEquals(1f, hit.z, 0.0001f);
		assertFalse(box.checkIntersect(ray(10f, 10f, 10f, 1f, 0f, 0f), node, new Vector3()));
	}

	@Test
	public void sphereIntersectsAndMissesDeclaredRays() {
		final IntersectableSphere sphere = new IntersectableSphere(new float[] { 0f, 0f, 0f }, 1f);
		final MdxNode node = new MdxNode();
		final Vector3 hit = new Vector3();
		assertTrue(sphere.checkIntersect(ray(0f, 0f, 5f, 0f, 0f, -1f), node, hit));
		assertEquals(1f, hit.z, 0.0001f);
		assertFalse(sphere.checkIntersect(ray(10f, 10f, 10f, 1f, 0f, 0f), node, new Vector3()));
	}
}
