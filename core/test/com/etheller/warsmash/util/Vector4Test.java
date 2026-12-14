package com.etheller.warsmash.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.math.Matrix4;

import org.junit.jupiter.api.Test;

/** 职责：验证 4D 向量的构造、链式修改、等价类与距离/点积度量。 */
public class Vector4Test {

	@Test
	public void constructorsAndDefaultValuesAgree() {
		final Vector4 empty = new Vector4();
		assertTrue(empty.idt(Vector4.ZERO));
		assertEquals(0f, empty.x, 0f);
		assertEquals(0f, empty.y, 0f);
		assertEquals(0f, empty.z, 0f);
		assertEquals(0f, empty.w, 0f);

		final Vector4 components = new Vector4(1f, 2f, 3f, 4f);
		final Vector4 copied = new Vector4(components);
		final Vector4 fromArray = new Vector4(new float[] { 1f, 2f, 3f, 4f });
		assertEquals(components, copied);
		assertEquals(components, fromArray);
		assertEquals(components, components.cpy());
		assertEquals(components, new Vector4().set(new float[] { 1f, 2f, 3f, 4f }));
		assertEquals("[1.0, 2.0, 3.0, 4.0]", components.toString());
	}

	@Test
	public void mutatorsReturnThisAndFormAChain() {
		final Vector4 vector = new Vector4();
		assertSame(vector, vector.set(1f, 2f, 3f, 4f));
		assertSame(vector, vector.set(Vector4.ZERO));
		assertSame(vector, vector.add(1f, 2f, 3f, 4f));
		assertSame(vector, vector.add(new Vector4(1f, 1f, 1f, 1f)));
		assertSame(vector, vector.sub(1f, 2f, 3f, 4f));
		assertSame(vector, vector.sub(0.5f));
		assertSame(vector, vector.scl(2f));
		assertSame(vector, vector.scl(new Vector4(1f, 1f, 1f, 1f)));
		assertSame(vector, vector.mulAdd(Vector4.X, 2f));
		assertSame(vector, vector.mulAdd(Vector4.X, Vector4.Y));
		assertSame(vector, vector.setZero());
		assertSame(vector, vector.nor());
		assertSame(vector, vector.limit(2f));
		assertSame(vector, vector.limit2(4f));
		assertSame(vector, vector.setLength(3f));
		assertSame(vector, vector.setLength2(9f));
		assertSame(vector, vector.clamp(1f, 8f));
		assertSame(vector, vector.lerp(Vector4.W, 0.5f));
	}

	@Test
	public void overloadedFormsAreEquivalent() {
		final Vector4 byVector = new Vector4(1f, 2f, 3f, 4f).add(new Vector4(4f, 3f, 2f, 1f));
		final Vector4 byComponents = new Vector4(1f, 2f, 3f, 4f).add(4f, 3f, 2f, 1f);
		assertEquals(byVector, byComponents);

		final Vector4 scaledByVector = new Vector4(1f, 2f, 3f, 4f).scl(new Vector4(2f, 3f, 4f, 5f));
		final Vector4 scaledByComponents = new Vector4(1f, 2f, 3f, 4f).scl(2f, 3f, 4f, 5f);
		assertEquals(scaledByVector, scaledByComponents);

		final Vector4 subtractedByVector = new Vector4(5f, 5f, 5f, 5f).sub(Vector4.X);
		final Vector4 subtractedByComponents = new Vector4(5f, 5f, 5f, 5f).sub(1f, 0f, 0f, 0f);
		assertEquals(subtractedByVector, subtractedByComponents);
	}

	@Test
	public void staticAndInstanceMetricsAgree() {
		final Vector4 a = new Vector4(1f, 2f, 3f, 4f);
		final Vector4 b = new Vector4(4f, 3f, 2f, 1f);
		assertEquals(Vector4.len(1f, 2f, 3f, 4f), a.len(), 0.0001f);
		assertEquals(Vector4.len2(1f, 2f, 3f, 4f), a.len2(), 0.0001f);
		assertEquals(Vector4.dst(1f, 2f, 3f, 4f, 4f, 3f, 2f, 1f), a.dst(b), 0.0001f);
		assertEquals(a.dst(b), a.dst(4f, 3f, 2f, 1f), 0.0001f);
		assertEquals(Vector4.dst2(1f, 2f, 3f, 4f, 4f, 3f, 2f, 1f), a.dst2(b), 0.0001f);
		assertEquals(a.dst2(b), a.dst2(4f, 3f, 2f, 1f), 0.0001f);
		assertEquals(Vector4.dot(1f, 2f, 3f, 4f, 4f, 3f, 2f, 1f), a.dot(b), 0.0001f);
		assertEquals(a.dot(b), a.dot(4f, 3f, 2f, 1f), 0.0001f);
	}

	@Test
	public void zeroUnitAndFuzzyEquivalenceClasses() {
		assertTrue(Vector4.ZERO.isZero());
		assertTrue(Vector4.ZERO.isZero(0.0001f));
		assertFalse(Vector4.X.isZero());
		assertTrue(Vector4.X.isUnit());
		assertFalse(new Vector4(1f, 0f, 0f, 1f).isUnit());
		assertTrue(Vector4.W.isUnit(0.0001f));
		assertTrue(new Vector4(1f, 0f, 0f, 0f).nor().isUnit());
		assertTrue(new Vector4(1f, 2f, 3f, 4f).epsilonEquals(new Vector4(1f, 2f, 3f, 4f), 0f));
		assertTrue(new Vector4(1f, 2f, 3f, 4f).epsilonEquals(1f, 2f, 3f, 4f, 0f));
		assertFalse(new Vector4(1f, 2f, 3f, 4f).epsilonEquals(null, 0f));
		assertNotEquals(Vector4.X, Vector4.Y);
		assertEquals(new Vector4(1f, 2f, 3f, 4f).hashCode(), new Vector4(1f, 2f, 3f, 4f).hashCode());
		assertTrue(Vector4.X.hasSameDirection(Vector4.X));
		assertTrue(Vector4.X.hasOppositeDirection(new Vector4(-1f, 0f, 0f, 0f)));
		assertTrue(Vector4.X.isPerpendicular(Vector4.Y));
	}

	@Test
	public void transformByIdentityMatrixPreservesComponents() {
		final Vector4 vector = new Vector4(1f, 2f, 3f, 4f);
		final Vector4 out = new Vector4();
		assertSame(out, Vector4.transformMat4(out, vector, new Matrix4()));
		assertEquals(vector, out);
	}
}
