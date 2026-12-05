package com.etheller.warsmash.util;
import static com.etheller.warsmash.util.Quadtree.*;
import java.util.function.Consumer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

	public final class QuadtreeNodeAdder<T> implements Consumer<Node<T>> {
public final Quadtree<T> outer;
	public QuadtreeNodeAdder(final Quadtree<T> outer) {
this.outer = outer;
}

		private int splitDepth;

		 QuadtreeNodeAdder reset(final int splitDepth) {
			this.splitDepth = splitDepth;
			return this;
		}

		@Override
		public void accept(final Node<T> node) {
			this.outer.add(node, this.splitDepth);
		}
	}
