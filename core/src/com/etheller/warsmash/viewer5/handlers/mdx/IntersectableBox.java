package com.etheller.warsmash.viewer5.handlers.mdx;
import static com.etheller.warsmash.viewer5.handlers.mdx.CollisionShape.*;

import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.BoundingBox;
import com.badlogic.gdx.math.collision.Ray;
import com.etheller.warsmash.util.RenderMathUtils;
import com.etheller.warsmash.viewer5.Bounds;
import com.etheller.warsmash.viewer5.GenericNode;
import com.hiveworkshop.rms.parsers.mdlx.MdlxCollisionShape;

	public  final class IntersectableBox implements Intersectable {
		final BoundingBox boundingBox;

		public IntersectableBox(final float[] vertex1, final float[] vertex2) {
			this.boundingBox = new BoundingBox(new Vector3(vertex1), new Vector3(vertex2));
		}

		@Override
		public boolean checkIntersect(final Ray ray, final MdxNode mdxNode, final Vector3 intersection) {
			intersectMatrixHeap.set(mdxNode.worldMatrix);
			Matrix4.inv(intersectMatrixHeap.val);
			intersectHeap.set(ray.origin);
			intersectHeap2.set(ray.direction);
			intersectHeap2.add(ray.origin);
			intersectHeap.prj(intersectMatrixHeap);
			intersectHeap2.prj(intersectMatrixHeap);
			intersectHeap2.sub(intersectHeap);
			intersectRayHeap.set(intersectHeap, intersectHeap2);
			if (Intersector.intersectRayBounds(intersectRayHeap, this.boundingBox, intersection)) {
				intersection.prj(mdxNode.worldMatrix);
				return true;
			}
			return false;
		}
	}
