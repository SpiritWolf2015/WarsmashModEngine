package com.etheller.warsmash.util;
import static com.etheller.warsmash.util.QuadtreeTest.*;
import org.junit.jupiter.api.Test;
import com.badlogic.gdx.math.Rectangle;

	public class QuadtreeTestThing {
public final QuadtreeTest outer;

		String name;
		Rectangle bounds;

		public QuadtreeTestThing(final QuadtreeTest outer, final String name, final Rectangle bounds) {
		this.outer = outer;
			this.name = name;
			this.bounds = bounds;
		}
	}
