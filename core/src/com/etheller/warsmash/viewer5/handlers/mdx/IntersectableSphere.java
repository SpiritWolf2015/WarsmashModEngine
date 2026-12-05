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

	public  final class IntersectableSphere implements Intersectable {
		final Vector3 center;
		final float radius;

		public IntersectableSphere(final float[] center, final float radius) {
			this.center = new Vector3(center);
			this.radius = radius;
		}

		@Override
		public boolean checkIntersect(final Ray ray, final MdxNode mdxNode, final Vector3 intersection) {
			intersectHeap.set(this.center);
			intersectHeap.prj(mdxNode.worldMatrix);
			if (Intersector.intersectRaySphere(ray, intersectHeap, this.radius, intersection)) {
				return true;
			}
			return false;
		}
	}
