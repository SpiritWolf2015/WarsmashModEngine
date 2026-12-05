package com.etheller.warsmash.util;

public class Interpolator {
	public static void interpolateScalar(final float[] out, final float[] a, final float[] b, final float[] c,
			final float[] d, final float t, final int type) {
				{
			final Object _sw35 = type;
				if ((((Number) _sw35).intValue() == 0)) {
					 {
								out[0] = a[0];

							}

				}
				else if ((((Number) _sw35).intValue() == 1)) {
					 {
								out[0] = RenderMathUtils.lerp(a[0], d[0], t);

							}

				}
				else if ((((Number) _sw35).intValue() == 2)) {
					 {
								out[0] = RenderMathUtils.hermite(a[0], b[0], c[0], d[0], t);

							}

				}
				else if ((((Number) _sw35).intValue() == 3)) {
					 {
								out[0] = RenderMathUtils.bezier(a[0], b[0], c[0], d[0], t);

							}

				}
		}
	}

	public static void interpolateVector(final float[] out, final float[] a, final float[] b, final float[] c,
			final float[] d, final float t, final int type) {
				{
			final Object _sw34 = type;
				if ((((Number) _sw34).intValue() == 0)) {
					 {
								System.arraycopy(a, 0, out, 0, a.length);

							}

				}
				else if ((((Number) _sw34).intValue() == 1)) {
					 {
								out[0] = RenderMathUtils.lerp(a[0], d[0], t);
								out[1] = RenderMathUtils.lerp(a[1], d[1], t);
								out[2] = RenderMathUtils.lerp(a[2], d[2], t);

							}

				}
				else if ((((Number) _sw34).intValue() == 2)) {
					 {
								out[0] = RenderMathUtils.hermite(a[0], b[0], c[0], d[0], t);
								out[1] = RenderMathUtils.hermite(a[1], b[1], c[1], d[1], t);
								out[2] = RenderMathUtils.hermite(a[2], b[2], c[2], d[2], t);

							}

				}
				else if ((((Number) _sw34).intValue() == 3)) {
					 {
								out[0] = RenderMathUtils.bezier(a[0], b[0], c[0], d[0], t);
								out[1] = RenderMathUtils.bezier(a[1], b[1], c[1], d[1], t);
								out[2] = RenderMathUtils.bezier(a[2], b[2], c[2], d[2], t);

							}

				}
		}
	}

	public static void interpolateQuaternion(final float[] out, final float[] a, final float[] b, final float[] c,
			final float[] d, final float t, final int type) {
				{
			final Object _sw33 = type;
				if ((((Number) _sw33).intValue() == 0)) {
					 {
								System.arraycopy(a, 0, out, 0, a.length);

							}

				}
				else if ((((Number) _sw33).intValue() == 1)) {
					 {
								RenderMathUtils.slerp(out, a, d, t);

							}

				}
				else if ((((Number) _sw33).intValue() == 2) || (((Number) _sw33).intValue() == 3)) {
					 {
								RenderMathUtils.sqlerp(out, a, b, c, d, t);

							}

				}
		}
	}
}
