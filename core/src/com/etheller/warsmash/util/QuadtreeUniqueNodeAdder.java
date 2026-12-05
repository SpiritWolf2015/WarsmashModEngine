package com.etheller.warsmash.util;
import static com.etheller.warsmash.util.Quadtree.*;
import java.util.function.Consumer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

	public final class QuadtreeUniqueNodeAdder<T> implements Consumer<Node<T>> {
public final Quadtree<T> outer;
	public QuadtreeUniqueNodeAdder(final Quadtree<T> outer) {
this.outer = outer;
}


		private QuadtreeUniqueNodeAdder reset() {
			return this;
		}

		@Override
		public void accept(final Node<T> node) {
			for (int i = 0; i < this.outer.nodes.size; i++) {
				if (this.outer.nodes.get(i) == node) {
					return;
				}
			}
			this.outer.nodes.add(node);
		}
	}
