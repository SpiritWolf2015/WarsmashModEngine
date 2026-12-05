package com.etheller.warsmash.viewer5.handlers.mdx;
import com.hiveworkshop.rms.parsers.mdlx.MdlxParticleEmitter2FilterMode2;
import com.hiveworkshop.rms.parsers.mdlx.MdlxLayerFilterMode2;

import com.badlogic.gdx.graphics.GL20;
import com.hiveworkshop.rms.parsers.mdlx.MdlxLayer;
import com.hiveworkshop.rms.parsers.mdlx.MdlxParticleEmitter2;

public class FilterMode {
	private static final int[] ERROR_DEFAULT = new int[] { 0, 0 };
	private static final int[] MODULATE_2X = new int[] { GL20.GL_DST_COLOR, GL20.GL_SRC_COLOR };
	private static final int[] MODULATE = new int[] { GL20.GL_ZERO, GL20.GL_SRC_COLOR };
	public static final int[] ADDITIVE_ALPHA = new int[] { GL20.GL_SRC_ALPHA, GL20.GL_ONE };
	private static final int[] BLEND = new int[] { GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA };

	public static int[] layerFilterMode(final MdlxLayerFilterMode2 filterMode) {
				{
			final Object _sw38 = filterMode;
				if ((((Enum<?>) _sw38).name().equals("BLEND"))) {

								return BLEND; // Blend

				}
				else if ((((Enum<?>) _sw38).name().equals("ADDITIVE"))) {

								return ADDITIVE_ALPHA; // Additive

				}
				else if ((((Enum<?>) _sw38).name().equals("ADDALPHA"))) {

								return ADDITIVE_ALPHA; // Add alpha

				}
				else if ((((Enum<?>) _sw38).name().equals("MODULATE"))) {

								return MODULATE; // Modulate

				}
				else if ((((Enum<?>) _sw38).name().equals("MODULATE2X"))) {

								return MODULATE_2X; // Modulate 2x

				}
				else {

								return ERROR_DEFAULT;

				}
		}
	}

	public static int[] emitterFilterMode(final MdlxParticleEmitter2FilterMode2 filterMode) {
				{
			final Object _sw37 = filterMode;
				if ((((Enum<?>) _sw37).name().equals("BLEND"))) {

								return BLEND; // Blend

				}
				else if ((((Enum<?>) _sw37).name().equals("ADDITIVE"))) {

								return ADDITIVE_ALPHA; // Add alpha

				}
				else if ((((Enum<?>) _sw37).name().equals("MODULATE"))) {

								return MODULATE; // Modulate

				}
				else if ((((Enum<?>) _sw37).name().equals("MODULATE2X"))) {

								return MODULATE_2X; // Modulate 2x

				}
				else if ((((Enum<?>) _sw37).name().equals("ALPHAKEY"))) {

								return BLEND; // Add alpha

				}
				else {

								return ERROR_DEFAULT;

				}
		}
	}
}
