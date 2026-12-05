package com.etheller.warsmash.viewer5.handlers.mdx;

import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.BoundingBox;
import com.badlogic.gdx.math.collision.Ray;
import com.etheller.warsmash.util.RenderMathUtils;
import com.etheller.warsmash.viewer5.Bounds;
import com.etheller.warsmash.viewer5.GenericNode;
import com.hiveworkshop.rms.parsers.mdlx.MdlxCollisionShape;

public class CollisionShape extends GenericObject {
	 static Vector3 intersectHeap = new Vector3();
	 static Vector3 intersectHeap2 = new Vector3();
	 static Matrix4 intersectMatrixHeap = new Matrix4();
	 static Ray intersectRayHeap = new Ray();
	private Intersectable intersectable;

	public CollisionShape(final MdxModel model, final MdlxCollisionShape object, final int index) {
		super(model, object, index);
		final float[][] vertices = object.getVertices();

				{
			final Object _sw36 = object.getType();
				if ((((Enum<?>) _sw36).name().equals("BOX"))) {

								this.intersectable = new IntersectableBox(vertices[0], vertices[1]);


				}
				else if ((((Enum<?>) _sw36).name().equals("CYLINDER"))) {

								this.intersectable = null; // TODO


				}
				else if ((((Enum<?>) _sw36).name().equals("PLANE"))) {

								this.intersectable = null; // TODO


				}
				else if ((((Enum<?>) _sw36).name().equals("SPHERE"))) {

								this.intersectable = new IntersectableSphere(vertices[0], object.getBoundsRadius());


				}
		}
	}

	public boolean checkIntersect(final Ray ray, final MdxNode mdxNode, final Vector3 intersection) {
		if (this.intersectable != null) {
			return this.intersectable.checkIntersect(ray, mdxNode, intersection);
		}
		return false;
	}







	public static boolean intersectRayTriangles(final Ray ray, final GenericNode mdxNode, final float[] vertices,
			final int[] indices, final int vertexSize, final Vector3 intersection) {
		intersectMatrixHeap.set(mdxNode.worldMatrix);
		Matrix4.inv(intersectMatrixHeap.val);
		intersectHeap.set(ray.origin);
		intersectHeap2.set(ray.direction);
		intersectHeap2.add(ray.origin);
		intersectHeap.prj(intersectMatrixHeap);
		intersectHeap2.prj(intersectMatrixHeap);
		intersectHeap2.sub(intersectHeap);
		intersectRayHeap.set(intersectHeap, intersectHeap2);
		if (RenderMathUtils.intersectRayTriangles(intersectRayHeap, vertices, indices, vertexSize, intersection)) {
			intersection.prj(mdxNode.worldMatrix);
			return true;
		}
		return false;
	}

	public static boolean intersectRayBounds(final Bounds bounds, final Matrix4 worldMatrix, final Ray ray,
			final Vector3 intersection) {
		intersectMatrixHeap.set(worldMatrix);
		Matrix4.inv(intersectMatrixHeap.val);
		intersectHeap.set(ray.origin);
		intersectHeap2.set(ray.direction);
		intersectHeap2.add(ray.origin);
		intersectHeap.prj(intersectMatrixHeap);
		intersectHeap2.prj(intersectMatrixHeap);
		intersectHeap2.sub(intersectHeap);
		intersectRayHeap.set(intersectHeap, intersectHeap2);
		if (bounds.intersectRay(intersectRayHeap, intersection)) {
			intersection.prj(worldMatrix);
			return true;
		}
		return false;
	}
}
