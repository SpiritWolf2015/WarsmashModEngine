package com.etheller.warsmash.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Quaternion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

import org.junit.jupiter.api.Test;

/** 职责：用边界、端点与等价类断言覆盖不依赖图形上下文的数学与缓冲区工具。 */
public class RenderMathUtilsTest {

	@Test
	public void scalarHelpersRespectBoundariesAndEndpoints() {
		assertEquals(-2f, RenderMathUtils.clamp(-5f, -2f, 2f), 0f);
		assertEquals(0.5f, RenderMathUtils.clamp(0.5f, -2f, 2f), 0f);
		assertEquals(2f, RenderMathUtils.clamp(9f, -2f, 2f), 0f);
		assertEquals(2f, RenderMathUtils.lerp(2f, 6f, 0f), 0f);
		assertEquals(4f, RenderMathUtils.lerp(2f, 6f, 0.5f), 0f);
		assertEquals(6f, RenderMathUtils.lerp(2f, 6f, 1f), 0f);

		assertEquals(1f, RenderMathUtils.hermite(1f, 2f, 3f, 4f, 0f), 0.0001f);
		assertEquals(4f, RenderMathUtils.hermite(1f, 2f, 3f, 4f, 1f), 0.0001f);
		assertEquals(2.375f, RenderMathUtils.hermite(1f, 2f, 3f, 4f, 0.5f), 0.0001f);
		assertEquals(1f, RenderMathUtils.bezier(1f, 2f, 3f, 4f, 0f), 0.0001f);
		assertEquals(4f, RenderMathUtils.bezier(1f, 2f, 3f, 4f, 1f), 0.0001f);
		assertEquals(2.5f, RenderMathUtils.bezier(1f, 2f, 3f, 4f, 0.5f), 0.0001f);
		assertEquals(3f, RenderMathUtils.randomInRange(3f, 3f), 0f);
	}

	@Test
	public void slerpKeepsEndpointsAndChoosesShortestPath() {
		final float[] out = new float[4];
		final float[] identity = new float[] { 0f, 0f, 0f, 1f };
		final float[] opposite = new float[] { 0f, 0f, 0f, -1f };
		assertSame(out, RenderMathUtils.slerp(out, identity, opposite, 0.5f));
		assertEquals(1f, out[3], 0.0001f);
		assertEquals(0f, out[2], 0.0001f);

		final float half = (float) Math.sin(Math.PI / 4);
		final float[] quarter = new float[] { 0f, 0f, half, half };
		RenderMathUtils.slerp(out, identity, quarter, 0f);
		assertEquals(0f, out[2], 0.0001f);
		assertEquals(1f, out[3], 0.0001f);
		RenderMathUtils.slerp(out, identity, quarter, 1f);
		assertEquals(half, out[2], 0.0001f);
		assertEquals(half, out[3], 0.0001f);
		RenderMathUtils.slerp(out, identity, quarter, 0.5f);
		assertEquals((float) Math.sin(Math.PI / 8), out[2], 0.0001f);
		assertEquals((float) Math.cos(Math.PI / 8), out[3], 0.0001f);

		assertSame(out, RenderMathUtils.sqlerp(out, quarter, quarter, quarter, quarter, 0.3f));
		assertEquals(half, out[2], 0.0001f);
		assertEquals(half, out[3], 0.0001f);
	}

	@Test
	public void quaternionRotationAndCompositionAreEquivalent() {
		final Quaternion identity = new Quaternion(0f, 0f, 0f, 1f);
		final Quaternion out = new Quaternion();
		assertSame(out, RenderMathUtils.rotateX(out, identity, 0f));
		assertEquals(0f, out.x, 0f);
		assertEquals(0f, out.y, 0f);
		assertEquals(0f, out.z, 0f);
		assertEquals(1f, out.w, 0f);
		RenderMathUtils.rotateY(out, identity, 0f);
		assertEquals(1f, out.w, 0f);
		RenderMathUtils.rotateZ(out, identity, (float) Math.PI);
		assertEquals(0f, out.x, 0.0001f);
		assertEquals(0f, out.y, 0.0001f);
		assertEquals(1f, out.z, 0.0001f);
		assertEquals(0f, out.w, 0.0001f);

		final Quaternion composed = new Quaternion();
		final Quaternion expected = new Quaternion().set(identity).mul(out);
		RenderMathUtils.mul(composed, identity, out);
		assertEquals(expected.x, composed.x, 0.0001f);
		assertEquals(expected.y, composed.y, 0.0001f);
		assertEquals(expected.z, composed.z, 0.0001f);
		assertEquals(expected.w, composed.w, 0.0001f);
	}

	@Test
	public void matrixCompositionAndTransformsPreserveIdentity() {
		final Matrix4 left = new Matrix4().translate(1f, 2f, 3f);
		final Matrix4 right = new Matrix4().scale(2f, 2f, 2f);
		final Matrix4 dest = new Matrix4();
		final Matrix4 expected = new Matrix4().set(left).mul(right);
		RenderMathUtils.mul(dest, left, right);
		assertArrayEquals(expected.val, dest.val, 0f);

		final Matrix4 out = new Matrix4();
		RenderMathUtils.fromRotationTranslationScale(new Quaternion(0f, 0f, 0f, 1f), new Vector3(2f, 3f, 4f),
				new Vector3(1f, 1f, 1f), out);
		assertEquals(2f, out.val[Matrix4.M03], 0.0001f);
		assertEquals(3f, out.val[Matrix4.M13], 0.0001f);
		assertEquals(4f, out.val[Matrix4.M23], 0.0001f);
		assertEquals(1f, out.val[Matrix4.M33], 0.0001f);

		RenderMathUtils.fromRotationTranslationScaleOrigin(new Quaternion(0f, 0f, 0f, 1f), new Vector3(),
				new Vector3(1f, 1f, 1f), out, new Vector3(1f, 2f, 3f));
		assertEquals(0f, out.val[Matrix4.M03], 0.0001f);
		assertEquals(0f, out.val[Matrix4.M13], 0.0001f);
		assertEquals(0f, out.val[Matrix4.M23], 0.0001f);
		assertEquals(1f, out.val[Matrix4.M00], 0.0001f);
	}

	@Test
	public void projectionMatricesUseFiniteAndInfiniteFarBranches() {
		final Matrix4 out = new Matrix4();
		final float f = 1f / (float) Math.tan(1f);
		assertSame(out, RenderMathUtils.perspective(out, 2f, 2f, 1f, 10f));
		assertEquals(f / 2f, out.val[Matrix4.M00], 0.0001f);
		assertEquals(f, out.val[Matrix4.M11], 0.0001f);
		assertEquals((10f + 1f) / (1f - 10f), out.val[Matrix4.M22], 0.0001f);
		assertEquals((2f * 10f * 1f) / (1f - 10f), out.val[Matrix4.M23], 0.0001f);
		assertEquals(-1f, out.val[Matrix4.M32], 0.0001f);
		assertEquals(0f, out.val[Matrix4.M33], 0.0001f);

		RenderMathUtils.perspective(out, 2f, 2f, 1f, Float.POSITIVE_INFINITY);
		assertEquals(-1f, out.val[Matrix4.M22], 0.0001f);
		assertEquals(-2f, out.val[Matrix4.M23], 0.0001f);

		RenderMathUtils.ortho(out, -2f, 2f, -4f, 4f, 1f, 9f);
		assertEquals(0.5f, out.val[Matrix4.M00], 0.0001f);
		assertEquals(0.25f, out.val[Matrix4.M11], 0.0001f);
		assertEquals(-0.25f, out.val[Matrix4.M22], 0.0001f);
		assertEquals(0f, out.val[Matrix4.M03], 0.0001f);
		assertEquals(0f, out.val[Matrix4.M13], 0.0001f);
		assertEquals(-1.25f, out.val[Matrix4.M23], 0.0001f);
		assertEquals(1f, out.val[Matrix4.M33], 0.0001f);
	}

	@Test
	public void planeUtilitiesAndVisibilityTestsAgree() {
		final Vector4 plane = new Vector4(2f, 0f, 0f, 4f);
		final Vector4 normalized = new Vector4();
		RenderMathUtils.normalizePlane(normalized, plane);
		assertEquals(1f, normalized.x, 0.0001f);
		assertEquals(2f, normalized.w, 0.0001f);
		assertEquals(6f, RenderMathUtils.distanceToPlane(normalized, new Vector3(4f, 0f, 0f)), 0.0001f);
		assertEquals(6f, RenderMathUtils.distanceToPlane3(normalized, 4f, 1f, 2f), 0.0001f);
		assertEquals(4f, RenderMathUtils.distance2Plane2(normalized, 2f, 3f), 0.0001f);

		final Vector4[] planes = new Vector4[6];
		for (int i = 0; i < planes.length; i++) {
			planes[i] = new Vector4();
		}
		RenderMathUtils.unpackPlanes(planes, new Matrix4());
		assertEquals(1f, planes[0].x, 0.0001f);
		assertEquals(1f, planes[0].w, 0.0001f);
		assertEquals(-1f, planes[1].x, 0.0001f);
		assertEquals(1f, planes[1].w, 0.0001f);

		final Vector4[] rejecting = new Vector4[6];
		for (int i = 0; i < rejecting.length; i++) {
			rejecting[i] = new Vector4(0f, 0f, 0f, 1f);
		}
		rejecting[3] = new Vector4(-1f, 0f, 0f, -100f);
		assertEquals(3, RenderMathUtils.testCell(rejecting, 0f, 1f, 0f, 1f, -1));
		assertEquals(3, RenderMathUtils.testCell(new ArrayList<>(List.of(rejecting)), 0, 1, 0, 1, -1));
		assertEquals(-1, RenderMathUtils.testCell(planes, -0.1f, 0.1f, -0.1f, 0.1f, -1));
		assertEquals(3, RenderMathUtils.testSphere(rejecting, 200f, 0f, 0f, 1f, -1));
		assertEquals(-1, RenderMathUtils.testSphere(planes, 0f, 0f, 0f, 0.1f, -1));
	}

	@Test
	public void unprojectWithIdentityMatrixMapsViewportCenter() {
		final Vector3 out = new Vector3();
		assertSame(out, RenderMathUtils.unproject(out, new Vector3(5f, 5f, 0.5f), new Matrix4(),
				new Rectangle(0f, 0f, 10f, 10f)));
		assertEquals(0f, out.x, 0.0001f);
		assertEquals(0f, out.y, 0.0001f);
		assertEquals(0f, out.z, 0.0001f);
	}

	@Test
	public void bufferWrappersRoundTripValues() {
		final ByteBuffer bytes = RenderMathUtils.wrap(new byte[] { 1, 2, 3 });
		assertEquals(3, bytes.capacity());
		assertEquals(2, bytes.get(1));

		final FloatBuffer floats = RenderMathUtils.wrap(new float[] { 1.5f, -2.5f });
		assertEquals(2, floats.capacity());
		assertEquals(-2.5f, floats.get(1), 0f);

		final IntBuffer ints = RenderMathUtils.wrap(new int[] { 7, 8, 9 });
		assertEquals(3, ints.capacity());
		assertEquals(9, ints.get(2));

		assertEquals(2, RenderMathUtils.wrapFaces(new int[] { 4, 5 }).capacity());
		assertEquals(5, ((ShortBuffer) RenderMathUtils.wrapFaces(new int[] { 4, 5 })).get(1));
		assertEquals(2, RenderMathUtils.wrapAsBytes(new int[] { 4, 5 }).capacity());
		assertEquals(2, RenderMathUtils.wrap(new short[] { 4, 5 }).capacity());
		assertEquals(2, RenderMathUtils.wrapShort(new short[] { 4, 5 }).capacity() / 2);
		assertEquals(4, RenderMathUtils.wrapPairs(new float[][] { { 1f, 2f }, { 3f, 4f } }).capacity());
		assertEquals(3, RenderMathUtils.wrap(new int[][] { { 1, 2, 3 } }).capacity());

		final List<float[]> vertices = new ArrayList<>();
		assertNull(RenderMathUtils.wrap(vertices));
		vertices.add(new float[] { 1f, 2f });
		vertices.add(new float[] { 3f, 4f });
		assertEquals(4, RenderMathUtils.wrap(vertices).capacity());
		final List<int[]> faces = new ArrayList<>();
		assertNull(RenderMathUtils.wrapFaces(faces));
		faces.add(new int[] { 1, 2, 3 });
		final Buffer faceBuffer = RenderMathUtils.wrapFaces(faces);
		assertNotNull(faceBuffer);
		assertEquals(3, faceBuffer.capacity());
		assertTrue(faceBuffer.capacity() > 0);
	}
}
