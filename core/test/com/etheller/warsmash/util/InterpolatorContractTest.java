package com.etheller.warsmash.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** 职责：用固定浮点数组验证三种插值器在全部类型分派下的输出值与未匹配类型行为。 */
public class InterpolatorContractTest {

	@Test
	public void scalarInterpolatorDispatchesEveryType() {
		final float[] a = { 1f };
		final float[] b = { 2f };
		final float[] c = { 3f };
		final float[] d = { 4f };
		final float[] out = new float[1];
		Interpolator.interpolateScalar(out, a, b, c, d, 0.5f, 0);
		assertEquals(1f, out[0], 0.0001f);
		Interpolator.interpolateScalar(out, a, b, c, d, 0.5f, 1);
		assertEquals(2.5f, out[0], 0.0001f);
		Interpolator.interpolateScalar(out, a, b, c, d, 0.5f, 2);
		assertEquals(2.375f, out[0], 0.0001f);
		Interpolator.interpolateScalar(out, a, b, c, d, 0.5f, 3);
		assertEquals(2.5f, out[0], 0.0001f);
		Interpolator.interpolateScalar(out, a, b, c, d, 0.5f, 9);
		assertEquals(2.5f, out[0], 0.0001f);
	}

	@Test
	public void vectorInterpolatorDispatchesEveryType() {
		final float[] a = { 1f, 2f, 3f };
		final float[] b = { 4f, 5f, 6f };
		final float[] c = { 7f, 8f, 9f };
		final float[] d = { 10f, 11f, 12f };
		final float[] out = new float[3];
		Interpolator.interpolateVector(out, a, b, c, d, 0.5f, 0);
		assertVector(out, 1f, 2f, 3f);
		Interpolator.interpolateVector(out, a, b, c, d, 0.5f, 1);
		assertVector(out, 5.5f, 6.5f, 7.5f);
		Interpolator.interpolateVector(out, a, b, c, d, 0.5f, 2);
		assertVector(out, 5.125f, 6.125f, 7.125f);
		Interpolator.interpolateVector(out, a, b, c, d, 0.5f, 3);
		assertVector(out, 5.5f, 6.5f, 7.5f);
		Interpolator.interpolateVector(out, a, b, c, d, 0.5f, 9);
		assertVector(out, 5.5f, 6.5f, 7.5f);
	}

	@Test
	public void quaternionInterpolatorDispatchesEveryType() {
		final float[] identity = { 0f, 0f, 0f, 1f };
		final float[] orthogonal = { 0f, 0f, 1f, 0f };
		final float[] out = new float[4];
		Interpolator.interpolateQuaternion(out, identity, identity, identity, identity, 0.5f, 0);
		assertQuaternion(out, 0f, 0f, 0f, 1f);
		Interpolator.interpolateQuaternion(out, identity, identity, identity, orthogonal, 0.5f, 1);
		assertQuaternion(out, 0f, 0f, (float) Math.sqrt(0.5), (float) Math.sqrt(0.5));
		Interpolator.interpolateQuaternion(out, identity, identity, identity, identity, 0.5f, 2);
		assertQuaternion(out, 0f, 0f, 0f, 1f);
		Interpolator.interpolateQuaternion(out, identity, identity, identity, identity, 0.5f, 3);
		assertQuaternion(out, 0f, 0f, 0f, 1f);
		Interpolator.interpolateQuaternion(out, identity, identity, identity, identity, 0.5f, 9);
		assertQuaternion(out, 0f, 0f, 0f, 1f);
	}

	private void assertVector(final float[] out, final float x, final float y, final float z) {
		assertEquals(x, out[0], 0.0001f);
		assertEquals(y, out[1], 0.0001f);
		assertEquals(z, out[2], 0.0001f);
	}

	private void assertQuaternion(final float[] out, final float x, final float y, final float z, final float w) {
		assertEquals(x, out[0], 0.0001f);
		assertEquals(y, out[1], 0.0001f);
		assertEquals(z, out[2], 0.0001f);
		assertEquals(w, out[3], 0.0001f);
	}
}
