package com.etheller.warsmash.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.Ray;
import com.etheller.warsmash.datasources.MemoryDataSource;

import org.junit.jupiter.api.Test;

/** 职责：用固定向量、平面、三角形与内存图像验证 util 剩余值对象、几何分派与图像入口的可观察结果。 */
public class UtilRemainingValueObjectContractTest {

	@Test
	public void vector4RemainingPredicatesAndClampKeepContracts() {
		final Vector4 vector = new Vector4(1f, 2f, 3f, 4f);
		assertSame(vector, vector.add(2f));
		assertEquals(3f, vector.x, 0f);
		assertEquals(4f, vector.y, 0f);
		assertEquals(5f, vector.z, 0f);
		assertEquals(6f, vector.w, 0f);
		assertTrue(vector.idt(new Vector4(3f, 4f, 5f, 6f)));
		assertTrue(!vector.idt(Vector4.X));
		assertTrue(new Vector4().nor().isZero());
		assertTrue(new Vector4(0.05f, 0f, 0f, 0f).isZero(0.1f));
		try {
			Vector4.X.isOnLine(new Vector4(2f, 0f, 0f, 0f), 0.0001f);
			fail("Expected UnsupportedOperationException for isOnLine with epsilon");
		}
		catch (final UnsupportedOperationException expected) {
			assertNull(expected.getMessage());
		}
		try {
			Vector4.X.isOnLine(Vector4.Y);
			fail("Expected UnsupportedOperationException for isOnLine");
		}
		catch (final UnsupportedOperationException expected) {
			assertNull(expected.getMessage());
		}
		try {
			Vector4.X.isCollinear(new Vector4(3f, 0f, 0f, 0f), 0.0001f);
			fail("Expected UnsupportedOperationException for isCollinear");
		}
		catch (final UnsupportedOperationException expected) {
			assertNull(expected.getMessage());
		}
		try {
			Vector4.X.isCollinearOpposite(new Vector4(-3f, 0f, 0f, 0f));
			fail("Expected UnsupportedOperationException for isCollinearOpposite");
		}
		catch (final UnsupportedOperationException expected) {
			assertNull(expected.getMessage());
		}
		assertTrue(Vector4.X.isPerpendicular(Vector4.Y, 0.0001f));
		assertTrue(!Vector4.X.isPerpendicular(Vector4.X, 0.0001f));
		assertTrue(Vector4.X.hasSameDirection(new Vector4(3f, 0f, 0f, 0f)));
		assertTrue(!Vector4.X.hasSameDirection(new Vector4(-3f, 0f, 0f, 0f)));
		assertTrue(Vector4.X.hasOppositeDirection(new Vector4(-3f, 0f, 0f, 0f)));
		assertSame(vector, vector.interpolate(Vector4.W, 0.5f, Interpolation.linear));
		assertEquals(1.5f, vector.x, 0f);
		assertEquals(2f, vector.y, 0f);
		assertEquals(2.5f, vector.z, 0f);
		assertEquals(6f, vector.w, 0f);
		assertSame(vector, vector.limit2(4f));
		assertEquals(2f, vector.len(), 0.0001f);
		assertSame(vector, vector.setLength2(9f));
		assertEquals(3f, vector.len(), 0.0001f);
		assertTrue(new Vector4().clamp(1f, 2f).isZero());
		assertEquals(2f, new Vector4(4f, 0f, 0f, 0f).clamp(1f, 2f).len(), 0.0001f);
		assertEquals(2f, new Vector4(0.5f, 0f, 0f, 0f).clamp(2f, 4f).len(), 0.0001f);
		assertEquals(1f, new Vector4(1f, 0f, 0f, 0f).clamp(0.5f, 2f).len(), 0.0001f);
		try {
			Vector4.X.setToRandomDirection();
			fail("Expected UnsupportedOperationException for random direction");
		}
		catch (final UnsupportedOperationException expected) {
			assertNull(expected.getMessage());
		}
	}

	@Test
	public void vector4EqualityAndEpsilonBranchesKeepContracts() {
		final Vector4 base = new Vector4(1f, 2f, 3f, 4f);
		assertTrue(base.equals(base));
		assertTrue(!base.equals(null));
		assertTrue(!base.equals("text"));
		assertTrue(!base.equals(new Vector4(9f, 2f, 3f, 4f)));
		assertTrue(!base.equals(new Vector4(1f, 9f, 3f, 4f)));
		assertTrue(!base.equals(new Vector4(1f, 2f, 9f, 4f)));
		assertTrue(!base.equals(new Vector4(1f, 2f, 3f, 9f)));
		assertTrue(base.equals(new Vector4(1f, 2f, 3f, 4f)));
		assertTrue(!base.epsilonEquals(new Vector4(9f, 2f, 3f, 4f), 0.1f));
		assertTrue(!base.epsilonEquals(new Vector4(1f, 9f, 3f, 4f), 0.1f));
		assertTrue(!base.epsilonEquals(new Vector4(1f, 2f, 9f, 4f), 0.1f));
		assertTrue(!base.epsilonEquals(new Vector4(1f, 2f, 3f, 9f), 0.1f));
		assertTrue(!base.epsilonEquals(9f, 2f, 3f, 4f, 0.1f));
		assertTrue(!base.epsilonEquals(1f, 9f, 3f, 4f, 0.1f));
		assertTrue(!base.epsilonEquals(1f, 2f, 9f, 4f, 0.1f));
		assertTrue(!base.epsilonEquals(1f, 2f, 3f, 9f, 0.1f));
		assertTrue(base.epsilonEquals(1f, 2f, 3f, 4f, 0f));
	}

	@Test
	public void fastNumberFormatAndCellVisibilityKeepResults() {
		assertEquals("0", FastNumberFormat.formatWholeNumber(0f));
		assertEquals("1234", FastNumberFormat.formatWholeNumber(1234.9f));
		assertEquals("9", FastNumberFormat.formatWholeNumber(9f));
		final List<Vector4> planes = new ArrayList<>();
		for (int i = 0; i < 6; i++) {
			planes.add(new Vector4(1f, 0f, 0f, 100f));
		}
		assertEquals(-1, RenderMathUtils.testCell(planes, 0, 10, 0, 10, -1));
		planes.set(3, new Vector4(0f, 0f, 0f, -1f));
		assertEquals(3, RenderMathUtils.testCell(planes, 0, 10, 0, 10, -1));
		assertEquals(3, RenderMathUtils.testCell(planes, 0, 10, 0, 10, 3));
		final Vector4[] array = new Vector4[6];
		for (int i = 0; i < 6; i++) {
			array[i] = planes.get(i);
		}
		assertEquals(3, RenderMathUtils.testCell(array, 0f, 10f, 0f, 10f, -1));
		assertEquals(3, RenderMathUtils.testSphere(array, 0f, 0f, 0f, 0.5f, -1));
	}

	@Test
	public void rayTriangleListsSelectNearestHitAndRejectBadLists() {
		final float[] vertices = { 0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 2f, 0f, 0f, 0f, 2f, 0f };
		final int[] indices = { 0, 1, 2, 3, 4, 5 };
		final Ray ray = new Ray(new Vector3(0.2f, 0.2f, 1f), new Vector3(0f, 0f, -1f));
		final Vector3 hit = new Vector3();
		assertTrue(RenderMathUtils.intersectRayTriangles(ray, vertices, indices, 3, hit));
		assertEquals(0.2f, hit.x, 0.0001f);
		assertEquals(0.2f, hit.y, 0.0001f);
		assertTrue(RenderMathUtils.intersectRayTriangles(ray, vertices, indices, 3, null));
		assertTrue(!RenderMathUtils.intersectRayTriangles(
				new Ray(new Vector3(9f, 9f, 1f), new Vector3(0f, 0f, -1f)), vertices, indices, 3, hit));
		final Vector3 rotatedHit = new Vector3();
		assertTrue(RenderMathUtils.intersectRayTriangles(ray, vertices, indices, 3, new Vector3(), 0f, rotatedHit));
		assertEquals(0.2f, rotatedHit.x, 0.0001f);
		assertEquals(0.2f, rotatedHit.y, 0.0001f);
		assertTrue(!RenderMathUtils.intersectRayTriangles(
				new Ray(new Vector3(9f, 9f, 1f), new Vector3(0f, 0f, -1f)), vertices, indices, 3, new Vector3(), 0f,
				rotatedHit));
		final int[] bad = { 0, 1 };
		try {
			RenderMathUtils.intersectRayTriangles(ray, vertices, bad, 3, hit);
			fail("Expected RuntimeException for non-multiple-of-3 indices");
		}
		catch (final RuntimeException expected) {
			assertEquals("triangle list size is not a multiple of 3", expected.getMessage());
		}
		try {
			RenderMathUtils.intersectRayTriangles(ray, vertices, bad, 3, new Vector3(), 0f, hit);
			fail("Expected RuntimeException for non-multiple-of-3 rotated indices");
		}
		catch (final RuntimeException expected) {
			assertEquals("triangle list size is not a multiple of 3", expected.getMessage());
		}
	}

	@Test
	public void quadtreePointIntersectionWalksSplitSubtrees() {
		final Rectangle worldBounds = new Rectangle(-100f, -100f, 200f, 200f);
		final Quadtree<QuadtreeTestThing> tree = new Quadtree<>(worldBounds);
		final List<QuadtreeTestThing> things = new ArrayList<>();
		for (int i = 0; i < 40; i++) {
			final QuadtreeTestThing thing = new QuadtreeTestThing("thing" + i,
					new Rectangle(i - 0.5f, i - 0.5f, 1f, 1f));
			things.add(thing);
			tree.add(thing, thing.bounds);
		}
		final QuadtreeCountingIntersector hit = new QuadtreeCountingIntersector();
		assertTrue(!tree.intersect(10f, 10f, hit));
		assertEquals(1, hit.getCount());
		final QuadtreeCountingIntersector miss = new QuadtreeCountingIntersector();
		assertTrue(!tree.intersect(-90f, -90f, miss));
		assertEquals(0, miss.getCount());
		tree.remove(things.get(10), things.get(10).bounds);
		final QuadtreeCountingIntersector after = new QuadtreeCountingIntersector();
		tree.intersect(10f, 10f, after);
		assertEquals(0, after.getCount());
	}

	@Test
	public void anyExtensionImageUsesMemoryDataSourcesAndReportsMissingPaths() throws Exception {
		final BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
		image.setRGB(0, 0, 0xFF112233);
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		ImageIO.write(image, "png", bytes);
		final MemoryDataSource source = new MemoryDataSource();
		source.put("Textures\\foot.blp", bytes.toByteArray());
		final String path = "Textures\\foot.blp";
		final AnyExtensionImage blp = ImageUtils.getAnyExtensionImageFixRGB(source, path, "texture");
		assertTrue(blp.isNeedsSRGBFix());
		assertEquals(2, blp.getImageData().getWidth());
		final MemoryDataSource tgaSource = new MemoryDataSource();
		tgaSource.put("Textures\\foot.tga", tgaBytes());
		final AnyExtensionImage tga = ImageUtils.getAnyExtensionImageFixRGB(tgaSource, path, "texture");
		assertTrue(!tga.isNeedsSRGBFix());
		assertEquals(1, tga.getImageData().getWidth());
		final MemoryDataSource missing = new MemoryDataSource();
		try {
			ImageUtils.getAnyExtensionImageFixRGB(missing, "Textures\\none.blp", "texture");
			fail("Expected IllegalStateException for missing texture");
		}
		catch (final IllegalStateException expected) {
			assertEquals("Missing texture: Textures\\none.blp", expected.getMessage());
		}
		try {
			ImageUtils.getAnyExtensionImageFixRGB(missing, "Textures\\none.tga", "icon");
			fail("Expected IllegalStateException for non-blp path");
		}
		catch (final IllegalStateException expected) {
			assertEquals("Missing icon: Textures\\none.tga", expected.getMessage());
		}
		assertTrue(source.getRequests().contains("Textures\\foot.blp"));
	}

	private static byte[] tgaBytes() {
		final byte[] data = new byte[18 + 4];
		data[2] = 2;
		data[12] = 1;
		data[14] = 1;
		data[16] = 32;
		data[17] = 8;
		return data;
	}
}
