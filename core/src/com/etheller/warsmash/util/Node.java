package com.etheller.warsmash.util;
import static com.etheller.warsmash.util.Quadtree.*;

import java.util.function.Consumer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

	public  final class Node<T> {
		final T object;
		final Rectangle bounds;

		public Node(final T object, final Rectangle bounds) {
			this.object = object;
			this.bounds = bounds;
		}
	}
